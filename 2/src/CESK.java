import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;


/** CESK machine for Core. */
public final class CESK {
  private CESK(){}

  private static final double EPS = 1e-10;

  // simple fresh location generator (monotone)
  private static int nextLoc = 1;
  private static int freshLoc(Store s){ return nextLoc++; }

  /** Load: initial state with †, empty env/store, and root frame on K. */
  public static State load(ProgCore p){
    Env e = new Env();
    Store s = new Store();
    Deque<Closure> k = new ArrayDeque<>();
    k.push(new Closure(p.decls, p.stmts, p.e, e));  // bottom-most = program
    return State.search(e, s, k);
  }

  /** Unload: final number → print as string; error → "run-time error". */
  public static String unload(State st){
  if (st.kind == State.CtrlKind.NUMBER && st.kont.isEmpty()) {
    double d = st.num;
    return Double.toString(d);      // always as a double like in sample tests
  }
  return "run-time error";
  }


  /** Small-step transition (Figure 7). */
  public static State transition(State st){
    if (st.kind == State.CtrlKind.ERROR) return st;

    Env e = st.env;
    Store s = st.store;
    Deque<Closure> K = st.kont;
    if (K.isEmpty()) return State.error(e, s);

    Closure top = K.peek();

    // Search cases
    if (st.kind == State.CtrlKind.SEARCH) {

      // search ends with def rhs
      if (!top.defs.isEmpty()){
        Decl d0 = top.defs.get(0);
        return State.expr(d0.ex, e, s, K);
      }

      // search encounters nested block
      if (!top.stmts.isEmpty() && top.stmts.get(0) instanceof Block b) {
        List<Stmt> rest = top.stmts.subList(1, top.stmts.size());
        K.pop();
        K.push(new Closure(List.of(), new ArrayList<>(rest), top.ret, top.env)); // k = <[], stmt*, r>
        K.push(new Closure(b.decls, b.stmts, null, e));                         // cl = (d* s* $) in e
        return State.search(e, s, K);
      }

      // search exhausts nested block
      if (top.defs.isEmpty() && top.stmts.isEmpty() && top.ret == null) {
        K.pop();
        Env e1 = K.peek().env; // environment in new top-most closure
        return State.search(e1, s, K);
      }

      // search ends with the return expression
      if (top.defs.isEmpty() && top.stmts.isEmpty() && top.ret != null) {
        return State.expr(top.ret, e, s, K);
      }

      // search ends with RHS of assignment
      if (!top.stmts.isEmpty() && top.stmts.get(0) instanceof Assign a) {
        return State.expr(a.ex, e, s, K);
      }

      // search for expression in while
      if (!top.stmts.isEmpty() && top.stmts.get(0) instanceof While0 w) {
        return State.expr(w.tst, e, s, K);
      }

      // search for expression in if
      if (!top.stmts.isEmpty() && top.stmts.get(0) instanceof If0 i) {
        return State.expr(i.tst, e, s, K);
      }

      return State.error(e, s);
    }

    // NUMBER commit cases 
    if (st.kind == State.CtrlKind.NUMBER) {
      double n = st.num;

      // value for right-hand side of declaration
      if (!top.defs.isEmpty()) {
        Decl d0 = top.defs.get(0);
        int xl = freshLoc(s);
        e.put(d0.x, xl);
        s.put(xl, n);
        List<Decl> restd = top.defs.subList(1, top.defs.size());
        K.pop();
        K.push(new Closure(new ArrayList<>(restd), top.stmts, top.ret, e));
        return State.search(e, s, K);
      }

      // value for RHS of assignment
      if (!top.stmts.isEmpty() && top.stmts.get(0) instanceof Assign a) {
        Integer xl = e.get(a.x);
        if (xl == null) return State.error(e, s);  // should not happen after validity
        s.put(xl, n);
        List<Stmt> rest = top.stmts.subList(1, top.stmts.size());
        K.pop();
        K.push(new Closure(top.defs, new ArrayList<>(rest), top.ret, e));
        return State.search(e, s, K);
      }

      // decide whether to run while loop
      if (!top.stmts.isEmpty() && top.stmts.get(0) instanceof While0 w) {
        List<Stmt> rest = top.stmts.subList(1, top.stmts.size());
        if (n == 0.0) { // positive case: run body
          var newStmts = new ArrayList<Stmt>();
          newStmts.addAll(w.body);
          newStmts.add(w);           // loop again after body
          newStmts.addAll(rest);
          K.pop();
          K.push(new Closure(top.defs, newStmts, top.ret, e));
          return State.search(e, s, K);
        } else {       // negative: skip loop
          K.pop();
          K.push(new Closure(top.defs, new ArrayList<>(rest), top.ret, e));
          return State.search(e, s, K);
        }
      }

      // pick then/else branch from if0
      if (!top.stmts.isEmpty() && top.stmts.get(0) instanceof If0 i) {
        List<Stmt> rest = top.stmts.subList(1, top.stmts.size());
        var newStmts = new ArrayList<Stmt>();
        if (n == 0.0) newStmts.addAll(i.thn); else newStmts.addAll(i.els);
        newStmts.addAll(rest);
        K.pop();
        K.push(new Closure(top.defs, newStmts, top.ret, e));
        return State.search(e, s, K);
      }

      // search ends with evaluated return expression
      if (top.defs.isEmpty() && top.stmts.isEmpty() && top.ret != null) {
        K.pop(); // pop root → final when K is empty
        Env e1 = K.isEmpty() ? e : K.peek().env;
        return State.number(n, e1, s, K);
      }

      return State.error(e, s);
    }

    // EXPR evaluation
    if (st.kind == State.CtrlKind.EXPR) {
      Expr ex = st.expr;

      // numeric literal
      if (ex instanceof Num lit) {
        return State.number(lit.v, e, s, K);
      }

      // variable
      if (ex instanceof Var v) {
        Integer yl = e.get(v.name);
        if (yl == null) return State.error(e, s);
        Double val = s.get(yl);
        if (val == null) return State.error(e, s);
        return State.number(val, e, s, K);
      }

      // addition
      if (ex instanceof Add a) {
        Integer yl = e.get(a.y.name);
        Integer zl = e.get(a.z.name);
        if (yl == null || zl == null) return State.error(e, s);
        Double yn = s.get(yl), zn = s.get(zl);
        if (yn == null || zn == null) return State.error(e, s);
        return State.number(yn + zn, e, s, K);
      }

      // division (success/failure)
      if (ex instanceof Div d) {
        Integer yl = e.get(d.y.name);
        Integer zl = e.get(d.z.name);
        if (yl == null || zl == null) return State.error(e, s);
        Double yn = s.get(yl), zn = s.get(zl);
        if (yn == null || zn == null) return State.error(e, s);
        if (zn == 0.0) return State.error(e, s);
        return State.number(yn / zn, e, s, K);
      }

      // comparison with epsilon
      if (ex instanceof EqEq q) {
        Integer yl = e.get(q.y.name);
        Integer zl = e.get(q.z.name);
        if (yl == null || zl == null) return State.error(e, s);
        Double yn = s.get(yl), zn = s.get(zl);
        if (yn == null || zn == null) return State.error(e, s);
        double rr = (Math.abs(yn - zn) < EPS) ? 1.0 : 0.0;
        return State.number(rr, e, s, K);
      }

      return State.error(e, s);
    }

    return State.error(e, s);
  }

  /** Run with fuel to avoid non-termination. */
  public static String run(ProgCore p){
    State st = load(p);
    int fuel = 200_000;
    while (fuel-- > 0) {
      if (st.kind == State.CtrlKind.ERROR) return "run-time error";
      if (st.isFinal()) return unload(st);
      st = transition(st);
    }
    return "run-time error";
  }
}
