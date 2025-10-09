import java.util.HashMap;
import java.util.Map;

public final class Env {
  private final Map<String,Integer> m = new HashMap<>();

  public Integer get(String x) { return m.get(x); }

  public Integer getLoc(String x) { return get(x); }

  public void put(String x, int loc) { m.put(x, loc); }

  public Env copy() { Env e = new Env(); e.m.putAll(this.m); return e; }
}
