import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Jeepney route guide / index.
 *
 * Three indexes:
 *   ROUTES     : route name (lowercase)  -> RouteInfo
 *   BY_NUMBER  : route number            -> RouteInfo   (sorted, for the route index)
 *   STOP_INDEX : stop name  (lowercase)  -> routes that pass through that stop
 *
 * Stops are listed in the order the route title mentions them (origin, "via" points,
 * destination). Add the exact stops later if you have the full route maps.
 */
public final class JeepneyRouteGuide {

    // ---------- one route entry ----------
    public static final class RouteInfo {
        private final int number;
        private final String name;
        private final String terminal;
        private final List<String> stops;

        private RouteInfo(int number, String name, String terminal, List<String> stops) {
            this.number = number;
            this.name = name;
            this.terminal = terminal;
            this.stops = Collections.unmodifiableList(new ArrayList<>(stops));
        }

        public int getNumber()           { return number; }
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
    // TreeMap keeps route numbers sorted: 4, 5, 12, 14, 20, 21, 24
    private static final Map<Integer, RouteInfo> BY_NUMBER = new TreeMap<>();
    private static final Map<String, List<RouteInfo>> STOP_INDEX = new HashMap<>();

    static {
        addRoute(4,  "Ungka - Iloilo City Proper via Diversion / Festive Walk Transport Hub Loop",
                 "Ungka",
                 "Ungka", "Diversion", "Festive Walk Transport Hub", "Iloilo City Proper");

        addRoute(5,  "Festive Walk Transport Hub - Iloilo City Proper via B. Aquino Ave. and SM City",
                 "Festive Walk Transport Hub",
                 "Festive Walk Transport Hub", "B. Aquino Ave.", "SM City", "Iloilo City Proper");

        addRoute(12, "Mandurriao - Iloilo City Proper via Festive Walk / B. Aquino Ave.",
                 "Mandurriao",
                 "Mandurriao", "Festive Walk", "B. Aquino Ave.", "Iloilo City Proper");

        addRoute(14, "Hibao-an - Jaro via B. Aquino Ave. / Festive Walk Loop",
                 "Hibao-an",
                 "Hibao-an", "B. Aquino Ave.", "Festive Walk", "Jaro");

        addRoute(20, "Mohon / Villa - Jaro via So-oc / Festive Walk / ISATU",
                 "Mohon / Villa",
                 "Mohon / Villa", "So-oc", "Festive Walk", "ISATU", "Jaro");

        addRoute(21, "Tagbak / Buntatala - Festive Walk via SM City / Atria",
                 "Tagbak / Buntatala",
                 "Tagbak / Buntatala", "SM City", "Atria", "Festive Walk");

        addRoute(24, "La Paz - Festive Walk via Nabitasan Loop",
                 "La Paz",
                 "La Paz", "Nabitasan", "Festive Walk");
    }

    private JeepneyRouteGuide() { }

    private static String key(String s) {
        return s.trim().toLowerCase(Locale.ROOT);
    }

    private static void addRoute(int number, String title, String terminal, String... stops) {
        String name = "Route " + number + ": " + title;
        RouteInfo info = new RouteInfo(number, name, terminal, Arrays.asList(stops));
        if (BY_NUMBER.containsKey(number)) {
            throw new IllegalStateException("Duplicate route number: " + number);
        }
        ROUTES.put(key(name), info);
        BY_NUMBER.put(number, info);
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

    /** All route numbers, sorted. */
    public static List<Integer> getRouteNumbers() {
        return Collections.unmodifiableList(new ArrayList<>(BY_NUMBER.keySet()));
    }

    /** Route by number (e.g. 12), or null if there is no such route. */
    public static RouteInfo getRouteByNumber(int number) {
        return BY_NUMBER.get(number);
    }

    /**
     * Route details, or null if the route is not in the guide. Case-insensitive.
     * Accepts the full name, "Route 12", or just "12".
     */
    public static RouteInfo getRoute(String route) {
        if (route == null || route.trim().isEmpty()) {
            return null;
        }
        String k = key(route);
        RouteInfo exact = ROUTES.get(k);
        if (exact != null) {
            return exact;
        }
        String digits = k.startsWith("route") ? k.substring(5).trim() : k;
        try {
            return BY_NUMBER.get(Integer.parseInt(digits));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static boolean isValidRoute(String route) {
        return getRoute(route) != null;
    }

    /** Returns the full route name ("route 12" -> "Route 12: Mandurriao - ..."), or null if invalid. */
    public static String normalizeRoute(String route) {
        RouteInfo r = getRoute(route);
        return r == null ? null : r.getName();
    }

    /**
     * Which routes pass through a stop? Matches any stop whose name contains the text
     * (so "festive walk" also finds "Festive Walk Transport Hub"), sorted by route number.
     */
    public static List<RouteInfo> findRoutesByStop(String stop) {
        List<RouteInfo> result = new ArrayList<>();
        if (stop == null || stop.trim().isEmpty()) return result;
        String k = key(stop);
        for (Map.Entry<String, List<RouteInfo>> e : STOP_INDEX.entrySet()) {
            if (e.getKey().contains(k)) {
                for (RouteInfo r : e.getValue()) {
                    if (!result.contains(r)) result.add(r);
                }
            }
        }
        result.sort(Comparator.comparingInt(RouteInfo::getNumber));
        return result;
    }

    // ---------- display text (for GUI dialogs or console) ----------

    public static String describe(String route) {
        RouteInfo r = getRoute(route);
        if (r == null) {
            return "Route not found: " + route + ". Available routes: " + getRouteNumbers();
        }
        return r.toString();
    }

    /** Short index: one line per route, sorted by route number. */
    public static String routeIndex() {
        StringBuilder sb = new StringBuilder("JEEPNEY ROUTE INDEX\n");
        for (RouteInfo r : BY_NUMBER.values()) {
            sb.append("  ").append(r.getName()).append("\n");
        }
        return sb.toString();
    }

    public static String fullGuide() {
        StringBuilder sb = new StringBuilder("JEEPNEY ROUTE GUIDE\n");
        for (RouteInfo r : BY_NUMBER.values()) {
            sb.append("\n").append(r.getName()).append("\n")
              .append("  Terminal: ").append(r.getTerminal()).append("\n")
              .append("  Stops:    ").append(String.join(" -> ", r.getStops())).append("\n");
        }
        return sb.toString();
    }

    // quick demo: remove when the GUI is wired up
    public static void main(String[] args) {
        System.out.println(routeIndex());
        System.out.println(fullGuide());
        System.out.println("Routes via Festive Walk:");
        for (RouteInfo r : findRoutesByStop("festive walk")) System.out.println("  " + r.getName());
        System.out.println(describe("route 12"));
        System.out.println(describe("24"));
        System.out.println(describe("99"));
    }
}