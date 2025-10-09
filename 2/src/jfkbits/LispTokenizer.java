package jfkbits;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StreamTokenizer;
import java.io.StringReader;
import java.util.Iterator;

public class LispTokenizer implements Iterator<Token> {
    // default/package access for tests
    StreamTokenizer m_tokenizer;
    IOException m_ioexn;

    /** Scan from a String */
    public LispTokenizer(String src) {
        this(new StringReader(src));
    }

    /** Scan from a Reader */
    public LispTokenizer(Reader r) {
        if (r == null) r = new StringReader("");
        BufferedReader buffrdr = new BufferedReader(r);
        m_tokenizer = new StreamTokenizer(buffrdr);
        m_tokenizer.resetSyntax();               // clear defaults
        m_tokenizer.whitespaceChars(0, ' ');
        m_tokenizer.wordChars(' ' + 1, 255);
        m_tokenizer.ordinaryChar('(');
        m_tokenizer.ordinaryChar(')');
        m_tokenizer.ordinaryChar('\'');
        m_tokenizer.commentChar(';');
        m_tokenizer.quoteChar('"');
    }

    /** Lookahead without consuming */
    public Token peekToken() {
        if (m_ioexn != null) return null;
        try {
            m_tokenizer.nextToken();
        } catch (IOException e) {
            m_ioexn = e;
            return null;
        }
        if (m_tokenizer.ttype == StreamTokenizer.TT_EOF) return null;
        Token token = new Token(m_tokenizer);
        m_tokenizer.pushBack();
        return token;
    }

    @Override
    public boolean hasNext() {
        if (m_ioexn != null) return false;
        try {
            m_tokenizer.nextToken();
        } catch (IOException e) {
            m_ioexn = e;
            return false;
        }
        if (m_tokenizer.ttype == StreamTokenizer.TT_EOF) return false;
        m_tokenizer.pushBack();
        return true;
    }

    public IOException getIOException() { return m_ioexn; }

    /** Consume next token */
    @Override
    public Token next() {
        try {
            m_tokenizer.nextToken();
        } catch (IOException e) {
            m_ioexn = e;
            return null;
        }
        return new Token(m_tokenizer);
    }

    @Override
    public void remove() { /* no-op */ }
}
