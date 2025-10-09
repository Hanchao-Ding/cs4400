public final class Assign implements Stmt {
    public final String x;
    public final Expr ex;
    public Assign(String x, Expr ex) { this.x = x; this.ex = ex; }
}
