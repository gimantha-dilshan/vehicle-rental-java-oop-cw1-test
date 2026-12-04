package com.vehiclerental.ui;

import com.vehiclerental.exception.RentalException;
import com.vehiclerental.model.Rental;
import com.vehiclerental.model.RentalStatus;
import com.vehiclerental.service.RentalService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Rental booking, vehicle return (with overdue late-fee handling), cancellation, and receipt tab.
 */
public class RentalsPanel extends JPanel {
    private final Frame ownerFrame;
    private final RentalService service;
    private final Runnable onDataChanged;

    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> statusFilterCombo = new JComboBox<>(
            new String[]{"All", "Active", "Returned", "Cancelled"});

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Rental ID", "Vehicle", "Customer", "Start Date", "Due Date", "Returned",
                    "Base ($)", "Late Fee ($)", "Total ($)", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public RentalsPanel(Frame ownerFrame, RentalService service, Runnable onDataChanged) {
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
        filters.add(new JLabel("Status:"));
        filters.add(statusFilterCombo);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton newBtn = UiTheme.createButton("+ New Rental", UiTheme.ACCENT_GREEN);
        JButton returnBtn = UiTheme.createButton("Return Vehicle", UiTheme.PRIMARY);
        JButton receiptBtn = UiTheme.createSecondaryButton("View Receipt");
        JButton cancelBtn = UiTheme.createButton("Cancel Rental", UiTheme.ACCENT_RED);

        newBtn.addActionListener(e -> openNewRentalDialog());
        returnBtn.addActionListener(e -> returnSelectedRental());
        receiptBtn.addActionListener(e -> viewReceipt());
        cancelBtn.addActionListener(e -> cancelSelectedRental());

        actions.add(newBtn);
        actions.add(returnBtn);
        actions.add(receiptBtn);
        actions.add(cancelBtn);

        topBar.add(filters, BorderLayout.WEST);
        topBar.add(actions, BorderLayout.EAST);

        UiTheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(9).setCellRenderer(UiTheme.createStatusCellRenderer());
        table.getColumnModel().getColumn(1).setPreferredWidth(180);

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
        statusFilterCombo.addActionListener(e -> refresh());

        add(topBar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void openNewRentalDialog() {
        NewRentalDialog dialog = new NewRentalDialog(ownerFrame, service);
        dialog.setVisible(true);
        Rental created = dialog.getCreatedRental();
        if (created != null) {
            onDataChanged.run();
            showReceiptDialog(created);
        }
    }

    private Rental getSelectedRental() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiTheme.showError(this, "Please select a rental record first.");
            return null;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        try {
            return service.getRentalById(id);
        } catch (RentalException e) {
            UiTheme.showError(this, e.getMessage());
            return null;
        }
    }

    private void returnSelectedRental() {
        Rental rental = getSelectedRental();
        if (rental == null) return;
        if (rental.getStatus() != RentalStatus.ACTIVE) {
            UiTheme.showError(this, "Only active rentals can be returned.");
            return;
        }

        String input = JOptionPane.showInputDialog(
                this,
                "Enter Actual Return Date (YYYY-MM-DD):\nDue Date: " + rental.getEndDate(),
                LocalDate.now().toString()
        );
        if (input == null) return;

        try {
            LocalDate returnDate = LocalDate.parse(input.trim());
            Rental updated = service.returnVehicle(rental.getRentalId(), returnDate);
            onDataChanged.run();
            showReceiptDialog(updated);
        } catch (DateTimeParseException ex) {
            UiTheme.showError(this, "Invalid date format. Please use YYYY-MM-DD.");
        } catch (RentalException ex) {
            UiTheme.showError(this, ex.getMessage());
        }
    }

    private void cancelSelectedRental() {
        Rental rental = getSelectedRental();
        if (rental == null) return;
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Cancel rental " + rental.getRentalId() + " and release " + rental.getVehicle().getDisplayName() + "?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.cancelRental(rental.getRentalId());
                onDataChanged.run();
            } catch (RentalException ex) {
                UiTheme.showError(this, ex.getMessage());
            }
        }
    }

    private void viewReceipt() {
        Rental rental = getSelectedRental();
        if (rental != null) {
            showReceiptDialog(rental);
        }
    }

    private void showReceiptDialog(Rental rental) {
        JTextArea area = new JTextArea(rental.generateReceiptText(), 16, 42);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Rental Receipt - " + rental.getRentalId(), JOptionPane.INFORMATION_MESSAGE);
    }

    public void refresh() {
        String query = searchField.getText();
        String statusStr = (String) statusFilterCombo.getSelectedItem();
        RentalStatus status = switch (statusStr == null ? "All" : statusStr) {
            case "Active" -> RentalStatus.ACTIVE;
            case "Returned" -> RentalStatus.RETURNED;
            case "Cancelled" -> RentalStatus.CANCELLED;
            default -> null;
        };

        List<Rental> rentals = service.searchRentals(query, status);
        tableModel.setRowCount(0);
        for (Rental r : rentals) {
            tableModel.addRow(new Object[]{
                    r.getRentalId(),
                    r.getVehicle().getDisplayName(),
                    r.getCustomer().getFullName(),
                    r.getStartDate(),
                    r.getEndDate(),
                    r.getActualReturnDate() == null ? "-" : r.getActualReturnDate(),
                    String.format("%.2f", r.getBaseCost()),
                    String.format("%.2f", r.getLateFee()),
                    String.format("%.2f", r.getTotalCost()),
                    r.getStatus().getDisplayName()
            });
        }
    }
}
