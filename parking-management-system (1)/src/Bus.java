public class Bus extends Vehicle {

    // calls parent Vehicle to initialize plate number
    public Bus(String plateNumber) {
        super(plateNumber);
    }

    // identifies required parking space size
    @Override public VehicleSize getSize() {
        return VehicleSize.BUS;
    }

    // buses = public utility vehicles
    @Override public boolean isPublicUtility() {
        return true;
    }

    // provides desc. when Bus is printed, displays details (plate #, size, type)
    @Override public String toString() {
        return "Bus [Plate Number " + getPlateNumber() + ", Size: " + getSize() + ", Type: Public Utility Vehicle]";
    }
}
