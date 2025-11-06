import types.*;

import java.util.*;
import static java.util.Objects.requireNonNull;

public final class SystemTypeChecker {
  private final ExpressionTypeChecker exprs;
  private final DeclarationTypeChecker decls;
  private final StatementTypeChecker   stmts;
  private final BodyTypeChecker        body;
  private final ClassTypeChecker       clsChk;

  public SystemTypeChecker(ExpressionTypeChecker exprs) {
    this.exprs = requireNonNull(exprs);
    this.decls = new DeclarationTypeChecker(exprs);
    this.stmts = new StatementTypeChecker(exprs);
    this.body  = new BodyTypeChecker(decls, stmts, exprs);
    this.clsChk= new ClassTypeChecker();
  }

  /** Orchestrates Figures 20–22 on a **GoodTypedSystemNode**. */
  public void checkTypedSystem(GoodTypedSystemNode sys) {
    // Distinct module names
    ensureDistinctModuleNames(sys.modules());

    // Index modules by name
    Map<String, TypedModule> modules = indexModules(sys.modules());

    // Imports fold → SClasses from declared shapes of imported modules
    SClasses sclasses = buildSClassesFromImports(sys.modules(), modules);

    // Validate each typed module
    for (TypedModule m : sys.modules()) {
      ClassNode cls      = m.clazz();
      ShapeType required = m.shape();

      // Synthesize "actual" class shape strictly from required (enforce names/order/dups)
      ShapeType actual   = clsChk.synthesizeClassShapeFromRequired(cls, required);
      if (!actual.equals(required)) throw new TypeErrors.TypeError(); // defensive (should be equal)

      // Methods against shape
      clsChk.checkMethodsAgainstShape(cls, actual, exprs, sclasses);

      // Make this class visible by its name
      sclasses.put(cls.name(), actual);
    }

    // Top-level body must produce Number
    TypeEnv tvar = new TypeEnv();
    Type result  = body.checkBody(sys.declarations(), sys.statements(), sys.expression(), tvar, sclasses);
    if (!(result instanceof NumberType)) throw new TypeErrors.TypeError();
  }

  // ===== helpers =====
  private static void ensureDistinctModuleNames(List<TypedModule> ms) {
    Set<String> seen = new HashSet<>();
    for (TypedModule m : ms) if (!seen.add(m.name())) throw new TypeErrors.DuplicateModule();
  }

  private static Map<String, TypedModule> indexModules(List<TypedModule> ms) {
    Map<String, TypedModule> m = new HashMap<>();
    for (TypedModule x : ms) {
      if (m.put(x.name(), x) != null) throw new TypeErrors.DuplicateModule();
    }
    return m;
  }

  /** [imports] + [an import] */
  private static SClasses buildSClassesFromImports(List<TypedModule> inOrder, Map<String, TypedModule> modulesByName) {
    SClasses sc = new SClasses();
    for (TypedModule m : inOrder) {
      for (ImportNode imp : m.imports()) {
        String modName = imp.moduleName();
        TypedModule target = modulesByName.get(modName);
        if (target == null) continue; // earlier validity pass should catch this
        String className   = target.clazz().name();
        ShapeType contract = target.shape(); // the declared contract shape
        sc.put(className, contract);
      }
    }
    return sc;
  }
}
