import types.*;

import java.util.*;
import static java.util.Objects.requireNonNull;

public final class StatementTypeChecker {
  private final ExpressionTypeChecker exprs;

  public StatementTypeChecker(ExpressionTypeChecker exprs) {
    this.exprs = requireNonNull(exprs);
  }

  public void checkStmts(List<StatementNode> stmts, TypeEnv tvar, SClasses sclasses) {
    for (StatementNode s : stmts) checkStmt(s, tvar, sclasses);
  }

  public void checkStmt(StatementNode s, TypeEnv tvar, SClasses sclasses) {
    if (s instanceof AssignmentNode asg) {
      // [assignment]
      String x = asg.variableName();
      Type tx  = tvar.lookup(x).orElseThrow(TypeErrors.Undeclared::new);
      Type te  = exprs.synth(asg.value(), tvar, sclasses);
      if (!tx.equals(te)) throw new TypeErrors.TypeError();
      return;
    }

    if (s instanceof If0Node iff) {
      // [conditional]
      Type tcond = exprs.synth(iff.test(), tvar, sclasses);
      if (!(tcond instanceof NumberType)) throw new TypeErrors.TypeError();
      checkStmts(iff.thenStatements(), tvar, sclasses);
      checkStmts(iff.elseStatements(), tvar, sclasses);
      return;
    }

    if (s instanceof While0Node wh) {
      // [loop]
      Type tcond = exprs.synth(wh.test(), tvar, sclasses);
      if (!(tcond instanceof NumberType)) throw new TypeErrors.TypeError();
      checkStmts(wh.body(), tvar, sclasses);
      return;
    }

    if (s instanceof FieldMutationNode fm) {
      // [field mutation] (o -> f = exp)
      Type tobj = exprs.synth(fm.object(), tvar, sclasses);
      if (!(tobj instanceof ShapeType shape)) throw new TypeErrors.TypeError();
      String f = fm.fieldName();

      // find field type by name
      Type tf = shape.fields().stream()
          .filter(ft -> ft.name().equals(f))
          .findFirst().orElseThrow(TypeErrors.TypeError::new)
          .type();

      Type tv = exprs.synth(fm.value(), tvar, sclasses);
      if (!tf.equals(tv)) throw new TypeErrors.TypeError();
      return;
    }

    // If a bare block as a Statement (not Expression), handle here if needed.
    throw new UnsupportedOperationException("Unknown statement node: " + s.getClass().getSimpleName());
  }
}
