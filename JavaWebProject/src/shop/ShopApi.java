package shop;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import web.Http;
import web.Json;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Receives the requests from shop.html.
 *
 *   GET  /api/shop              products (optional ?category=BOOKS), cart, order
 *   GET  /api/shop/valueof      Category.valueOf(name)
 *   POST /api/shop/add          id, qty (typed as text)
 *   POST /api/shop/remove       index of the cart line
 *   POST /api/shop/express      on = "true" / "false"
 *   POST /api/shop/place        place the order
 *   POST /api/shop/next         move the order to the next status
 */
public class ShopApi implements HttpHandler {

    private final Catalog<Product> catalog = new Catalog<>();
    private final List<Pair<Product, Integer>> cart = new ArrayList<>();   // generic Pair as a cart line
    private Boolean express = Boolean.FALSE;                                // wrapper type
    private Pair<String, OrderStatus> order = null;
    private int orderNo = 5000;

    public ShopApi() {
        catalog.add(new Product(0, "Wireless Earbuds", Category.ELECTRONICS, 1999, 12));
        catalog.add(new Product(1, "Java Reference", Category.BOOKS, 899, 5));
        catalog.add(new Product(2, "Cotton T-Shirt", Category.CLOTHING, 499, 30));
        catalog.add(new Product(3, "Basmati Rice 5kg", Category.GROCERY, 650, 0));
        catalog.add(new Product(4, "USB-C Charger", Category.ELECTRONICS, 799, 8));
        catalog.add(new Product(5, "DSA Workbook", Category.BOOKS, 349, 15));
        catalog.add(new Product(6, "Denim Jacket", Category.CLOTHING, 1499, 3));
        catalog.add(new Product(7, "Filter Coffee 500g", Category.GROCERY, 320, 20));
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        Map<String, String> p = Http.params(ex);
        try {
            switch (Http.route(ex, "/api/shop")) {
                case "/":        Http.json(ex, 200, state(p.get("category"), null)); break;
                case "/valueof": valueOf(ex, p.getOrDefault("name", "")); break;
                case "/add":     add(ex, p); break;
                case "/remove":  remove(ex, p.getOrDefault("index", ""), p.get("category")); break;
                case "/express":
                    express = Boolean.valueOf(p.getOrDefault("on", "false"));    // String -> Boolean
                    Http.json(ex, 200, state(p.get("category"), null));
                    break;
                case "/place":   place(ex, p.get("category")); break;
                case "/next":
                    if (order != null) order = new Pair<>(order.getKey(), order.getValue().next());
                    Http.json(ex, 200, state(p.get("category"), null));
                    break;
                default: Http.error(ex, 404, "Unknown action");
            }
        } catch (IllegalArgumentException e) {
            Http.error(ex, 400, e.getMessage());
        }
    }

    /** GST rate for a category: a traditional switch on an enum. */
    static String gst(Category c) {
        switch (c) {
            case ELECTRONICS: return "18%";
            case CLOTHING:    return "12%";
            default:          return "0%";     // BOOKS, GROCERY
        }
    }

    /** Cart total: autoboxing and unboxing inside an expression. */
    private Double total() {
        Double total = 0.0;
        for (Pair<Product, Integer> line : cart) {
            total += line.getKey().price * line.getValue();   // Double * Integer: unboxed, multiplied, reboxed
        }
        if (!cart.isEmpty() && express) total += 99;           // Boolean unboxed in the if
        return total;
    }

    private Json.Raw state(String categoryName, String message) {
        Category filter = (categoryName == null || categoryName.isEmpty()) ? null : Category.valueOf(categoryName);

        List<Object> cats = new ArrayList<>();
        for (Category c : Category.values()) {                 // values(): every constant in order
            cats.add(Json.obj("name", c.name(), "ordinal", c.ordinal()));
        }
        List<Object> products = new ArrayList<>();
        for (int i = 0; i < catalog.size(); i++) {
            Product pr = catalog.get(i);                        // no cast needed: Catalog<Product>
            if (filter != null && pr.category != filter) continue;   // enums compared with ==
            products.add(Json.obj("id", pr.id, "name", pr.name, "category", pr.category.name(),
                    "gst", gst(pr.category), "price", pr.price, "stock", pr.stock));
        }
        List<Object> lines = new ArrayList<>();
        for (Pair<Product, Integer> line : cart) {
            lines.add(Json.obj("name", line.getKey().name, "qty", line.getValue(),
                    "amount", line.getKey().price * line.getValue()));
        }
        Object ord = null;
        if (order != null) {
            List<Object> steps = new ArrayList<>();
            for (OrderStatus s : OrderStatus.values()) steps.add(Json.obj("name", s.name(), "ordinal", s.ordinal()));
            ord = Json.obj("id", order.getKey(), "status", order.getValue().name(),
                    "ordinal", order.getValue().ordinal(), "label", order.getValue().label(), "steps", steps);
        }
        return Json.obj("categories", cats, "filter", filter == null ? null : filter.name(), "products", products,
                "cart", lines, "express", express, "total", total(), "order", ord, "message", message);
    }

    /** Category.valueOf(text): exact name, or IllegalArgumentException. */
    private void valueOf(HttpExchange ex, String name) throws IOException {
        try {
            Category c = Category.valueOf(name);
            Http.json(ex, 200, Json.obj("name", c.name(), "ordinal", c.ordinal()));
        } catch (IllegalArgumentException e) {
            String hint = "";
            for (Category c : Category.values()) {
                if (c.name().equals(name.toUpperCase())) hint = " (valueOf is case-sensitive: try " + c.name() + ")";
            }
            Http.error(ex, 400, "IllegalArgumentException: " + e.getMessage() + hint);
        }
    }

    private void add(HttpExchange ex, Map<String, String> p) throws IOException {
        int id = Integer.parseInt(p.getOrDefault("id", "-1"));
        if (id < 0 || id >= catalog.size()) throw new IllegalArgumentException("No product " + id);
        Product pr = catalog.get(id);
        String text = p.getOrDefault("qty", "").trim();

        // Character wrapper: check every character before parsing
        if (text.isEmpty()) throw new IllegalArgumentException("Enter a quantity.");
        for (char ch : text.toCharArray()) {
            if (!Character.isDigit(ch)) {
                throw new IllegalArgumentException("'" + ch + "' is not a digit, so Integer.valueOf(\"" + text + "\") would fail.");
            }
        }
        Integer qty = Integer.valueOf(text);                   // String -> Integer
        if (qty < 1) throw new IllegalArgumentException("Quantity must be at least 1.");
        if (qty > pr.stock) throw new IllegalArgumentException("Only " + pr.stock + " left in stock.");   // unboxed compare

        pr.stock -= qty;                                       // unbox, subtract, rebox
        for (Pair<Product, Integer> line : cart) {
            if (line.getKey() == pr) {                         // same object already in the cart
                line.setValue(line.getValue() + qty);
                Http.json(ex, 200, state(p.get("category"), "Added " + qty + " more " + pr.name + "."));
                return;
            }
        }
        cart.add(new Pair<>(pr, qty));                         // qty is an Integer object
        Http.json(ex, 200, state(p.get("category"), "Added " + qty + " x " + pr.name + "."));
    }

    private void remove(HttpExchange ex, String index, String category) throws IOException {
        int i = Integer.parseInt(index);
        if (i < 0 || i >= cart.size()) throw new IllegalArgumentException("No cart line " + i);
        Pair<Product, Integer> line = cart.remove(i);
        line.getKey().stock += line.getValue();                // put the stock back
        Http.json(ex, 200, state(category, "Removed " + line.getKey().name + "."));
    }

    private void place(HttpExchange ex, String category) throws IOException {
        if (cart.isEmpty()) throw new IllegalArgumentException("The cart is empty.");
        Double total = total();
        orderNo++;
        order = new Pair<>("ORD-" + orderNo, OrderStatus.PLACED);
        cart.clear();
        Http.json(ex, 200, state(category, "Order " + order.getKey() + " placed. Total Rs " + String.format("%.0f", total) + "."));
    }
}
