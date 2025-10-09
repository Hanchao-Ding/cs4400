import java.util.*;

public final class Validity {
  // checks: every Var ref and Assign LHS must have a (local or global) def
  public static boolean check(ProgCore p){
    Deque<Set<String>> scopes = new ArrayDeque<>();
    scopes.push(new HashSet<>()); // global

    // global defs first
    for (Decl d : p.decls) {
      scopes.peek().add(d.x);
      if (!exprOK(d.ex, scopes)) return false;
    }
    for (Stmt s : p.stmts) if (!stmtOK(s, scopes)) return false;
    return exprOK(p.e, scopes);
  }

  private static boolean stmtOK(Stmt s, Deque<Set<String>> S){
    if (s instanceof Assign a) {
      if (!inScope(a.x, S)) return false;
      return exprOK(a.ex, S);
    }
    if (s instanceof If0 i) {
      return exprOK(i.tst, S) && stmtsOK(i.thn, S) && stmtsOK(i.els, S);
    }
    if (s instanceof While0 w) {
      return exprOK(w.tst, S) && stmtsOK(w.body, S);
    }
    if (s instanceof Block b) {
      S.push(new HashSet<>());               // new scope
      for (Decl d : b.decls) {
        if (!exprOK(d.ex, S)) { S.pop(); return false; }
        S.peek().add(d.x);
      }
      for (Stmt ss : b.stmts) if (!stmtOK(ss, S)) { S.pop(); return false; }
      S.pop();
      return true;
    }
    return false;
  }

  private static boolean stmtsOK(java.util.List<Stmt> list, Deque<Set<String>> S){
    for (Stmt s : list) if (!stmtOK(s, S)) return false;
    return true;
  }

  private static boolean exprOK(Expr e, Deque<Set<String>> S){
    if (e instanceof Num) return true;
    if (e instanceof Var v) return inScope(v.name, S);
    if (e instanceof Add a) return exprOK(a.y,S) && exprOK(a.z,S);
    if (e instanceof Div d) return exprOK(d.y,S) && exprOK(d.z,S);
    if (e instanceof EqEq q) return exprOK(q.y,S) && exprOK(q.z,S);
    return false;
  }

  private static boolean inScope(String x, Deque<Set<String>> S){
    for (Set<String> sc : S) if (sc.contains(x)) return true;
    return false;
  }
}
