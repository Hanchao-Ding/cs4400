import java.util.List;

/** A closure: (d* s* r) paired with the environment that created this frame. */
public final class Closure {
  public final java.util.List<Decl> defs;
  public final java.util.List<Stmt> stmts;
  public final Expr ret;   // r is an Expr; for nested (block d* s* $) set ret = null
  public final Env env;    // captured environment

  public Closure(List<Decl> defs, List<Stmt> stmts, Expr ret, Env env){
    this.defs = java.util.List.copyOf(defs);
    this.stmts = java.util.List.copyOf(stmts);
    this.ret = ret;
    this.env = env;
  }

  /** Pretty: <def*, stmt*, r> */
  @Override public String toString(){
    return "<def:" + defs.size() + ", stmts:" + stmts.size() + ", ret:" + (ret==null?"$":"e") + ">";
  }
}
