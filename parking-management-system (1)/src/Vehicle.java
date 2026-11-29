public abstract class Vehicle {

    private final String plateNumber;

    protected Vehicle(String plateNumber) {
        if (plateNumber == null || plateNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Plate number is required.");
        }
        this.plateNumber = plateNumber.trim();
    }

<<<<<<< HEAD
    public String getPlateNumber() { return plateNumber;}
=======
    public String getPlateNumber() {
        return plateNumber;
    }
>>>>>>> b861593738c10059013f4f4b5360868fa4570b78

    public abstract VehicleSize getSize();
    
    public boolean isPublicUtility() {
    return false;
    }

<<<<<<< HEAD
=======
    public String getVehicleType() {
        return getClass().getSimpleName();
}
>>>>>>> b861593738c10059013f4f4b5360868fa4570b78
    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" + plateNumber + ")";
     
    }
}
