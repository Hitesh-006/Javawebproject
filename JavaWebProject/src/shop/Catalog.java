package shop;

import java.util.ArrayList;
import java.util.List;

/** Generic class with ONE type parameter: works for any type T. */
public class Catalog<T> {
    private final List<T> items = new ArrayList<>();

    public void add(T item) { items.add(item); }
    public T get(int i) { return items.get(i); }
    public int size() { return items.size(); }
}
