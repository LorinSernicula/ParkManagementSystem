public class Car extends Vehicle {

    public Car(String plateNumber) {
        super(plateNumber);
    }

    @Override public VehicleSize getSize() {
        return VehicleSize.CAR;
    }

    @Override public String toString() {
        return "Car [Plate Number " + getPlateNumber() + ", Size: " + getSize() + ", Type: Private Vehicle]";
    }
}