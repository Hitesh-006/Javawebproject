package fleet;

import java.util.ArrayList;
import java.util.List;

/** Abstract class: the top of the hierarchy. You cannot write new Vehicle(...). */
public abstract class Vehicle {
    protected String regNo;               // protected: visible to subclasses and this package
    protected int speed;
    private static int created = 0;

    /** Constructors write here, so the web page can show the order they ran in. */
    static final List<String> TRAIL = new ArrayList<>();

    protected Vehicle(String regNo) {
        this.regNo = regNo;
        created++;
        log("1. Vehicle constructor (" + regNo + ")");
    }

    static void log(String line) {
        TRAIL.add(line);
        System.out.println(line);
    }

    abstract double serviceCost();        // abstract method: no body

    String describe() {                   // can be overridden
        return getClass().getSimpleName() + " " + regNo;
    }

    /** final method: subclasses cannot override it. */
    final void accelerate(int by) {
        speed = Math.min(speed + by, maxSpeed());
    }

    int maxSpeed() { return 120; }

    public String getRegNo() { return regNo; }
    public int getSpeed() { return speed; }

    static int created() { return created; }
}
