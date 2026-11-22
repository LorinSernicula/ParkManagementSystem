public class Bus extends Vehicle {
public Bus(String plateNumber) {
    super(plateNumber);
}

@Override public VehicleSize getSize() {
    return VehicleSize.BUS;
}

@Override public boolean isPublicUtility() {
    return true;
}

@Override public String toString() {
    return "Bus [Plate number" + getPlateNumber() + ", size: " + getSize() + ", Type: Private Utility Vehicle]"; 
}
}