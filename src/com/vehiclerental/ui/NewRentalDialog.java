package com.vehiclerental.ui;

import com.vehiclerental.exception.RentalException;
import com.vehiclerental.model.Customer;
import com.vehiclerental.model.PaymentMethod;
import com.vehiclerental.model.Rental;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.service.RentalService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Modal dialog for creating a new rental booking with live polymorphic cost preview.
 */
public class NewRentalDialog extends JDialog {
    private final RentalService service;
    private Rental createdRental;

    private final JComboBox<Vehicle> vehicleCombo = new JComboBox<>();
    private final JComboBox<Customer> customerCombo = new JComboBox<>();
    private final JTextField startDateField = new JTextField(LocalDate.now().toString());
    private final JTextField endDateField = new JTextField(LocalDate.now().plusDays(2).toString());
    private final JComboBox<PaymentMethod> paymentCombo = new JComboBox<>(PaymentMethod.values());
    private final JLabel estimateLabel = new JLabel("-");

    public NewRentalDialog(Frame owner, RentalService service) {
        super(owner, "Create New Rental", true);
        this.service = service;

        loadOptions();
        buildUi();
        updateCostEstimate();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void loadOptions() {
        List<Vehicle> available = service.getAvailableVehicles();
        for (Vehicle v : available) {
            vehicleCombo.addItem(v);
        }
        for (Customer c : service.getAllCustomers()) {
            customerCombo.addItem(c);
        }
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        UiTheme.addFormPadding(root);

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.add(new JLabel("Available Vehicle:"));
        form.add(vehicleCombo);
        form.add(new JLabel("Customer:"));
        form.add(customerCombo);
        form.add(new JLabel("Start Date (YYYY-MM-DD):"));
        form.add(startDateField);
        form.add(new JLabel("End Date (YYYY-MM-DD):"));
        form.add(endDateField);
        form.add(new JLabel("Payment Method:"));
        form.add(paymentCombo);
        form.add(new JLabel("Estimated Total:"));
        estimateLabel.setFont(UiTheme.FONT_BOLD);
        estimateLabel.setForeground(UiTheme.PRIMARY);
        form.add(estimateLabel);

        DocumentListener recalcListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateCostEstimate();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateCostEstimate();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateCostEstimate();
            }
        };
        vehicleCombo.addActionListener(e -> updateCostEstimate());
        startDateField.getDocument().addDocumentListener(recalcListener);
        endDateField.getDocument().addDocumentListener(recalcListener);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton cancelBtn = UiTheme.createSecondaryButton("Cancel");
        JButton confirmBtn = UiTheme.createButton("Confirm Rental", UiTheme.ACCENT_GREEN);
        cancelBtn.addActionListener(e -> dispose());
        confirmBtn.addActionListener(e -> onConfirm());
        buttons.add(cancelBtn);
        buttons.add(confirmBtn);

        root.add(form, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void updateCostEstimate() {
        Vehicle selected = (Vehicle) vehicleCombo.getSelectedItem();
        if (selected == null) {
            estimateLabel.setText("No available vehicles");
            return;
        }
        try {
            LocalDate start = LocalDate.parse(startDateField.getText().trim());
            LocalDate end = LocalDate.parse(endDateField.getText().trim());
            if (end.isBefore(start)) {
                estimateLabel.setText("End date before start date");
                return;
            }
            int days = (int) ChronoUnit.DAYS.between(start, end) + 1;
            double cost = selected.calculateRentalCost(days);
            estimateLabel.setText(String.format("$%.2f (%d day(s) - %s pricing)",
                    cost, days, selected.getVehicleType()));
        } catch (DateTimeParseException ex) {
            estimateLabel.setText("Enter valid YYYY-MM-DD dates");
        }
    }

    private void onConfirm() {
        Vehicle selectedVehicle = (Vehicle) vehicleCombo.getSelectedItem();
        Customer selectedCustomer = (Customer) customerCombo.getSelectedItem();
        if (selectedVehicle == null) {
            UiTheme.showError(this, "No available vehicle selected.");
            return;
        }
        if (selectedCustomer == null) {
            UiTheme.showError(this, "No customer selected. Please register a customer first.");
            return;
        }
        try {
            LocalDate start = LocalDate.parse(startDateField.getText().trim());
            LocalDate end = LocalDate.parse(endDateField.getText().trim());
            PaymentMethod method = (PaymentMethod) paymentCombo.getSelectedItem();
            createdRental = service.createRental(
                    selectedVehicle.getVehicleId(),
                    selectedCustomer.getCustomerId(),
                    start, end, method
            );
            dispose();
        } catch (DateTimeParseException ex) {
            UiTheme.showError(this, "Dates must follow YYYY-MM-DD format (e.g., 2026-12-05).");
        } catch (RentalException ex) {
            UiTheme.showError(this, ex.getMessage());
        }
    }

    public Rental getCreatedRental() {
        return createdRental;
    }
}
