import java.awt.*;
import javax.swing.*;

public class ParkingGUI extends JFrame {

    private final ParkingLot lot;

    private final JComboBox<Level> levelBox = new JComboBox<>();
    private final JComboBox<String> typeBox =
            new JComboBox<>(VehicleFactory.getSupportedTypes().toArray(new String[0]));
    private final JTextField plateField = new JTextField(10);
    private final JComboBox<String> routeBox =
            new JComboBox<>(JeepneyRouteGuide.getRouteNames().toArray(new String[0]));

    private final JPanel grid = new JPanel(new GridLayout(0, 5, 8, 8));  // 5 columns
    private final JLabel summary = new JLabel();
    private ParkingSpot selected;

    public ParkingGUI(ParkingLot lot) {
        super(lot.getParkingLotName());
        this.lot = lot;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // show "Level 1 (POV)" instead of the object's default text
        levelBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, isSelected, focus);
                if (value instanceof Level) {
                    Level l = (Level) value;
                    setText("Level " + l.getLevelNumber() + " (" + l.getLevelLabel() + ")");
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
        JButton guideBtn = new JButton("Route guide");
        parkBtn.addActionListener(e -> park());
        registerBtn.addActionListener(e -> register());
        removeBtn.addActionListener(e -> removeSelected());
        guideBtn.addActionListener(e -> showRouteGuide());

        // route only matters for jeepneys
        typeBox.addActionListener(e -> routeBox.setEnabled("JEEPNEY".equals(typeBox.getSelectedItem())));
        routeBox.setEnabled("JEEPNEY".equals(typeBox.getSelectedItem()));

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
        top.add(guideBtn);

        
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(grid), BorderLayout.CENTER);
        add(summary, BorderLayout.SOUTH);

        setSize(820, 520);
        setLocationRelativeTo(null);
        refresh();
    }

    private Level currentLevel() {
        return (Level) levelBox.getSelectedItem();
    }

    private Vehicle buildVehicle() {
        return VehicleFactory.createVehicle((String) typeBox.getSelectedItem(),
                plateField.getText(), (String) routeBox.getSelectedItem());
    }

    // shows every route with its terminal and stops
    private void showRouteGuide() {
        JTextArea text = new JTextArea(JeepneyRouteGuide.fullGuide(), 14, 40);
        text.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(text), "Jeepney Route Guide",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private ParkingSpot selectedSpot() {
        if (selected == null) {
            throw new IllegalStateException("Click a spot first.");
        }
        return selected;
    }

    private void park() {
        try {
            ParkingSpot spot = currentLevel().parkVehicle(buildVehicle());
            plateField.setText("");
            JOptionPane.showMessageDialog(this, "Parked at " + spot.getSpotNumber());
        } catch (RuntimeException e) {
            showError(e);
        }
        refresh();
    }

    // PUVs must be registered to a spot before they can park
    private void register() {
        try {
            if (!(currentLevel() instanceof PUVLevel)) {
                throw new IllegalStateException("Registration only applies to the PUV level.");
            }
            ((PUVLevel) currentLevel()).registerVehicle(buildVehicle(), selectedSpot());
            plateField.setText("");
            JOptionPane.showMessageDialog(this, "Vehicle registered.");
        } catch (RuntimeException e) {
            showError(e);
        }
        refresh();
    }

    private void removeSelected() {
        try {
            Vehicle removed = selectedSpot().removeVehicle();
            JOptionPane.showMessageDialog(this, "Removed " + removed.getPlateNumber());
        } catch (RuntimeException e) {
            showError(e);
        }
        refresh();
    }

    private void showError(RuntimeException e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void refresh() {
        grid.removeAll();
        selected = null;
        ButtonGroup group = new ButtonGroup();
        Level level = currentLevel();
        if (level != null) {
            for (ParkingSpot spot : level.getParkingSpots()) {
                Vehicle v = spot.getParkedVehicle();
                String text = "<html><center>" + spot.getSpotNumber() + "<br>"
                        + (v == null ? "Free" : v.getPlateNumber()) + "</center></html>";
                JToggleButton b = new JToggleButton(text);
                b.setOpaque(true);
                b.setBackground(spot.isAvailable() ? new Color(198, 239, 206)
                                                   : new Color(255, 199, 206));
                b.addActionListener(e -> selected = spot);
                group.add(b);
                grid.add(b);
            }
        }
        grid.revalidate();
        grid.repaint();
        summary.setText("  " + lot.getAvailableParkingSpots() + " of "
                + lot.getTotalParkingSpots() + " spots available");
    }
}