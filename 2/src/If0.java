import java.util.List;

public final class If0 implements Stmt {
    public final Expr tst;
    public final List<Stmt> thn, els;
    public If0(Expr tst, List<Stmt> thn, List<Stmt> els) {
        this.tst = tst; this.thn = thn; this.els = els;
    }
}
