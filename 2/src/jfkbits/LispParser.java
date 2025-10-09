package jfkbits;

public class LispParser {
    LispTokenizer tokenizer;

    public LispParser(LispTokenizer input) { tokenizer = input; }

    public class ParseException extends Exception {
        private static final long serialVersionUID = 1L;
    }

    // abstract parent for Atom and ExprList
    public interface Expr { }

    public Expr parseExpr() throws ParseException {
        Token token = tokenizer.next();
        if (token == null) throw new ParseException();
        switch (token.type) {
            case '(':
                return parseExprList(token);
            case '"':
                return new StringAtom(token.text);
            default:
                return new Atom(token.text);
        }
    }

    protected ExprList parseExprList(Token openParen) throws ParseException {
        ExprList acc = new ExprList();
        Token look;
        while ((look = tokenizer.peekToken()) != null && look.type != ')') {
            Expr element = parseExpr();
            acc.add(element);
        }
        // consume ')'
        tokenizer.next();
        return acc;
    }
}
