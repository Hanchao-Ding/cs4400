import java.util.HashMap;
import java.util.Map;

public final class Store {
  private final Map<Integer,Double> m = new HashMap<>();
  public Double get(int loc){ return m.get(loc); }
  public void put(int loc, double v){ m.put(loc, v); }
  public boolean contains(int loc){ return m.containsKey(loc); }
  public Map<Integer,Double> raw(){ return m; }
}
