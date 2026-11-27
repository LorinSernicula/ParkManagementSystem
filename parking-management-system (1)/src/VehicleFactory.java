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
    private VehicleFactory() {
    }
    // creates a vehicle using a String input
    public static Vehicle createVehicle(String type, String plateNumber) {
        return createVehicle(type, plateNumber, null);
    }

    public static Vehicle createVehicle(String type, String plateNumber, String route) {
        if (type == null) {
            throw new IllegalArgumentException("Vehicle type is required.");
        }
        if (plateNumber == null || plateNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Plate number is required.");
        }
        VehicleType vehicleType;
        try {
            vehicleType = VehicleType.valueOf(type.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unsupported vehicle type: " + type);
        }
        return createVehicle(vehicleType, plateNumber, route);
    }
    
    public static Vehicle createVehicle(VehicleType type, String plateNumber, String route) {
        if (type == null) {
            throw new IllegalArgumentException("Vehicle type cannot be null.");
        }
        if (plateNumber == null || plateNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Plate nunber is required.");
        }
        switch (type) {
            case MOTORCYCLE:
                return new 
            Motorcycle(plateNumber);
                case CAR: 
                    return new Car(plateNumber);
                case JEEPNEY:
                    return new Jeepney(plateNumber);
                case BUS:
                    return new Bus(plateNumber);
                default:
                    throw new IllegalArgumentException("Unable to create vehicle.");
        }
    }

    public static List<String> getSupportedTypes() {
        List<String> types = new ArrayList<>();
        for (VehicleType type : VehicleType.values()) {
            types.add(type.name());
        }
        return
        Collections.unmodifiableList(types);
    }

    public static boolean isSupportedType(String type) {
        if(type == null || type.trim().isEmpty())
        {
            return false;
        }
        try {
            VehicleType.valueOf(type.trim().toUpperCase(Locale.ROOT));
                return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}