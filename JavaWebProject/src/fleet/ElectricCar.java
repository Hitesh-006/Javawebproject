package fleet;

/** Level 3 (multilevel: Vehicle -> Car -> ElectricCar). final: nothing can extend it. */
public final class ElectricCar extends Car implements Chargeable {
    private int battery = 40;

    public ElectricCar(String regNo) {
        super(regNo, 5);
        log("3. ElectricCar constructor");
    }

    @Override
    public void charge(int minutes) {
        battery = Math.min(FULL, battery + minutes / 2);
    }

    @Override
    double serviceCost() { return super.serviceCost() * 0.6; }   // 60% of a normal car

    @Override
    int maxSpeed() { return 160; }

    public int battery() { return battery; }
}
