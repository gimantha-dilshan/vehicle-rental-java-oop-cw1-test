package com.vehiclerental.ui;

import com.vehiclerental.exception.RentalException;
import com.vehiclerental.model.Customer;
import com.vehiclerental.service.RentalService;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;

/**
 * Modal dialog for creating or editing a {@link Customer}.
 */
public class CustomerDialog extends JDialog {
    private final RentalService service;
    private final Customer editingCustomer;
    private boolean saved;

    private final JTextField idField = new JTextField(18);
    private final JTextField nameField = new JTextField(18);
    private final JTextField licenseField = new JTextField(18);
    private final JTextField phoneField = new JTextField(18);
    private final JTextField emailField = new JTextField(18);

    public CustomerDialog(Frame owner, RentalService service, Customer editingCustomer) {
        super(owner, editingCustomer == null ? "Register Customer" : "Edit Customer", true);
        this.service = service;
        this.editingCustomer = editingCustomer;

        buildUi();
        populate();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        UiTheme.addFormPadding(root);

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.add(new JLabel("Customer ID:"));
        idField.setEditable(false);
        form.add(idField);
        form.add(new JLabel("Full Name:"));
        form.add(nameField);
        form.add(new JLabel("Driver License No:"));
        form.add(licenseField);
        form.add(new JLabel("Phone Number:"));
        form.add(phoneField);
        form.add(new JLabel("Email Address:"));
        form.add(emailField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton cancelBtn = UiTheme.createSecondaryButton("Cancel");
        JButton saveBtn = UiTheme.createButton(editingCustomer == null ? "Add Customer" : "Save Changes", UiTheme.PRIMARY);
        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> onSave());
        buttons.add(cancelBtn);
        buttons.add(saveBtn);

        root.add(form, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void populate() {
        if (editingCustomer == null) {
            idField.setText(service.nextCustomerId());
        } else {
            idField.setText(editingCustomer.getCustomerId());
            nameField.setText(editingCustomer.getFullName());
            licenseField.setText(editingCustomer.getDriverLicenseNumber());
            phoneField.setText(editingCustomer.getPhoneNumber());
            emailField.setText(editingCustomer.getEmail());
        }
    }

    private void onSave() {
        try {
            if (editingCustomer == null) {
                Customer customer = new Customer(
                        idField.getText().trim(),
                        nameField.getText(),
                        licenseField.getText(),
                        phoneField.getText(),
                        emailField.getText()
                );
                service.addCustomer(customer);
            } else {
                service.updateCustomer(
                        editingCustomer.getCustomerId(),
                        nameField.getText(),
                        licenseField.getText(),
                        phoneField.getText(),
                        emailField.getText()
                );
            }
            saved = true;
            dispose();
        } catch (RentalException ex) {
            UiTheme.showError(this, ex.getMessage());
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
