package types.errors;

public final class TypeErrors {
  private TypeErrors() {}
  public static final class ParserError     extends RuntimeException { public ParserError(){super("parser error");} }
  public static final class DuplicateModule extends RuntimeException { public DuplicateModule(){super("duplicate module name");} }
  public static final class DuplicateMember extends RuntimeException { public DuplicateMember(){super("duplicate method, field, or parameter name");} }
  public static final class Undeclared      extends RuntimeException { public Undeclared(){super("undeclared variable error");} }
  public static final class TypeError       extends RuntimeException { public TypeError(){super("type error");} }
  public static final class RunTime         extends RuntimeException { public RunTime(){super("run-time error");} }
}