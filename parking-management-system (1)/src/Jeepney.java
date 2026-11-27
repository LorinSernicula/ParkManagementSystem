import java.util.Arrays;
import java.util.List; 

public class Jeepney extends Vehicle {
    public static final List<String> ALLOWED_ROUTES = 
        Arrays.asList("Ungka", "Jaro", "Mandurriao", "La Paz");

    private String route = null;

    public Jeepney(String plateNumber) {
        super(plateNumber);
        if (route == null || route.trim().isEmpty()) {
            throw new IllegalArgumentException("Jeepney route is required grr.");
        }
        String match = null;
        for (String r : ALLOWED_ROUTES) {
            if (r.equalsIgnoreCase(route.trim())) {
                match = r;
            }
        }
        if (match == null) {
            throw new IllegalArgumentException("Route not allowed: " + route + ". Allowed routes: " + ALLOWED_ROUTES);
        }
        this.route = match;
    }
    public String getRoute() { return route; }

    @Override public VehicleSize getSize() {
        return VehicleSize.JEEPNEY;
    }
    @Override public boolean isPublicUtility() {
        return true;
    }
    // provides desc. when Jeepney is printed, displays details (plate #, size, type)
    @Override public String toString() {
        return "Jeepney [Plate Number " + getPlateNumber() + ", Size: " + getSize() + ", Type: Public Utility Vehicle]";
    }
}