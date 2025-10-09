import java.util.ArrayDeque;
import java.util.Deque;

/**
 * CESK State (HW5)
 */
public final class State {
  public enum CtrlKind { SEARCH, EXPR, NUMBER, ERROR }

  public final CtrlKind kind;
  public final Expr   expr;     // when EXPR
  public final Double num;      // when NUMBER
  public final Env    env;
  public final Store  store;
  public final Deque<Closure> kont;

  private State(CtrlKind kind, Expr expr, Double num,
                Env env, Store store, Deque<Closure> kont) {
    this.kind = kind; this.expr = expr; this.num = num;
    this.env  = env;  this.store = store; this.kont = kont;
  }

  public static State search(Env env, Store store, Deque<Closure> k) {
    return new State(CtrlKind.SEARCH, null, null, env, store, k);
  }

  public static State expr(Expr e, Env env, Store store, Deque<Closure> k) {
    return new State(CtrlKind.EXPR, e, null, env, store, k);
  }

  public static State number(double n, Env env, Store store, Deque<Closure> k) {
    return new State(CtrlKind.NUMBER, null, n, env, store, k);
  }

  public static State error(Env env, Store store) {
    return new State(CtrlKind.ERROR, null, null, env, store, new ArrayDeque<>());
  }

  public boolean isFinal() {
    return kind == CtrlKind.NUMBER && (kont == null || kont.isEmpty());
  }
}
