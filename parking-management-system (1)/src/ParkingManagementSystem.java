public class ParkingManagementSystem {

    public static void main(String[] args) {
        ParkingLot lot = new ParkingLot("Demo Parking");

        POVLevel pov = new POVLevel(2);
        for (int i = 0; i < 10; i++) pov.addParkingSpot(VehicleSize.CAR);
        for (int i = 0; i < 5; i++)  pov.addParkingSpot(VehicleSize.MOTORCYCLE);
        lot.addLevel(pov);

        PUVLevel puv = new PUVLevel(1);
        for (int i = 0; i < 5; i++) puv.addParkingSpot(VehicleSize.JEEPNEY);
        for (int i = 0; i < 3; i++) puv.addParkingSpot(VehicleSize.BUS);
        lot.addLevel(puv);

        javax.swing.SwingUtilities.invokeLater(() -> new ParkingGUI(lot).setVisible(true));
    }
}