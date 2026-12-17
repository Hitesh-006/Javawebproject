package shop;

/** Enum with a constructor, a field and methods: enums are classes. */
public enum OrderStatus {
    PLACED("Order placed"),
    PACKED("Packed at warehouse"),
    SHIPPED("On the way"),
    DELIVERED("Delivered");

    private final String label;

    OrderStatus(String label) {          // runs once for each constant
        this.label = label;
    }

    public String label() { return label; }

    /** The next status, using values() and ordinal(). */
    public OrderStatus next() {
        OrderStatus[] all = values();
        return ordinal() < all.length - 1 ? all[ordinal() + 1] : this;
    }
}
