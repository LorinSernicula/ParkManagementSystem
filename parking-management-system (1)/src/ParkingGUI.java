import java.awt.*;
import javax.swing.*;

public class ParkingGUI extends JFrame {

    private final ParkingLot lot;

    private final JComboBox<Level> levelBox = new JComboBox<>();

    private final JComboBox<String> typeBox =
        new JComboBox<>(
            VehicleFactory.getSupportedTypes().toArray(new String[0])
        );

    // Allows users to select a Jeepney route.
    private final JComboBox<String> routeBox =
        new JComboBox<>(
            Jeepney.ALLOWED_ROUTES.toArray(new String[0])
        );

    private final JTextField plateField = new JTextField(10);

    private final JPanel grid =
        new JPanel(new GridLayout(0, 5, 8, 8));

    private final JLabel summary = new JLabel();

    private ParkingSpot selected;

    public ParkingGUI(ParkingLot lot) {

        super(lot.getParkingLotName());

        this.lot = lot;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // Displays the level number and label in the dropdown.
        levelBox.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean focus) {

                super.getListCellRendererComponent(
                    list, value, index, isSelected, focus
                );

                if (value instanceof Level) {
                    Level l = (Level) value;

                    setText(
                        "Level " + l.getLevelNumber()
                        + " (" + l.getLevelLabel() + ")"
                    );
                }

                return this;
            }
        });

        for (Level level : lot.getLevels()) {
            levelBox.addItem(level);
        }

        levelBox.addActionListener(e -> refresh());

        JButton parkBtn = new JButton("Park");
        JButton registerBtn = new JButton("Register PUV");
        JButton removeBtn = new JButton("Remove vehicle");

        parkBtn.addActionListener(e -> park());
        registerBtn.addActionListener(e -> register());
        removeBtn.addActionListener(e -> removeSelected());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));

        top.add(new JLabel("Level:"));
        top.add(levelBox);

        top.add(new JLabel("Type:"));
        top.add(typeBox);

        top.add(new JLabel("Plate:"));
        top.add(plateField);

        top.add(new JLabel("Route:"));
        top.add(routeBox);

        top.add(parkBtn);
        top.add(registerBtn);
        top.add(removeBtn);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(grid), BorderLayout.CENTER);
        add(summary, BorderLayout.SOUTH);

        setSize(1000, 520);
        setLocationRelativeTo(null);

        refresh();
    }

    private Level currentLevel() {
        return (Level) levelBox.getSelectedItem();
    }

    // Passes the selected route to the VehicleFactory.
    private Vehicle buildVehicle() {

        String type = (String) typeBox.getSelectedItem();
        String plate = plateField.getText();
        String route = (String) routeBox.getSelectedItem();

        return VehicleFactory.createVehicle(type, plate, route);
    }

    private ParkingSpot selectedSpot() {

        if (selected == null) {
            throw new IllegalStateException(
                "Click a spot first."
            );
        }

        return selected;
    }

    private ParkingSpot parkVehicle(Level level, Vehicle vehicle) {
        try {
            return (ParkingSpot) Level.class
                .getMethod("parkVehicle", Vehicle.class)
                .invoke(level, vehicle);
        } catch (java.lang.reflect.InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            throw new IllegalStateException(cause);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private void park() {

        try {
            if (currentLevel() == null) {
                throw new IllegalStateException(
                    "Please select a parking level."
                );
            }

            ParkingSpot spot =
                parkVehicle(currentLevel(), buildVehicle());

            plateField.setText("");

            JOptionPane.showMessageDialog(
                this, "Parked at " + spot.getSpotNumber()
            );

        } catch (RuntimeException e) {
            showError(e);
        }

        refresh();
    }

    // PUVs must be registered before they can park.
    private void register() {

        try {

            if (!(currentLevel() instanceof PUVLevel)) {
                throw new IllegalStateException(
                    "Registration only applies to the PUV level."
                );
            }

            ((PUVLevel) currentLevel()).registerVehicle(
                buildVehicle(), selectedSpot()
            );

            plateField.setText("");

            JOptionPane.showMessageDialog(
                this, "Vehicle registered."
            );

        } catch (RuntimeException e) {
            showError(e);
        }

        refresh();
    }

    private void removeSelected() {

        try {

            Vehicle removed = selectedSpot().removeVehicle();

            JOptionPane.showMessageDialog(
                this, "Removed " + removed.getPlateNumber()
            );

        } catch (RuntimeException e) {
            showError(e);
        }

        refresh();
    }

    private void showError(RuntimeException e) {

        JOptionPane.showMessageDialog(
            this,
            e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    private void refresh() {

        grid.removeAll();
        selected = null;

        ButtonGroup group = new ButtonGroup();

        Level level = currentLevel();

        if (level != null) {

            for (ParkingSpot spot : level.getParkingSpots()) {

                Vehicle v = spot.getParkedVehicle();

                String text =
                    "<html><center>" + spot.getSpotNumber()
                    + "<br>"
                    + (v == null ? "Free" : v.getPlateNumber())
                    + "</center></html>";

                JToggleButton b = new JToggleButton(text);

                b.setOpaque(true);

                b.setBackground(
                    spot.isAvailable()
                    ? new Color(198, 239, 206)
                    : new Color(255, 199, 206)
                );

                b.addActionListener(e -> selected = spot);

                group.add(b);
                grid.add(b);
            }
        }

        grid.revalidate();
        grid.repaint();

        summary.setText(
            "  " + lot.getAvailableParkingSpots()
            + " of " + lot.getTotalParkingSpots()
            + " spots available"
        );
    }
}

