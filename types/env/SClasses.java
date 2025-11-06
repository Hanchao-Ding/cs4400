package types.env;

import types.ShapeType;
import java.util.*;

public final class SClasses {
  private final Map<String, ShapeType> map = new HashMap<>();
  public void put(String className, ShapeType shape) { map.put(className, shape); }
  public Optional<ShapeType> get(String className)   { return Optional.ofNullable(map.get(className)); }
  public boolean contains(String className)          { return map.containsKey(className); }
  public Map<String, ShapeType> snapshot()           { return Collections.unmodifiableMap(map); }
}
