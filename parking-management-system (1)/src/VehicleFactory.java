import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class VehicleFactory {

    public enum VehicleType {
        MOTORCYCLE,
        CAR,
        JEEPNEY,
        BUS
    }

    // Prevents other classes from creating unnecessary factory objects.
    private VehicleFactory() {
    }

    // Creates a vehicle using a String vehicle type.
    public static Vehicle createVehicle(String type, String plateNumber) {
        return createVehicle(type, plateNumber, null);
    }

    // Creates a vehicle using a String type and optional route.
    public static Vehicle createVehicle(
            String type, String plateNumber, String route) {

        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Vehicle type is required."
            );
        }

        if (plateNumber == null || plateNumber.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Plate number is required."
            );
        }

        VehicleType vehicleType;

        try {
            vehicleType = VehicleType.valueOf(
                type.trim().toUpperCase(Locale.ROOT)
            );
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Unsupported vehicle type: " + type
            );
        }

        return createVehicle(vehicleType, plateNumber, route);
    }

    // Creates a vehicle using the VehicleType enum.
    public static Vehicle createVehicle(
            VehicleType type, String plateNumber, String route) {

        if (type == null) {
            throw new IllegalArgumentException(
                "Vehicle type cannot be null."
            );
        }

        if (plateNumber == null || plateNumber.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Plate number is required."
            );
        }

        switch (type) {

            case MOTORCYCLE:
                return new Motorcycle(plateNumber);

            case CAR:
                return new Car(plateNumber);

            case JEEPNEY:
                // Jeepneys require an additional route parameter.
                return new Jeepney(plateNumber, route);

            case BUS:
                return new Bus(plateNumber);

            default:
                throw new IllegalArgumentException(
                    "Unable to create vehicle."
                );
        }
    }

    // Returns all supported vehicle types as an unmodifiable list.
    public static List<String> getSupportedTypes() {

        List<String> types = new ArrayList<>();

        for (VehicleType type : VehicleType.values()) {
            types.add(type.name());
        }

        return Collections.unmodifiableList(types);
    }

    // Checks whether a given String matches a supported vehicle type.
    public static boolean isSupportedType(String type) {

        if (type == null || type.trim().isEmpty()) {
            return false;
        }

        try {
            VehicleType.valueOf(
                type.trim().toUpperCase(Locale.ROOT)
            );
            return true;

        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
