import types.*;

import java.util.*;
import static java.util.Objects.requireNonNull;

public final class DeclarationTypeChecker {
  private final ExpressionTypeChecker exprs;

  public DeclarationTypeChecker(ExpressionTypeChecker exprs) {
    this.exprs = requireNonNull(exprs);
  }

  public void checkDecls(List<DeclarationNode> decls, TypeEnv tvar, SClasses sclasses) {
    for (DeclarationNode d : decls) checkDecl(d, tvar, sclasses);
  }

  //SClasses, TVar0 ⊢ (def x exp) ⟹ TVar0[x : T]
  public void checkDecl(DeclarationNode decl, TypeEnv tvar, SClasses sclasses) {
    String name = decl.name();
    Type found  = exprs.synth(decl.value(), tvar, sclasses);
    tvar.put(name, found);
  }
}
