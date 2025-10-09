import java.io.*;
import java.util.*;
import jfkbits.*;

public final class CoreParser {
  private static final Set<String> KW = Set.of("if0","while0","block","def","=","/","+","==");

  public static ProgCore parse(Reader r) throws IOException {
    try {
      String input = readAll(r);
      LispTokenizer tzr = new LispTokenizer(new StringReader(input));
      LispParser lp = new LispParser(tzr);
      LispParser.Expr root = lp.parseExpr();
      return parseProgram(root);
    } catch (Exception e) {
      return null; // parser error
    }
  }

  // Program ::= (Declaration* Statement* Expression)
  private static ProgCore parseProgram(Object expr) {
    if (!(expr instanceof ExprList L)) return null;
    if (L.size() < 1) return null;

    var ds = new ArrayList<Decl>();
    var ss = new ArrayList<Stmt>();

    int i = 0;
    // Declaration*
    while (i < L.size() && isDecl(L.get(i))) {
      Decl d = parseDecl(L.get(i));
      if (d == null) return null;
      ds.add(d); i++;
    }
    // Statement*
    while (i < L.size() - 1) {
      Stmt s = parseStmt(L.get(i));
      if (s == null) return null;
      ss.add(s); i++;
    }
    if (i != L.size() - 1) return null;
    Expr e = parseExpr(L.get(i));
    if (e == null) return null;
    return new ProgCore(ds, ss, e);
  }

  // Declaration ::= (def Variable Expression)
  private static boolean isDecl(Object e){
    return (e instanceof ExprList L) &&
           L.size()==3 && isAtomText(L.get(0),"def") && isVariable(L.get(1));
  }
  private static Decl parseDecl(Object e){
    var L=(ExprList)e;
    String x=((Atom)L.get(1)).toString();
    Expr rhs=parseExpr(L.get(2));
    if (rhs==null) return null;
    return new Decl(x, rhs);
  }

  // Statement ::= (x = Expr) | (if0 Expr Block Block) | (while0 Expr Block)
  private static Stmt parseStmt(Object e){
    if (e instanceof StringAtom) return null;
    if (!(e instanceof ExprList L) || L.isEmpty()) return null;

    // (x = Expr)
    if (L.size()==3 && isVariable(L.get(0)) && isAtomText(L.get(1),"=")) {
      String x=((Atom)L.get(0)).toString();
      Expr rhs=parseExpr(L.get(2)); if (rhs==null) return null;
      return new Assign(x, rhs);
    }
    // (if0 Expr Block Block)
    if (L.size()==4 && isAtomText(L.get(0),"if0")) {
      Expr tst=parseExpr(L.get(1));
      var thn=parseBlock(L.get(2));
      var els=parseBlock(L.get(3));
      if (tst==null || thn==null || els==null) return null;
      return new If0(tst, thn, els);
    }
    // (while0 Expr Block)
    if (L.size()==3 && isAtomText(L.get(0),"while0")) {
      Expr tst=parseExpr(L.get(1));
      var body=parseBlock(L.get(2));
      if (tst==null || body==null) return null;
      return new While0(tst, body);
    }
    return null;
  }

  // Block ::= Statement | (block Declaration* Statement+)
  // Represent as: when concrete (block ...), return a *synthetic* single Stmt: Block
  // where Block.stmts holds the body statements, and Block.decls holds local decls.
  private static java.util.List<Stmt> parseBlock(Object e){
    if (e instanceof StringAtom) return null;
    if (e instanceof ExprList L) {
      if (!L.isEmpty() && isAtomText(L.get(0),"block")) {
        if (L.size() < 2) return null;
        var ds = new ArrayList<Decl>();
        var ss = new ArrayList<Stmt>();
        int i=1;
        while (i < L.size() && isDecl(L.get(i))) {
          Decl d = parseDecl(L.get(i)); if (d==null) return null;
          ds.add(d); i++;
        }
        if (i >= L.size()) return null; // need at least one Stmt
        for (; i < L.size(); i++) {
          Stmt s = parseStmt(L.get(i)); if (s==null) return null;
          ss.add(s);
        }
        // Return a singleton list containing a Block stmt
        return java.util.List.of(new Block(ds, ss));
      }
      // Single statement as block
      Stmt s = parseStmt(e); if (s==null) return null;
      return java.util.List.of(s);
    }
    return null;
  }

  // Expression ::= GoodNumber | Variable | (y + z) | (y / z) | (y == z)
  private static Expr parseExpr(Object e){
    if (e instanceof StringAtom) return null;

    if (e instanceof Atom a) {
      String s=a.toString();
      if (isGoodNumberText(s)) return new Num(Double.parseDouble(s));
      if (isVariable(a))       return new Var(s);
      return null;
    }
    if (e instanceof ExprList L) {
      if (L.size()==3 && isVariable(L.get(0)) && isVariable(L.get(2))) {
        Var y = new Var(((Atom)L.get(0)).toString());
        Var z = new Var(((Atom)L.get(2)).toString());
        if (isAtomText(L.get(1),"+"))  return new Add(y,z);
        if (isAtomText(L.get(1),"/"))  return new Div(y,z);
        if (isAtomText(L.get(1),"==")) return new EqEq(y,z);
      }
      return null;
    }
    return null;
  }

  private static boolean isAtomText(Object o,String t){ return (o instanceof Atom a) && t.equals(a.toString()); }
  private static boolean isVariable(Object o){
    if (!(o instanceof Atom a)) return false;
    String s=a.toString(); if (KW.contains(s)) return false;
    return s.matches("[A-Za-z]{1,20}");
  }
  private static boolean isGoodNumberText(String s){
    if (s==null || !s.contains(".")) return false;
    try { double v=Double.parseDouble(s); return v>=-1000.0 && v<=1000.0; }
    catch(NumberFormatException e){ return false; }
  }
  private static String readAll(Reader r)throws IOException{
    var br=new BufferedReader(r); var sb=new StringBuilder(); String line; boolean first=true;
    while((line=br.readLine())!=null){ if(!first) sb.append('\n'); sb.append(line); first=false; }
    return sb.toString();
  }
}
