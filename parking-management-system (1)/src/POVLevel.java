// It accepts a vehicle by checking: is the level full? is there a free spot that fits?
public class POVLevel extends Level {

    public POVLevel(int levelNumber) {
        super(levelNumber, "POV");
    }

    // POV level only has motorcycle and car spots
    @Override
    public ParkingSpot addParkingSpot(VehicleSize size) {
        if (size != VehicleSize.MOTORCYCLE && size != VehicleSize.CAR) {
            throw new IllegalArgumentException(getLevelLabel()
                    + " level only accepts MOTORCYCLE or CAR spots.");
        }
        return super.addParkingSpot(size);
    }

    // returns a free spot that fits, or null (level full / nothing fits)
    @Override
    public ParkingSpot findAvailableSpotFor(Vehicle vehicle) {
        if (isFull()) {
            return null;
        }
        for (ParkingSpot spot : getAvailableSpots()) {
            if (spot.canFitVehicle(vehicle)) {
                return spot;
            }
        }
        return null;
    }
}