package com.vehiclerental.ui;

import com.vehiclerental.model.Rental;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.service.RentalService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

/**
 * Dashboard tab summarizing fleet KPIs, type breakdown, recent rentals, and quick actions.
 */
public class DashboardPanel extends JPanel {
    private final RentalService service;
    private final Runnable onQuickNewRental;
    private final Runnable onQuickAddVehicle;
    private final Runnable onQuickAddCustomer;

    private final JLabel totalFleetLabel = new JLabel("0");
    private final JLabel availableLabel = new JLabel("0");
    private final JLabel activeRentalsLabel = new JLabel("0");
    private final JLabel revenueLabel = new JLabel("$0.00");

    private final DefaultTableModel fleetSummaryModel = new DefaultTableModel(
            new Object[]{"Category", "Total", "Available", "Rented", "Maintenance"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel recentRentalsModel = new DefaultTableModel(
            new Object[]{"Rental ID", "Vehicle", "Customer", "Period", "Total ($)", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public DashboardPanel(RentalService service, Runnable onQuickNewRental,
                          Runnable onQuickAddVehicle, Runnable onQuickAddCustomer) {
        this.service = service;
        this.onQuickNewRental = onQuickNewRental;
        this.onQuickAddVehicle = onQuickAddVehicle;
        this.onQuickAddCustomer = onQuickAddCustomer;

        setLayout(new BorderLayout(16, 16));
        setBackground(UiTheme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        buildUi();
        refresh();
    }

    private void buildUi() {
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.add(UiTheme.createKpiCard("Total Fleet", totalFleetLabel, UiTheme.PRIMARY));
        kpiGrid.add(UiTheme.createKpiCard("Available Vehicles", availableLabel, UiTheme.ACCENT_GREEN));
        kpiGrid.add(UiTheme.createKpiCard("Active Rentals", activeRentalsLabel, UiTheme.ACCENT_AMBER));
        kpiGrid.add(UiTheme.createKpiCard("Total Revenue", revenueLabel, UiTheme.PRIMARY_DARK));

        JPanel quickBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        quickBar.setBackground(UiTheme.BG_CARD);
        quickBar.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT));
        JLabel quickLabel = new JLabel("Quick Actions:");
        quickLabel.setFont(UiTheme.FONT_BOLD);
        JButton rentBtn = UiTheme.createButton("+ New Rental", UiTheme.ACCENT_GREEN);
        JButton addVehBtn = UiTheme.createButton("+ Add Vehicle", UiTheme.PRIMARY);
        JButton addCusBtn = UiTheme.createButton("+ Register Customer", UiTheme.PRIMARY_DARK);
        rentBtn.addActionListener(e -> onQuickNewRental.run());
        addVehBtn.addActionListener(e -> onQuickAddVehicle.run());
        addCusBtn.addActionListener(e -> onQuickAddCustomer.run());
        quickBar.add(quickLabel);
        quickBar.add(rentBtn);
        quickBar.add(addVehBtn);
        quickBar.add(addCusBtn);

        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);
        topSection.add(kpiGrid, BorderLayout.CENTER);
        topSection.add(quickBar, BorderLayout.SOUTH);

        JTable fleetTable = new JTable(fleetSummaryModel);
        UiTheme.styleTable(fleetTable);
        JPanel fleetCard = createTableCard("Fleet Breakdown by Vehicle Subtype (Polymorphism)", fleetTable);

        JTable recentTable = new JTable(recentRentalsModel);
        UiTheme.styleTable(recentTable);
        recentTable.getColumnModel().getColumn(5).setCellRenderer(UiTheme.createStatusCellRenderer());
        JPanel recentCard = createTableCard("Recent Rental Transactions", recentTable);

        JPanel tablesGrid = new JPanel(new GridLayout(1, 2, 14, 0));
        tablesGrid.setOpaque(false);
        tablesGrid.add(fleetCard);
        tablesGrid.add(recentCard);

        add(topSection, BorderLayout.NORTH);
        add(tablesGrid, BorderLayout.CENTER);
    }

    private JPanel createTableCard(String title, JTable table) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(UiTheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UiTheme.FONT_SECTION);
        card.add(titleLbl, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    public void refresh() {
        totalFleetLabel.setText(String.valueOf(service.getTotalVehicleCount()));
        availableLabel.setText(String.valueOf(service.getAvailableVehicleCount()));
        activeRentalsLabel.setText(String.valueOf(service.getActiveRentalCount()));
        revenueLabel.setText(String.format("$%.2f", service.getTotalRevenue()));

        fleetSummaryModel.setRowCount(0);
        for (String type : new String[]{"Car", "Van", "Motorbike"}) {
            List<Vehicle> ofType = service.searchVehicles("", type, null);
            long avail = ofType.stream().filter(Vehicle::isAvailable).count();
            long rented = ofType.stream().filter(v -> v.getStatus().name().equals("RENTED")).count();
            long maint = ofType.stream().filter(v -> v.getStatus().name().equals("MAINTENANCE")).count();
            fleetSummaryModel.addRow(new Object[]{type, ofType.size(), avail, rented, maint});
        }

        recentRentalsModel.setRowCount(0);
        List<Rental> allRentals = service.getAllRentals();
        int startIdx = Math.max(0, allRentals.size() - 8);
        for (int i = allRentals.size() - 1; i >= startIdx; i--) {
            Rental r = allRentals.get(i);
            recentRentalsModel.addRow(new Object[]{
                    r.getRentalId(),
                    r.getVehicle().getDisplayName(),
                    r.getCustomer().getFullName(),
                    r.getStartDate() + " -> " + r.getEndDate(),
                    String.format("%.2f", r.getTotalCost()),
                    r.getStatus().getDisplayName()
            });
        }
    }
}
