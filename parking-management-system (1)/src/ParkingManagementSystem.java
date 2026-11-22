import java.util.Scanner;

public class ParkingManagementSystem {

    public static void main(String[] args) {
        Scanner Lindsay = new Scanner(System.in);
        ParkingLot lot = new ParkingLot("Demo Parking");

        POVLevel pov = new POVLevel(1);
        pov.addParkingSpot(VehicleSize.CAR);
        pov.addParkingSpot(VehicleSize.MOTORCYCLE);
        lot.addLevel(pov);

        System.out.println("Supported types: " + VehicleFactory.getSupportedTypes());
        System.out.print("Vehicle type: ");
        String type = Lindsay.nextLine();
        System.out.print("Plate number: ");
        String plate = Lindsay.nextLine();

        try {
            Vehicle v = VehicleFactory.createVehicle(type, plate);
            ParkingSpot spot = pov.parkVehicle(v);
            System.out.println(v + " parked at " + spot.getSpotNumber());
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }

        Lindsay.close();
    }
}