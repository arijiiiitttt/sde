#!/usr/bin/env bash
# Rebuild all PDFs from docs-src/*.md  (needs: python3 + reportlab, DejaVu fonts)
set -e
cd "$(dirname "$0")/.."
mkdir -p pdfs
for f in docs-src/*.md; do b=$(basename "$f" .md); python3 scripts/md2pdf.py "$f" "pdfs/$b.pdf"; echo "built pdfs/$b.pdf"; done
