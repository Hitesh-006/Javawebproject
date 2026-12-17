package fleet;

/** Level 2: Car IS-A Vehicle, and it can be tracked. */
public class Car extends Vehicle implements Trackable {
    protected int seats;

    public Car(String regNo, int seats) {
        super(regNo);                     // must be first: builds the Vehicle part
        this.seats = seats;
        log("2. Car constructor");
    }

    @Override
    double serviceCost() { return 2500 + seats * 100; }

    @Override
    String describe() {
        return super.describe() + ", " + seats + " seats";   // calls Vehicle's version
    }

    @Override
    public String location() { return "GPS: 12.97N 77.59E"; }
}
