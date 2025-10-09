import java.util.ArrayList;
import java.util.List;

public final class ProgCore {
  public final List<Decl> decls;
  public final List<Stmt> stmts;
  public final Expr e; // final return expression

  public ProgCore(List<Decl> ds, List<Stmt> ss, Expr e){
    this.decls = new ArrayList<>(ds);
    this.stmts = new ArrayList<>(ss);
    this.e = e;
  }
}
