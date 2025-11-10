import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * TrainDelayViewer.java
 * Single-file Swing application modeled like PlatformDisplay.
 * Data persisted to: {user.home}/train_records.txt
 */
public class TrainDelayViewer extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JTable table;
    private DefaultTableModel model;
    private javax.swing.Timer simulationTimer;
    private javax.swing.Timer clockTimer;
    private JLabel clockLabel;

    private java.util.List<String[]> trainData;
    private File dataFile;

    public TrainDelayViewer() {
        setTitle("Train Delay Information Viewer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // clock
        clockLabel = new JLabel();
        clockLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        clockLabel.setFont(new Font("Consolas", Font.BOLD, 18));
        clockLabel.setForeground(new Color(180, 30, 30));
        clockLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        startClock();

        // data file
        dataFile = new File(System.getProperty("user.home"), "train_records.txt");

        // load initial data
        trainData = new ArrayList<>();
        loadData();

        // card layout
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createLoginPage(), "Login");
        mainPanel.add(createDashboardPage(), "Dashboard");
        mainPanel.add(createSearchPage(), "Search");
        mainPanel.add(createFilterPage(), "Filter");
        mainPanel.add(createSimulationPage(), "Simulation");

        add(clockLabel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);

        showPage("Login");
    }

    private void startClock() {
        clockTimer = new javax.swing.Timer(1000, e -> {
            String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
            String date = new SimpleDateFormat("EEE, dd MMM yyyy").format(new Date());
            clockLabel.setText("Time: " + time + "    Date: " + date);
        });
        clockTimer.start();
    }

    // LOGIN PAGE
    private JPanel createLoginPage() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(40, 90, 180));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Railway Station Login");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        gbc.gridy = 0; panel.add(title, gbc);

        JTextField userField = new JTextField(15);
        JPasswordField passField = new JPasswordField(15);
        JButton loginBtn = new JButton("Login");

        gbc.gridy = 1; panel.add(userField, gbc);
        gbc.gridy = 2; panel.add(passField, gbc);
        gbc.gridy = 3; panel.add(loginBtn, gbc);

        loginBtn.addActionListener(e -> showPage("Dashboard"));
        return panel;
    }

    // DASHBOARD
    private JPanel createDashboardPage() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 20, 20));
        panel.setBackground(new Color(210, 240, 255));

        JLabel title = new JLabel("Train Delay Dashboard", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        panel.add(title);

        JButton searchBtn = new JButton("Search Trains");
        JButton filterBtn = new JButton("Filter by Status");
        JButton simBtn = new JButton("Simulation");

        styleButton(searchBtn);
        styleButton(filterBtn);
        styleButton(simBtn);

        searchBtn.addActionListener(e -> showPage("Search"));
        filterBtn.addActionListener(e -> showPage("Filter"));
        simBtn.addActionListener(e -> showPage("Simulation"));

        panel.add(searchBtn);
        panel.add(filterBtn);
        panel.add(simBtn);

        return panel;
    }

    // SEARCH PAGE
    private JPanel createSearchPage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JTextField searchField = new JTextField(20);
        JButton searchBtn = new JButton("Search");
        JButton backBtn = new JButton("Back");
        JButton addBtn = new JButton("Add Train");

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Search Train:"));
        topPanel.add(searchField);
        topPanel.add(searchBtn);
        topPanel.add(addBtn);
        topPanel.add(backBtn);

        String[] cols = {"Train No", "Train Name", "Time", "Status"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        refreshTable(trainData);

        JScrollPane scroll = new JScrollPane(table);
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        searchBtn.addActionListener(e -> {
            String text = searchField.getText().trim().toLowerCase();
            java.util.List<String[]> filtered = new ArrayList<>();
            for (String[] row : trainData) {
                if (row[0].toLowerCase().contains(text) || row[1].toLowerCase().contains(text))
                    filtered.add(row);
            }
            refreshTable(filtered);
        });

        addBtn.addActionListener(e -> showAddTrainDialog());
        backBtn.addActionListener(e -> showPage("Dashboard"));
        return panel;
    }

    // FILTER PAGE
    private JPanel createFilterPage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JComboBox<String> statusBox = new JComboBox<>(new String[]{"All", "On Time", "Delayed", "Arrival", "Departure"});
        JButton applyBtn = new JButton("Apply Filter");
        JButton backBtn = new JButton("Back");

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Filter by Status:"));
        topPanel.add(statusBox);
        topPanel.add(applyBtn);
        topPanel.add(backBtn);

        String[] cols = {"Train No", "Train Name", "Time", "Status"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        refreshTable(trainData);

        JScrollPane scroll = new JScrollPane(table);
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        applyBtn.addActionListener(e -> {
            String selected = statusBox.getSelectedItem().toString();
            java.util.List<String[]> filtered = new ArrayList<>();

            if (selected.equals("All")) {
                refreshTable(trainData);
            } else {
                for (String[] row : trainData) {
                    if (row[3].equalsIgnoreCase(selected))
                        filtered.add(row);
                }
                refreshTable(filtered);
            }
        });

        backBtn.addActionListener(e -> showPage("Dashboard"));
        return panel;
    }

    // SIMULATION PAGE
    private JPanel createSimulationPage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JButton startBtn = new JButton("Start Simulation");
        JButton stopBtn = new JButton("Stop Simulation");
        JButton backBtn = new JButton("Back");
        JButton saveBtn = new JButton("Save Now");

        styleButton(startBtn);
        styleButton(stopBtn);
        styleButton(backBtn);
        styleButton(saveBtn);

        JPanel topPanel = new JPanel();
        topPanel.add(startBtn);
        topPanel.add(stopBtn);
        topPanel.add(saveBtn);
        topPanel.add(backBtn);

        String[] cols = {"Train No", "Train Name", "Time", "Status"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        refreshTable(trainData);

        JScrollPane scroll = new JScrollPane(table);
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        startBtn.addActionListener(e -> startSimulation());
        stopBtn.addActionListener(e -> stopSimulation());
        saveBtn.addActionListener(e -> saveData());
        backBtn.addActionListener(e -> showPage("Dashboard"));

        return panel;
    }

    private void startSimulation() {
        if (simulationTimer != null && simulationTimer.isRunning()) return;

        simulationTimer = new javax.swing.Timer(1000, e -> {
            Random r = new Random();
            java.util.List<String> names = Arrays.asList(
                    "Chennai Express", "Coimbatore SF", "Bangalore Mail",
                    "Hyderabad Express", "Delhi Duronto", "Mumbai Rajdhani"
            );

            for (String[] t : trainData) {
                t[0] = String.valueOf(1000 + r.nextInt(900));
                t[1] = names.get(r.nextInt(names.size()));
                t[2] = String.format("%02d:%02d", r.nextInt(24), r.nextInt(60));
                int s = r.nextInt(4);
                switch (s) {
                    case 0: t[3] = "On Time"; break;
                    case 1: t[3] = "Delayed"; break;
                    case 2: t[3] = "Arrival"; break;
                    default: t[3] = "Departure"; break;
                }
            }
            refreshTable(trainData);
        });

        simulationTimer.start();
    }

    private void stopSimulation() {
        if (simulationTimer != null) simulationTimer.stop();
    }

    private void refreshTable(java.util.List<String[]> data) {
        if (model == null) return;
        model.setRowCount(0);
        for (String[] row : data)
            model.addRow(row);
    }

    private void showPage(String name) {
        cardLayout.show(mainPanel, name);
    }

    private void styleButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setBackground(new Color(60, 150, 250));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
    }

    private void showAddTrainDialog() {
        JTextField no = new JTextField(), name = new JTextField(), time = new JTextField(), status = new JTextField();
        Object[] fields = {"Train No:", no, "Train Name:", name, "Time (HH:mm):", time, "Status:", status};
        int result = JOptionPane.showConfirmDialog(this, fields, "Add Train", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String[] row = new String[]{no.getText().trim(), name.getText().trim(), time.getText().trim(), status.getText().trim()};
            trainData.add(row);
            refreshTable(trainData);
            saveData();
        }
    }

    private void loadData() {
        if (!dataFile.exists()) {
            trainData.add(new String[]{"1001", "Chennai Express", "10:00", "On Time"});
            trainData.add(new String[]{"1002", "Bangalore Mail", "10:30", "Delayed"});
            trainData.add(new String[]{"1003", "Mumbai Express", "11:00", "Arrival"});
            saveData();
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(dataFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\|");
                if (parts.length >= 4) trainData.add(new String[]{parts[0], parts[1], parts[2], parts[3]});
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void saveData() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(dataFile, false))) {
            for (String[] r : trainData) {
                bw.write(String.join("|", r));
                bw.newLine();
            }
            JOptionPane.showMessageDialog(this, "Train records saved to:\n" + dataFile.getAbsolutePath());
        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to save data: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TrainDelayViewer().setVisible(true));
    }
}