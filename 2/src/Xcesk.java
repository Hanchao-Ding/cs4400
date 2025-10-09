import java.io.InputStreamReader;

public final class Xcesk {
  public static void main(String[] args) {
    try {
      ProgCore ast = CoreParser.parse(new InputStreamReader(System.in));
      if (ast == null) { System.out.print("\"parser error\""); return; }

      boolean ok = Validity.check(ast);
      if (!ok) { System.out.print("\"undeclared variable error\""); return; }

      String out = CESK.run(ast);
      System.out.print(out);
    } catch (Exception e) {
      System.out.print("\"parser error\"");
    }
  }
}
