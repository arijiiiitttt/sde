#!/usr/bin/env python3
"""Markdown -> PDF (cover, table of contents, bookmarks, code blocks, tables, callouts, page numbers).
Usage: python3 md2pdf.py input.md output.pdf
Front matter lines at top of file:  % title  /  % subtitle  /  % edition
Supported: # chapter, ## section, ### subsection, paragraphs, - bullets, 1. numbered, ``` code ```, | tables |, > callouts, **bold**, `code`, ---
"""
import re, sys, textwrap
from reportlab.lib.pagesizes import A4
from reportlab.lib.units import mm
from reportlab.lib import colors
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.enums import TA_LEFT
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (BaseDocTemplate, PageTemplate, Frame, Paragraph, Spacer, PageBreak, Preformatted,
                                Table, TableStyle, KeepTogether, CondPageBreak, ListFlowable, ListItem, NextPageTemplate)
from reportlab.platypus.tableofcontents import TableOfContents

FD = '/usr/share/fonts/truetype/dejavu/'
pdfmetrics.registerFont(TTFont('Sans', FD + 'DejaVuSans.ttf')); pdfmetrics.registerFont(TTFont('Sans-B', FD + 'DejaVuSans-Bold.ttf'))
pdfmetrics.registerFont(TTFont('Sans-I', FD + 'DejaVuSans-Oblique.ttf')); pdfmetrics.registerFont(TTFont('Mono', FD + 'DejaVuSansMono.ttf')); pdfmetrics.registerFont(TTFont('Mono-B', FD + 'DejaVuSansMono-Bold.ttf'))
pdfmetrics.registerFontFamily('Sans', normal='Sans', bold='Sans-B', italic='Sans-I', boldItalic='Sans-B')

NAVY = colors.HexColor('#1f3a5f'); ACCENT = colors.HexColor('#2d7dd2'); LIGHT = colors.HexColor('#eef3f9'); CODEBG = colors.HexColor('#f5f6f8')
S = {
 'body': ParagraphStyle('body', fontName='Sans', fontSize=9.3, leading=13.2, spaceAfter=5, alignment=TA_LEFT),
 'h1': ParagraphStyle('h1', fontName='Sans-B', fontSize=19, leading=24, textColor=NAVY, spaceBefore=0, spaceAfter=10),
 'h2': ParagraphStyle('h2', fontName='Sans-B', fontSize=13.5, leading=18, textColor=NAVY, spaceBefore=12, spaceAfter=5),
 'h3': ParagraphStyle('h3', fontName='Sans-B', fontSize=10.8, leading=14.5, textColor=ACCENT, spaceBefore=8, spaceAfter=3),
 'code': ParagraphStyle('code', fontName='Mono', fontSize=7.4, leading=9.4, backColor=CODEBG, borderColor=colors.HexColor('#d5d9e0'), borderWidth=0.5, borderPadding=4, spaceBefore=4, spaceAfter=9, leftIndent=4, rightIndent=4),
 'quote': ParagraphStyle('quote', parent=None, fontName='Sans', fontSize=9, leading=12.8, backColor=LIGHT, borderColor=ACCENT, borderWidth=0, borderPadding=6, leftIndent=10, rightIndent=6, spaceBefore=4, spaceAfter=8),
 'cell': ParagraphStyle('cell', fontName='Sans', fontSize=8.2, leading=10.8), 'cellh': ParagraphStyle('cellh', fontName='Sans-B', fontSize=8.2, leading=10.8, textColor=colors.white),
 'li': ParagraphStyle('li', fontName='Sans', fontSize=9.3, leading=13, spaceAfter=1.5),
}
def inline(t):
    t = t.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')
    t = re.sub(r'`([^`]+)`', r'<font name="Mono" size="8" color="#9b2c5a">\1</font>', t)
    t = re.sub(r'\*\*([^*]+)\*\*', r'<b>\1</b>', t); t = re.sub(r'(?<![\w*])\*([^*\s][^*]*)\*(?![\w*])', r'<i>\1</i>', t)
    return t

class Doc(BaseDocTemplate):
    def __init__(self, fn, title, **kw):
        super().__init__(fn, pagesize=A4, leftMargin=18*mm, rightMargin=18*mm, topMargin=18*mm, bottomMargin=17*mm, title=title, author='System Design in Java', **kw)
        self.doc_title = title; fr = Frame(self.leftMargin, self.bottomMargin, self.width, self.height, id='f')
        self.addPageTemplates([PageTemplate(id='cover', frames=[fr], onPage=lambda c, d: None), PageTemplate(id='main', frames=[fr], onPage=self.deco)])
        self._k = 0
    def deco(self, c, d):
        c.saveState(); c.setFont('Sans', 7.5); c.setFillColor(colors.HexColor('#6b7280')); c.drawString(18*mm, 9*mm, self.doc_title); c.drawRightString(A4[0] - 18*mm, 9*mm, 'Page %d' % (d.page - 1))
        c.setStrokeColor(colors.HexColor('#d5d9e0')); c.line(18*mm, 12.5*mm, A4[0] - 18*mm, 12.5*mm); c.restoreState()
    def afterFlowable(self, f):
        if isinstance(f, Paragraph) and f.style.name in ('h1', 'h2'):
            lvl = 0 if f.style.name == 'h1' else 1; txt = f.getPlainText(); import hashlib; key = 'h_' + hashlib.md5((str(lvl) + txt).encode()).hexdigest()[:10]   # stable across passes
            self.canv.bookmarkPage(key); self.canv.addOutlineEntry(txt, key, lvl, closed=(lvl == 1)); self.notify('TOCEntry', (lvl, txt, self.page - 1, key))

def build(md_path, out):
    lines = open(md_path, encoding='utf-8').read().split('\n'); meta = []
    while lines and lines[0].startswith('% '): meta.append(lines.pop(0)[2:])
    title = meta[0] if meta else 'Document'; sub = meta[1] if len(meta) > 1 else ''; edition = meta[2] if len(meta) > 2 else ''
    doc = Doc(out, title); story = []
    # cover
    story += [Spacer(1, 55*mm), Paragraph(inline(title), ParagraphStyle('ct', fontName='Sans-B', fontSize=30, leading=36, textColor=NAVY)), Spacer(1, 6*mm),
              Paragraph(inline(sub), ParagraphStyle('cs', fontName='Sans', fontSize=14, leading=19, textColor=ACCENT)), Spacer(1, 90*mm),
              Paragraph(inline(edition or 'System Design in Java: LLD + HLD, from basics to advanced'), ParagraphStyle('ce', fontName='Sans', fontSize=9.5, leading=14, textColor=colors.HexColor('#6b7280'))),
              NextPageTemplate('main'), PageBreak()]
    toc = TableOfContents(); toc.levelStyles = [ParagraphStyle('t0', fontName='Sans-B', fontSize=10, leading=15, leftIndent=0), ParagraphStyle('t1', fontName='Sans', fontSize=8.8, leading=12.5, leftIndent=14)]
    story += [Paragraph('Contents', ParagraphStyle('toch', parent=S['h1'])), toc, PageBreak()]
    i = 0; first_h1 = True; para = []
    def flush():
        nonlocal para
        if para: story.append(Paragraph(inline(' '.join(p.strip() for p in para)), S['body'])); para = []
    while i < len(lines):
        ln = lines[i]
        if ln.strip().startswith('```'):
            flush(); i += 1; code = []
            while i < len(lines) and not lines[i].strip().startswith('```'): code.append(lines[i].rstrip()); i += 1
            wrapped = []
            for c in code: wrapped += textwrap.wrap(c, 100, subsequent_indent='    ', drop_whitespace=False, replace_whitespace=False) or ['']
            chunk = 48
            for k in range(0, len(wrapped), chunk): story.append(Preformatted('\n'.join(wrapped[k:k + chunk]), S['code']))
        elif ln.startswith('# '):
            flush()
            if not first_h1: story.append(CondPageBreak(75*mm))   # new page only if little room is left
            first_h1 = False; story.append(Paragraph(inline(ln[2:]), S['h1']))
        elif ln.startswith('## '): flush(); story.append(Paragraph(inline(ln[3:]), S['h2']))
        elif ln.startswith('### '): flush(); story.append(Paragraph(inline(ln[4:]), S['h3']))
        elif ln.strip() == '---': flush(); story.append(Spacer(1, 3))
        elif ln.startswith('> '):
            flush(); q = [ln[2:]]
            while i + 1 < len(lines) and lines[i + 1].startswith('> '): i += 1; q.append(lines[i][2:])
            story.append(Paragraph(inline(' '.join(q)), S['quote']))
        elif ln.startswith('|') and i + 1 < len(lines) and re.match(r'^\|[\s:|-]+\|?\s*$', lines[i + 1]):
            flush(); rows = [[c.strip() for c in ln.strip().strip('|').split('|')]]; i += 2
            while i < len(lines) and lines[i].startswith('|'): rows.append([c.strip() for c in lines[i].strip().strip('|').split('|')]); i += 1
            i -= 1; n = len(rows[0]); rows = [r + [''] * (n - len(r)) for r in rows]
            weights = [max(6, min(40, max(len(r[c]) for r in rows))) for c in range(n)]; tw = sum(weights); W = doc.width
            data = [[Paragraph(inline(c), S['cellh'] if ri == 0 else S['cell']) for c in r] for ri, r in enumerate(rows)]
            t = Table(data, colWidths=[W * w / tw for w in weights], repeatRows=1)
            t.setStyle(TableStyle([('BACKGROUND', (0, 0), (-1, 0), NAVY), ('ROWBACKGROUNDS', (0, 1), (-1, -1), [colors.white, LIGHT]), ('GRID', (0, 0), (-1, -1), 0.3, colors.HexColor('#c9d1dc')), ('VALIGN', (0, 0), (-1, -1), 'TOP'),
                                   ('LEFTPADDING', (0, 0), (-1, -1), 4), ('RIGHTPADDING', (0, 0), (-1, -1), 4), ('TOPPADDING', (0, 0), (-1, -1), 2.5), ('BOTTOMPADDING', (0, 0), (-1, -1), 2.5)]))
            story += [t, Spacer(1, 7)]
        elif re.match(r'^\s*([-*]|\d+\.)\s+', ln):
            flush(); items = []
            while i < len(lines) and re.match(r'^\s*([-*]|\d+\.)\s+', lines[i]):
                m = re.match(r'^(\s*)([-*]|\d+\.)\s+(.*)$', lines[i]); items.append((len(m.group(1)) // 2, m.group(2), m.group(3))); i += 1
            i -= 1
            for lvl, mark, txt in items:
                bullet = '•' if mark in '-*' else mark; st = ParagraphStyle('li%d' % lvl, parent=S['li'], leftIndent=12 + 12 * lvl + 6, bulletIndent=12 * lvl + 2, firstLineIndent=0)
                story.append(Paragraph(inline(txt), st, bulletText=bullet))
            story.append(Spacer(1, 4))
        elif ln.strip() == '': flush()
        else: para.append(ln)
        i += 1
    flush(); doc.multiBuild(story)

if __name__ == '__main__': build(sys.argv[1], sys.argv[2])
