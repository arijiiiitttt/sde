package com.sd.lld.patterns.behavioral;

import com.sd.common.T;
import java.util.*;

/** Interpreter: grammar as class hierarchy. Here: tiny arithmetic expression (+,-,*,/,parens) via AST. */
public class InterpreterPattern {
    interface Expr { double eval(); }
    record Num(double v) implements Expr { public double eval() { return v; } }
    record Bin(char op, Expr l, Expr r) implements Expr {
        public double eval() {
            return switch (op) { case '+' -> l.eval() + r.eval(); case '-' -> l.eval() - r.eval(); case '*' -> l.eval() * r.eval(); case '/' -> l.eval() / r.eval(); default -> throw new IllegalStateException(); };
        }
    }
    static class Parser { // recursive descent: expr := term (('+'|'-') term)* ; term := factor (('*'|'/') factor)*
        final String s; int i;
        Parser(String s) { this.s = s.replace(" ", ""); }
        Expr expr() { Expr e = term(); while (i < s.length() && (s.charAt(i) == '+' || s.charAt(i) == '-')) { char o = s.charAt(i++); e = new Bin(o, e, term()); } return e; }
        Expr term() { Expr e = factor(); while (i < s.length() && (s.charAt(i) == '*' || s.charAt(i) == '/')) { char o = s.charAt(i++); e = new Bin(o, e, factor()); } return e; }
        Expr factor() {
            if (s.charAt(i) == '(') { i++; Expr e = expr(); i++; return e; }
            int st = i; while (i < s.length() && (Character.isDigit(s.charAt(i)) || s.charAt(i) == '.')) i++;
            return new Num(Double.parseDouble(s.substring(st, i)));
        }
    }
    public static void main(String[] args) {
        T.eq(14.0, new Parser("2 + 3 * 4").expr().eval(), "precedence"); T.eq(20.0, new Parser("(2+3)*4").expr().eval(), "parens");
    }
}
