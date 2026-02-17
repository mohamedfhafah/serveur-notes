parser grammar FormulaParser;

@header {
package fr.univ_amu.fr.formation.m1info.gla.technical;
}

options { tokenVocab=FormulaLexer; }


separator
    : SEMICOLON
    | COMMA
    ;

expression
    : NUMBER MULTIPLY expression # weightedRightExpression
    | expression MULTIPLY NUMBER # weightedLeftExpression
    | VARIABLE # variable
    | MAX OPEN_PAREN expression (separator expression)+ CLOSE_PAREN # max
    | OPEN_PAREN expression CLOSE_PAREN # parenthesized
    | expression (ADD expression)+ # addition
    ;