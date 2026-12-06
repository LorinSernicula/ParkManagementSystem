import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Jeepney extends Vehicle {

    // These are the only routes accepted by the system.
    public static final List<String> ALLOWED_ROUTES =
        Collections.unmodifiableList(Arrays.asList(
            "Ungka",
            "Jaro",
            "Mandurriao",
            "La Paz"
        ));

    private final String route;

    public Jeepney(String plateNumber, String route) {
        super(plateNumber);
        this.route = validateRoute(route);
    }

    // Checks whether the supplied route matches an allowed route.
    // Returns the correctly formatted route name.
    private String validateRoute(String route) {

        if (route == null || route.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Jeepney route is required."
            );
        }

        for (String allowedRoute : ALLOWED_ROUTES) {
            if (allowedRoute.equalsIgnoreCase(route.trim())) {
                return allowedRoute;
            }
        }

        throw new IllegalArgumentException(
            "Route not allowed: " + route
            + ". Allowed routes: " + ALLOWED_ROUTES
        );
    }

    public String getRoute() {
        return route;
    }

    @Override
    public VehicleSize getSize() {
        return VehicleSize.JEEPNEY;
    }

    @Override
    public boolean isPublicUtility() {
        return true;
    }

    @Override
    public String toString() {
        return "Jeepney [Plate Number: " + getPlateNumber()
            + ", Size: " + getSize()
            + ", Route: " + route
            + ", Type: Public Utility Vehicle]";
    }
}


