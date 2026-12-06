import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class ParkingGUI extends JFrame {

    private final ParkingLot lot;

    private final JComboBox<Level> levelBox = new JComboBox<>();
    private final JComboBox<String> typeBox =
            new JComboBox<>(VehicleFactory.getSupportedTypes().toArray(new String[0]));
    // routes come straight from JeepneyRouteGuide
    private final JComboBox<String> routeBox =
            new JComboBox<>(JeepneyRouteGuide.getRouteNames().toArray(new String[0]));
    private final JLabel routeLabel = new JLabel("Route:");
    private final JTextField plateField = new JTextField(10);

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

        // route is only used when the vehicle type is JEEPNEY
        routeBox.setPrototypeDisplayValue("Route 00: Mandurriao - Iloilo City Proper");
        typeBox.addActionListener(e -> updateTypeFields());
        updateTypeFields();

        JButton parkBtn = new JButton("Park");
        JButton registerBtn = new JButton("Register PUV");
        JButton removeBtn = new JButton("Remove vehicle");
        JButton guideBtn = new JButton("Route guide");
        parkBtn.addActionListener(e -> park());
        registerBtn.addActionListener(e -> register());
        removeBtn.addActionListener(e -> removeSelected());
        guideBtn.addActionListener(e -> showRouteGuide());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Level:"));
        top.add(levelBox);
        top.add(new JLabel("Type:"));
        top.add(typeBox);
        top.add(routeLabel);
        top.add(routeBox);
        top.add(new JLabel("Plate:"));
        top.add(plateField);
        top.add(parkBtn);
        top.add(registerBtn);
        top.add(removeBtn);
        top.add(guideBtn);

        // page 1: the parking lot
        JPanel parkingPage = new JPanel(new BorderLayout(8, 8));
        parkingPage.add(top, BorderLayout.NORTH);
        parkingPage.add(new JScrollPane(grid), BorderLayout.CENTER);
        parkingPage.add(summary, BorderLayout.SOUTH);

        // page 2: the jeepney routes
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Parking", parkingPage);
        tabs.addTab("Jeepney Routes", buildRoutesPage());
        add(tabs, BorderLayout.CENTER);

        setSize(1100, 520);
        setLocationRelativeTo(null);
        refresh();
    }

    // the "Jeepney Routes" page: a table of every route with a live search box
    private JPanel buildRoutesPage() {
        DefaultTableModel routeModel =
                new DefaultTableModel(new String[]{"No.", "Route", "Terminal", "Stops"}, 0) {
                    @Override public boolean isCellEditable(int row, int col) { return false; }
                };
        JTable routeTable = new JTable(routeModel);
        routeTable.setRowHeight(26);
        routeTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        routeTable.getColumnModel().getColumn(1).setPreferredWidth(380);
        routeTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        routeTable.getColumnModel().getColumn(3).setPreferredWidth(420);

        JTextField search = new JTextField(22);
        Runnable fill = () -> {
            routeModel.setRowCount(0);
            String q = search.getText().trim().toLowerCase();
            for (int number : JeepneyRouteGuide.getRouteNumbers()) {
                JeepneyRouteGuide.RouteInfo r = JeepneyRouteGuide.getRouteByNumber(number);
                String stops = String.join(" -> ", r.getStops());
                boolean match = q.isEmpty()
                        || r.getName().toLowerCase().contains(q)
                        || stops.toLowerCase().contains(q);
                if (match) {
                    routeModel.addRow(new Object[]{r.getNumber(), r.getName(), r.getTerminal(), stops});
                }
            }
        };
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { fill.run(); }
            @Override public void removeUpdate(DocumentEvent e)  { fill.run(); }
            @Override public void changedUpdate(DocumentEvent e) { fill.run(); }
        });
        fill.run();

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.add(new JLabel("Search route or stop:"));
        searchBar.add(search);

        JPanel page = new JPanel(new BorderLayout(8, 8));
        page.add(searchBar, BorderLayout.NORTH);
        page.add(new JScrollPane(routeTable), BorderLayout.CENTER);
        return page;
    }

    private Level currentLevel() {
        return (Level) levelBox.getSelectedItem();
    }

    // jeepneys use a route and no plate; every other type uses a plate and no route
    private void updateTypeFields() {
        boolean jeepney = "JEEPNEY".equals(typeBox.getSelectedItem());
        // only jeepneys have a route: hide the label and drop-down for every other type
        routeLabel.setVisible(jeepney);
        routeBox.setVisible(jeepney);
        plateField.setEnabled(!jeepney);
        if (jeepney) {
            plateField.setText("");
        }
        if (routeBox.getParent() != null) {          // re-flow the toolbar
            routeBox.getParent().revalidate();
            routeBox.getParent().repaint();
        }
    }

    private Vehicle buildVehicle() {
        return VehicleFactory.createVehicle(
                (String) typeBox.getSelectedItem(),
                plateField.getText(),
                (String) routeBox.getSelectedItem());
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

    // search routes by stop, or show the whole guide when the box is left blank
    private void showRouteGuide() {
        String stop = JOptionPane.showInputDialog(this,
                "Enter a stop to find routes (leave blank to see every route):",
                "Route guide", JOptionPane.QUESTION_MESSAGE);
        if (stop == null) {
            return;                                   // cancelled
        }
        String text;
        if (stop.trim().isEmpty()) {
            text = JeepneyRouteGuide.fullGuide();
        } else {
            List<JeepneyRouteGuide.RouteInfo> found = JeepneyRouteGuide.findRoutesByStop(stop);
            if (found.isEmpty()) {
                text = "No routes pass through \"" + stop.trim() + "\".";
            } else {
                StringBuilder sb = new StringBuilder("Routes through \"" + stop.trim() + "\":\n\n");
                for (JeepneyRouteGuide.RouteInfo r : found) {
                    sb.append(r.getName()).append("\n  ")
                      .append(String.join(" -> ", r.getStops())).append("\n\n");
                }
                text = sb.toString();
            }
        }
        JTextArea area = new JTextArea(text, 16, 55);
        area.setEditable(false);
        area.setCaretPosition(0);
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Jeepney route guide", JOptionPane.INFORMATION_MESSAGE);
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