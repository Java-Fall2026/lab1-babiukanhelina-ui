package ua.restaurant.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class EntityRepository<T> {
    private final Map<String, T> items = new LinkedHashMap<>();
    private final Function<T, String> identity;
    public EntityRepository(Function<T, String> identity) { this.identity = identity; }
    public boolean add(T value) {
        String key = identity.apply(value);
        if (items.containsKey(key)) return false;
        items.put(key, value);
        return true;
    }
    public List<T> findAll() { return List.copyOf(items.values()); }
    public int size() { return items.size(); }
}
