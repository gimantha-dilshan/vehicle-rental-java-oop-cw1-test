package com.vehiclerental.ui;

import com.vehiclerental.exception.RentalException;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.VehicleStatus;
import com.vehiclerental.service.RentalService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Fleet management tab providing full CRUD, live search, and status filtering for vehicles.
 */
public class VehiclesPanel extends JPanel {
    private final RentalService service;
    private final Frame ownerFrame;
    private final Runnable onDataChanged;

    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> typeFilterCombo = new JComboBox<>(new String[]{"All", "Car", "Van", "Motorbike"});
    private final JComboBox<String> statusFilterCombo = new JComboBox<>(
            new String[]{"All", "Available", "Rented", "Maintenance"});

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Type", "Brand", "Model", "Year", "Reg No", "Rate ($/day)", "Specifications", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public VehiclesPanel(Frame ownerFrame, RentalService service, Runnable onDataChanged) {
        this.ownerFrame = ownerFrame;
        this.service = service;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(12, 12));
        setBackground(UiTheme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        buildUi();
        refresh();
    }

    private void buildUi() {
        JPanel topBar = new JPanel(new BorderLayout(10, 10));
        topBar.setBackground(UiTheme.BG_CARD);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        filters.add(new JLabel("Search:"));
        filters.add(searchField);
        filters.add(new JLabel("Type:"));
        filters.add(typeFilterCombo);
        filters.add(new JLabel("Status:"));
        filters.add(statusFilterCombo);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton addBtn = UiTheme.createButton("+ Add Vehicle", UiTheme.PRIMARY);
        JButton editBtn = UiTheme.createSecondaryButton("Edit");
        JButton maintBtn = UiTheme.createButton("Toggle Maintenance", UiTheme.ACCENT_AMBER);
        JButton delBtn = UiTheme.createButton("Delete", UiTheme.ACCENT_RED);

        addBtn.addActionListener(e -> openAddDialog());
        editBtn.addActionListener(e -> editSelected());
        maintBtn.addActionListener(e -> toggleMaintenance());
        delBtn.addActionListener(e -> deleteSelected());

        actions.add(addBtn);
        actions.add(editBtn);
        actions.add(maintBtn);
        actions.add(delBtn);

        topBar.add(filters, BorderLayout.WEST);
        topBar.add(actions, BorderLayout.EAST);

        UiTheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(8).setCellRenderer(UiTheme.createStatusCellRenderer());
        table.getColumnModel().getColumn(7).setPreferredWidth(230);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    editSelected();
                }
            }
        });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refresh();
            }
        });
        typeFilterCombo.addActionListener(e -> refresh());
        statusFilterCombo.addActionListener(e -> refresh());

        add(topBar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void openAddDialog() {
        VehicleDialog dialog = new VehicleDialog(ownerFrame, service, null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            onDataChanged.run();
        }
    }

    private Vehicle getSelectedVehicle() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiTheme.showError(this, "Please select a vehicle row first.");
            return null;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        try {
            return service.getVehicleById(id);
        } catch (RentalException e) {
            UiTheme.showError(this, e.getMessage());
            return null;
        }
    }

    private void editSelected() {
        Vehicle v = getSelectedVehicle();
        if (v == null) return;
        VehicleDialog dialog = new VehicleDialog(ownerFrame, service, v);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            onDataChanged.run();
        }
    }

    private void toggleMaintenance() {
        Vehicle v = getSelectedVehicle();
        if (v == null) return;
        try {
            VehicleStatus next = v.getStatus() == VehicleStatus.MAINTENANCE
                    ? VehicleStatus.AVAILABLE
                    : VehicleStatus.MAINTENANCE;
            service.setVehicleStatus(v.getVehicleId(), next);
            onDataChanged.run();
        } catch (RentalException ex) {
            UiTheme.showError(this, ex.getMessage());
        }
    }

    private void deleteSelected() {
        Vehicle v = getSelectedVehicle();
        if (v == null) return;
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete vehicle " + v.getDisplayName() + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.deleteVehicle(v.getVehicleId());
                onDataChanged.run();
            } catch (RentalException ex) {
                UiTheme.showError(this, ex.getMessage());
            }
        }
    }

    public void refresh() {
        String query = searchField.getText();
        String type = (String) typeFilterCombo.getSelectedItem();
        String statusStr = (String) statusFilterCombo.getSelectedItem();
        VehicleStatus status = switch (statusStr == null ? "All" : statusStr) {
            case "Available" -> VehicleStatus.AVAILABLE;
            case "Rented" -> VehicleStatus.RENTED;
            case "Maintenance" -> VehicleStatus.MAINTENANCE;
            default -> null;
        };

        List<Vehicle> list = service.searchVehicles(query, type, status);
        tableModel.setRowCount(0);
        for (Vehicle v : list) {
            tableModel.addRow(new Object[]{
                    v.getVehicleId(),
                    v.getVehicleType(),
                    v.getBrand(),
                    v.getModel(),
                    v.getYear(),
                    v.getRegistrationNumber(),
                    String.format("%.2f", v.getDailyRate()),
                    v.getTypeSpecificDetails(),
                    v.getStatus().getDisplayName()
            });
        }
    }
}
