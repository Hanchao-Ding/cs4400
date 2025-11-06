import types.*;

import java.util.*;
import static java.util.Objects.requireNonNull;

public final class BodyTypeChecker {
  private final DeclarationTypeChecker decls;
  private final StatementTypeChecker   stmts;
  private final ExpressionTypeChecker  exprs;

  public BodyTypeChecker(DeclarationTypeChecker d, StatementTypeChecker s, ExpressionTypeChecker e) {
    this.decls = requireNonNull(d);
    this.stmts = requireNonNull(s);
    this.exprs = requireNonNull(e);
  }

  //[body]  SClasses ⊢ def* stmt* exp ⟹ T 
  public Type checkBody(List<DeclarationNode> defs,
                        List<StatementNode> statements,
                        ExpressionNode finalExpr,
                        TypeEnv tvar, SClasses sclasses) {
    decls.checkDecls(defs, tvar, sclasses);
    stmts.checkStmts(statements, tvar, sclasses);
    return exprs.synth(finalExpr, tvar, sclasses);
  }

  //1block as an expression: (block def* stmt* expr) 
  public Type checkBlockExpr(BlockNode block, TypeEnv tvar, SClasses sclasses) {
    tvar.push();
    Type t = checkBody(block.declarations(), block.statements(), block.expression(), tvar, sclasses);
    tvar.pop();
    return t;
  }
}
