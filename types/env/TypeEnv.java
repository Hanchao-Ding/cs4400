package types.env;

import types.Type;
import java.util.*;

public final class TypeEnv {
  private final Deque<Map<String, Type>> scopes = new ArrayDeque<>();
  public TypeEnv() { push(); }
  public void push() { scopes.push(new HashMap<>()); }
  public void pop()  { scopes.pop(); }
  public void put(String x, Type t) { scopes.peek().put(x, t); }
  public Optional<Type> lookup(String x) {
    for (var m : scopes) if (m.containsKey(x)) return Optional.of(m.get(x));
    return Optional.empty();
  }
}