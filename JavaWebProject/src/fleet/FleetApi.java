package fleet;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import web.Http;
import web.Json;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Receives the requests from fleet.html.
 *
 *   GET  /api/fleet               list the fleet
 *   POST /api/fleet/new           new ElectricCar / Car / Truck (Vehicle is abstract)
 *   POST /api/fleet/accelerate    final method accelerate(40) on every vehicle
 *   GET  /api/fleet/service       dynamic method dispatch: v.serviceCost()
 *   POST /api/fleet/charge        Chargeable: charge(), batteryStatus(), costOf()
 *   GET  /api/fleet/locate        Trackable: location()
 *   POST /api/fleet/clear
 *   GET  /api/fleet/info          what a class or interface declares
 */
public class FleetApi implements HttpHandler {

    // A superclass reference list holding subclass objects
    private final List<Vehicle> fleet = new ArrayList<>();
    private final Random random = new Random();

    public FleetApi() {
        fleet.add(new ElectricCar("KA01EV2026"));
        fleet.add(new Truck("KA05TR7788", 12));
        fleet.add(new Car("KA03CR1111", 7));
        Vehicle.TRAIL.clear();
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        Map<String, String> p = Http.params(ex);
        try {
            switch (Http.route(ex, "/api/fleet")) {
                case "/":           Http.json(ex, 200, list()); break;
                case "/new":        create(ex, p.getOrDefault("type", "")); break;
                case "/accelerate": accelerate(ex); break;
                case "/service":    service(ex); break;
                case "/charge":     charge(ex, find(p.get("reg"))); break;
                case "/locate":     locate(ex, find(p.get("reg"))); break;
                case "/clear":      fleet.clear(); Http.json(ex, 200, list()); break;
                case "/info":       info(ex, p.getOrDefault("name", "")); break;
                default: Http.error(ex, 404, "Unknown action");
            }
        } catch (IllegalArgumentException e) {
            Http.error(ex, 400, e.getMessage());
        }
    }

    private Vehicle find(String reg) {
        for (Vehicle v : fleet) if (v.getRegNo().equals(reg)) return v;
        throw new IllegalArgumentException("No vehicle " + reg);
    }

    private Json.Raw list() {
        List<Object> rows = new ArrayList<>();
        for (Vehicle v : fleet) {
            rows.add(Json.obj(
                    "reg", v.getRegNo(),
                    "type", v.getClass().getSimpleName(),
                    "speed", v.getSpeed(),
                    "max", v.maxSpeed(),                         // overridden per class
                    "battery", v instanceof ElectricCar ? ((ElectricCar) v).battery() : null,
                    "chargeable", v instanceof Chargeable,
                    "trackable", v instanceof Trackable));
        }
        return Json.obj("vehicles", rows, "created", Vehicle.created());
    }

    private String plate(String code) {
        return "KA0" + (1 + random.nextInt(9)) + code + (1000 + random.nextInt(9000));
    }

    private void create(HttpExchange ex, String type) throws IOException {
        Vehicle.TRAIL.clear();
        Vehicle v;
        switch (type) {
            case "ElectricCar": v = new ElectricCar(plate("EV")); break;
            case "Car":         v = new Car(plate("CR"), 7); break;
            case "Truck":       v = new Truck(plate("TR"), 12); break;
            case "Vehicle":
                // We cannot even write "new Vehicle(...)": the compiler refuses it.
                Http.json(ex, 200, Json.obj("compileError", true,
                        "source", "Vehicle v = new Vehicle(\"KA00XX0000\");",
                        "compiler", "error: Vehicle is abstract; cannot be instantiated", "data", list()));
                return;
            default: throw new IllegalArgumentException("Unknown type " + type);
        }
        fleet.add(v);
        if (fleet.size() > 6) fleet.remove(0);
        Http.json(ex, 200, Json.obj("trail", new ArrayList<>(Vehicle.TRAIL), "data", list()));
    }

    private void accelerate(HttpExchange ex) throws IOException {
        for (Vehicle v : fleet) v.accelerate(40);   // same final method, different maxSpeed()
        Http.json(ex, 200, list());
    }

    private void service(HttpExchange ex) throws IOException {
        StringBuilder sb = new StringBuilder("--- Fleet report ---");
        double total = 0;
        for (Vehicle v : fleet) {
            double cost = v.serviceCost();          // which version runs is decided at RUN time
            total += cost;
            sb.append(String.format("%n%-30s Rs %6.0f", v.describe(), cost));
        }
        sb.append(String.format("%nTotal service cost: Rs %.0f", total));
        Http.json(ex, 200, Json.obj("text", fleet.isEmpty() ? "No vehicles. Create some first." : sb.toString()));
    }

    private void charge(HttpExchange ex, Vehicle v) throws IOException {
        if (!(v instanceof Chargeable)) throw new IllegalArgumentException(v.getRegNo() + " is not Chargeable");
        ElectricCar ev = (ElectricCar) v;           // downcast after the instanceof check
        ev.charge(60);
        String text = ev.batteryStatus(ev.battery()) + "\nChargeable.costOf(30) = Rs " + Chargeable.costOf(30);
        Http.json(ex, 200, Json.obj("text", text, "data", list()));
    }

    private void locate(HttpExchange ex, Vehicle v) throws IOException {
        if (!(v instanceof Trackable)) throw new IllegalArgumentException(v.getRegNo() + " is not Trackable");
        Trackable t = (Trackable) v;                // interface reference
        Http.json(ex, 200, Json.obj("text", v.getRegNo() + " -> " + t.location()));
    }

    /** Short description of each class and interface, for the signs on the page. */
    private static final Map<String, String> INFO = new LinkedHashMap<>();
    static {
        INFO.put("Vehicle", "abstract class Vehicle: fields regNo, speed; abstract serviceCost(); final accelerate(); maxSpeed() = 120. Cannot be created with new.");
        INFO.put("Car", "class Car extends Vehicle implements Trackable: adds seats; overrides serviceCost() and describe(); has location().");
        INFO.put("Truck", "class Truck extends Vehicle: adds loadTonnes; overrides serviceCost() and maxSpeed() = 80.");
        INFO.put("ElectricCar", "final class ElectricCar extends Car implements Chargeable: third level; overrides serviceCost() and maxSpeed() = 160. Nothing can extend it.");
        INFO.put("Chargeable", "interface Chargeable: FULL = 100; abstract charge(); default batteryStatus(); static costOf(); private bar().");
        INFO.put("Trackable", "interface Trackable: one abstract method, location().");
    }

    private void info(HttpExchange ex, String name) throws IOException {
        String text = INFO.get(name);
        if (text == null) throw new IllegalArgumentException("Unknown class " + name);
        Http.json(ex, 200, Json.obj("text", text));
    }
}
