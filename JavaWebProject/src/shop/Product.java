package shop;

/** A product. Price and stock use WRAPPER classes (Double, Integer), not primitives. */
public class Product {
    final int id;
    final String name;
    final Category category;
    final Double price;
    Integer stock;

    public Product(int id, String name, Category category, double price, int stock) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;     // autoboxing: double -> Double
        this.stock = stock;     // autoboxing: int -> Integer
    }
}
