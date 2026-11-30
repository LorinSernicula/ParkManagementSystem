import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Jeepney route guide / index.
 *
 * Two HashMap indexes:
 *   ROUTES     : route name (lowercase)  -> RouteInfo
 *   STOP_INDEX : stop name  (lowercase)  -> routes that pass through that stop
 *
 * NOTE: the terminals and stops below are SAMPLE DATA. Replace them with your
 * group's real route data; nothing else in the code needs to change.
 */
public final class JeepneyRouteGuide {

    // ---------- one route entry ----------
    public static final class RouteInfo {
        private final String name;
        private final String terminal;
        private final List<String> stops;

        private RouteInfo(String name, String terminal, List<String> stops) {
            this.name = name;
            this.terminal = terminal;
            this.stops = Collections.unmodifiableList(new ArrayList<>(stops));
        }

        public String getName()          { return name; }
        public String getTerminal()      { return terminal; }
        public List<String> getStops()   { return stops; }

        @Override
        public String toString() {
            return name + ": " + String.join(" -> ", stops) + " (terminal: " + terminal + ")";
        }
    }

    // LinkedHashMap keeps routes in the order they were added (nice for dropdowns)
    private static final Map<String, RouteInfo> ROUTES = new LinkedHashMap<>();
    private static final Map<String, List<RouteInfo>> STOP_INDEX = new HashMap<>();

    static {
        addRoute("Ungka",      "Ungka Terminal",      "Ungka Terminal", "Pavia Junction", "Jaro Plaza", "City Proper");
        addRoute("Jaro",       "Jaro Plaza Terminal", "Jaro Plaza", "Jaro Cathedral", "Lopez Jaena St.", "City Proper");
        addRoute("Mandurriao", "Mandurriao Terminal", "Mandurriao Terminal", "Iloilo Airport Road", "Diversion Road", "City Proper");
        addRoute("La Paz",     "La Paz Terminal",     "La Paz Public Market", "Jaro Plaza", "Lopez Jaena St.", "City Proper");
    }

    private JeepneyRouteGuide() { }

    private static String key(String s) {
        return s.trim().toLowerCase(Locale.ROOT);
    }

    private static void addRoute(String name, String terminal, String... stops) {
        RouteInfo info = new RouteInfo(name, terminal, java.util.Arrays.asList(stops));
        ROUTES.put(key(name), info);
        for (String stop : stops) {
            STOP_INDEX.computeIfAbsent(key(stop), k -> new ArrayList<>()).add(info);
        }
    }

    // ---------- lookups ----------

    /** All route names, in the order they were added. */
    public static List<String> getRouteNames() {
        List<String> names = new ArrayList<>();
        for (RouteInfo r : ROUTES.values()) names.add(r.getName());
        return Collections.unmodifiableList(names);
    }

    /** Route details, or null if the route is not in the guide. Case-insensitive. */
    public static RouteInfo getRoute(String route) {
        return (route == null || route.trim().isEmpty()) ? null : ROUTES.get(key(route));
    }

    public static boolean isValidRoute(String route) {
        return getRoute(route) != null;
    }

    /** Returns the properly-cased route name ("la paz" -> "La Paz"), or null if invalid. */
    public static String normalizeRoute(String route) {
        RouteInfo r = getRoute(route);
        return r == null ? null : r.getName();
    }

    /** Which routes pass through a stop? Exact match first, then partial match. */
    public static List<RouteInfo> findRoutesByStop(String stop) {
        List<RouteInfo> result = new ArrayList<>();
        if (stop == null || stop.trim().isEmpty()) return result;
        String k = key(stop);
        List<RouteInfo> exact = STOP_INDEX.get(k);
        if (exact != null) return new ArrayList<>(exact);
        for (Map.Entry<String, List<RouteInfo>> e : STOP_INDEX.entrySet()) {
            if (e.getKey().contains(k)) {
                for (RouteInfo r : e.getValue()) {
                    if (!result.contains(r)) result.add(r);
                }
            }
        }
        return result;
    }

    // ---------- display text (for GUI dialogs or console) ----------

    public static String describe(String route) {
        RouteInfo r = getRoute(route);
        if (r == null) {
            return "Route not found: " + route + ". Available routes: " + getRouteNames();
        }
        return r.toString();
    }

    public static String fullGuide() {
        StringBuilder sb = new StringBuilder("JEEPNEY ROUTE GUIDE\n");
        for (RouteInfo r : ROUTES.values()) {
            sb.append("\n").append(r.getName()).append("\n")
              .append("  Terminal: ").append(r.getTerminal()).append("\n")
              .append("  Stops:    ").append(String.join(" -> ", r.getStops())).append("\n");
        }
        return sb.toString();
    }

    // quick demo: remove when the GUI is wired up
    public static void main(String[] args) {
        System.out.println(fullGuide());
        System.out.println("Routes via Jaro Plaza:");
        for (RouteInfo r : findRoutesByStop("jaro plaza")) System.out.println("  " + r.getName());
        System.out.println(describe("la paz"));
        System.out.println(describe("Molo"));
    }
}
