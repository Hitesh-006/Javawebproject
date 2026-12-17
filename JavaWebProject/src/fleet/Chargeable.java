package fleet;

/** Interface with an abstract, a default, a static and a private method. */
public interface Chargeable {
    int FULL = 100;                       // interface fields are public static final

    void charge(int minutes);             // abstract: every implementing class must write it

    default String batteryStatus(int level) {            // default method
        return "Battery " + level + "% " + bar(level);
    }

    static double costOf(int units) {                     // static method
        return units * 8.5;               // Rs 8.5 per unit
    }

    private String bar(int level) {                       // private helper (Java 9+)
        return "[" + "|".repeat(level / 10) + " ".repeat(10 - level / 10) + "]";
    }
}
