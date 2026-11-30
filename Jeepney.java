public class Jeepney extends Vehicle {

    private final String route;

    public Jeepney(String plateNumber, String route) {
        super(plateNumber);
        if (route == null || route.trim().isEmpty()) {
            throw new IllegalArgumentException("Jeepney route is required.");
        }
        String match = JeepneyRouteGuide.normalizeRoute(route);
        if (match == null) {
            throw new IllegalArgumentException("Route not allowed: " + route
                    + ". Allowed routes: " + JeepneyRouteGuide.getRouteNames());
        }
        this.route = match;
    }

    public String getRoute() { return route; }

    // route details (terminal + stops) straight from the guide
    public String getRouteGuide() { return JeepneyRouteGuide.describe(route); }

    @Override public VehicleSize getSize() {
        return VehicleSize.JEEPNEY;
    }

    @Override public boolean isPublicUtility() {
        return true;
    }

    @Override public String toString() {
        return "Jeepney [Plate Number " + getPlateNumber() + ", Route: " + route
                + ", Size: " + getSize() + ", Type: Public Utility Vehicle]";
    }
}
