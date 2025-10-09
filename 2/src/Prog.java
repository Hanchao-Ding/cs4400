import java.util.ArrayList;
import java.util.List;

public final class Prog {
    public final List<Stmt> stmts;  // K’s statement list
    public final Expr e;            // final expression to return

    public Prog(List<Stmt> stmts, Expr e) {
        this.stmts = new ArrayList<>(stmts);
        this.e = e;
    }

    public boolean stmtsEmpty() { return stmts.isEmpty(); }

    public Prog withStmts(List<Stmt> newStmts) { return new Prog(newStmts, e); }
}
