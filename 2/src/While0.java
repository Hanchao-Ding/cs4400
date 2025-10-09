import java.util.List;

public final class While0 implements Stmt {
    public final Expr tst;
    public final List<Stmt> body;
    public While0(Expr tst, List<Stmt> body) { this.tst = tst; this.body = body; }
}
