import java.util.List;

// A jeepney has no plate number here: it is identified by its route ("Route 12").
// Because the route is the identity, each route can have only one registered jeepney.
public class Jeepney extends Vehicle {

    // routes are defined once, in JeepneyRouteGuide
    public static final List<String> ALLOWED_ROUTES = JeepneyRouteGuide.getRouteNames();

    private final String route;     // full route name from the guide

    public Jeepney(String route) {
        super(identifierFor(route));
        this.route = JeepneyRouteGuide.normalizeRoute(route);
    }

    // short ID such as "Route 12"; also rejects routes that are not in the guide
    private static String identifierFor(String route) {
        if (route == null || route.trim().isEmpty()) {
            throw new IllegalArgumentException("Jeepney route is required.");
        }
        JeepneyRouteGuide.RouteInfo info = JeepneyRouteGuide.getRoute(route);
        if (info == null) {
            throw new IllegalArgumentException("Route not allowed: " + route
                    + ". Allowed route numbers: " + JeepneyRouteGuide.getRouteNumbers());
        }
        return "Route " + info.getNumber();
    }

    public String getRoute() { return route; }

    @Override public VehicleSize getSize() {
        return VehicleSize.JEEPNEY;
    }

    @Override public boolean isPublicUtility() {
        return true;
    }

    @Override public String toString() {
        return "Jeepney [" + route + ", Size: " + getSize() + ", Type: Public Utility Vehicle]";
    }
}
