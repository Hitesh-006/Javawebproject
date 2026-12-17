package fleet;

/** Another Level 2 class: Truck IS-A Vehicle. */
public class Truck extends Vehicle {
    private double loadTonnes;

    public Truck(String regNo, double loadTonnes) {
        super(regNo);
        this.loadTonnes = loadTonnes;
        log("2. Truck constructor");
    }

    @Override
    double serviceCost() { return 6000 + loadTonnes * 500; }

    @Override
    int maxSpeed() { return 80; }
}
