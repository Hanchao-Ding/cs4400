import types.*;

import java.util.*;
import static java.util.Objects.requireNonNull;

public final class ClassTypeChecker {

  /** 
   * Build the class's "actual" Shape by validating names & order against the REQUIRED shape.
   * This uses the required Shape's types (so equals() will match exactly),
   * and enforces duplicate field/method/parameter checks.
   *
   * If the class fields/methods do not match names/order/arity of the required Shape,
   * throw TypeErrors.TypeError.
   */
  public ShapeType synthesizeClassShapeFromRequired(ClassNode cls, ShapeType required) {
    // --- duplicates in class fields ---
    Set<String> fieldNames = new HashSet<>();
    for (var d : cls.fields()) {
      if (!fieldNames.add(d.name())) throw new TypeErrors.DuplicateMember();
    }

    // names/order must match required fields
    var reqFields = required.fields();
    if (cls.fields().size() != reqFields.size()) throw new TypeErrors.TypeError();
    for (int i = 0; i < reqFields.size(); i++) {
      var df = cls.fields().get(i);
      var rf = reqFields.get(i);
      if (!df.name().equals(rf.name())) throw new TypeErrors.TypeError();
    }

    // --- duplicates in class methods ---
    Set<String> methodNames = new HashSet<>();
    for (var m : cls.methods()) {
      if (!methodNames.add(m.name())) throw new TypeErrors.DuplicateMember();
      var pnames = m.parameters();
      if (pnames.size() != new HashSet<>(pnames).size()) throw new TypeErrors.DuplicateMember();
    }

    // names must match required methods as a set
    var reqMethods = required.methods();
    if (cls.methods().size() != reqMethods.size()) throw new TypeErrors.TypeError();
    for (var m : cls.methods()) {
      boolean exists = reqMethods.stream().anyMatch(rm -> rm.name().equals(m.name()));
      if (!exists) throw new TypeErrors.TypeError();
    }

    // If all checks pass, the "actual" shape is exactly the required one.
    return required;
  }

  /** Check each method body against its signature in the given shape. */
  public void checkMethodsAgainstShape(ClassNode cls, ShapeType shape,
                                       ExpressionTypeChecker exprs,
                                       SClasses sclasses) {
    var dchk = new DeclarationTypeChecker(exprs);
    var schk = new StatementTypeChecker(exprs);
    var bchk = new BodyTypeChecker(dchk, schk, exprs);

    for (MethodNode m : cls.methods()) {
      // locate method type in shape
      MethodType sig = shape.methods().stream()
          .filter(mt -> mt.name().equals(m.name()))
          .findFirst().orElseThrow(TypeErrors.TypeError::new);

      // build method TVar with params
      TypeEnv tvar = new TypeEnv();
      var params = m.parameters();
      var ptypes = sig.parameterTypes();
      if (params.size() != ptypes.size()) throw new TypeErrors.TypeError();
      for (int i = 0; i < params.size(); i++) tvar.put(params.get(i), ptypes.get(i));

      // Figure 22 [body] for methods
      Type got = bchk.checkBody(m.declarations(), m.statements(), m.result(), tvar, sclasses);
      if (!got.equals(sig.returnType())) throw new TypeErrors.TypeError();
    }
  }
}
