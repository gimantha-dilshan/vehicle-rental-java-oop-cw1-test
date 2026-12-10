import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Simple Swing GUI with 3 tabs: Vehicles, Customers, and Rentals
public class RentalGUI extends JFrame {
    private RentalManager manager;

    // Vehicle tab components
    private JTextField vIdField = new JTextField(8);
    private JComboBox<String> vTypeBox = new JComboBox<>(new String[]{"Car", "Van", "Motorbike"});
    private JTextField vBrandField = new JTextField(10);
    private JTextField vModelField = new JTextField(10);
    private JTextField vRateField = new JTextField(7);
    private JTextField vExtraField = new JTextField(8);
    private JCheckBox vAcCheck = new JCheckBox("AC (Car)", true);
    private DefaultTableModel vehicleTableModel;
    private JTable vehicleTable;

    // Customer tab components
    private JTextField cIdField = new JTextField(8);
    private JTextField cNameField = new JTextField(12);
    private JTextField cPhoneField = new JTextField(10);
    private JTextField cLicenseField = new JTextField(10);
    private DefaultTableModel customerTableModel;
    private JTable customerTable;

    // Rental tab components
    private JComboBox<Vehicle> rVehicleBox = new JComboBox<>();
    private JComboBox<Customer> rCustomerBox = new JComboBox<>();
    private JTextField rDaysField = new JTextField("3", 5);
    private DefaultTableModel rentalTableModel;
    private JTable rentalTable;

    public RentalGUI(RentalManager manager) {
        this.manager = manager;

        setTitle("Vehicle Rental Management System");
        setSize(950, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Vehicles", createVehiclesPanel());
        tabs.addTab("Customers", createCustomersPanel());
        tabs.addTab("Rentals", createRentalsPanel());

        add(tabs);
        refreshAll();
    }

    private JPanel createVehiclesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("ID:"));
        form.add(vIdField);
        form.add(new JLabel("Type:"));
        form.add(vTypeBox);
        form.add(new JLabel("Brand:"));
        form.add(vBrandField);
        form.add(new JLabel("Model:"));
        form.add(vModelField);
        form.add(new JLabel("Rate ($):"));
        form.add(vRateField);
        form.add(new JLabel("Seats/Cargo/CC:"));
        form.add(vExtraField);
        form.add(vAcCheck);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add Vehicle");
        JButton updateBtn = new JButton("Update Rate");
        JButton deleteBtn = new JButton("Delete Selected");
        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.NORTH);
        top.add(buttons, BorderLayout.SOUTH);

        vehicleTableModel = new DefaultTableModel(
                new String[]{"ID", "Type", "Brand", "Model", "Rate ($/day)", "Details", "Status"}, 0);
        vehicleTable = new JTable(vehicleTableModel);

        addBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addVehicleAction();
            }
        });

        updateBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateVehicleAction();
            }
        });

        deleteBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteVehicleAction();
            }
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(vehicleTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCustomersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("ID:"));
        form.add(cIdField);
        form.add(new JLabel("Name:"));
        form.add(cNameField);
        form.add(new JLabel("Phone:"));
        form.add(cPhoneField);
        form.add(new JLabel("License No:"));
        form.add(cLicenseField);

        JButton addBtn = new JButton("Add Customer");
        JButton updateBtn = new JButton("Update Phone");
        JButton deleteBtn = new JButton("Delete Selected");
        form.add(addBtn);
        form.add(updateBtn);
        form.add(deleteBtn);

        customerTableModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Phone", "License No"}, 0);
        customerTable = new JTable(customerTableModel);

        addBtn.addActionListener(e -> addCustomerAction());
        updateBtn.addActionListener(e -> updateCustomerAction());
        deleteBtn.addActionListener(e -> deleteCustomerAction());

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(customerTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRentalsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Vehicle:"));
        form.add(rVehicleBox);
        form.add(new JLabel("Customer:"));
        form.add(rCustomerBox);
        form.add(new JLabel("Days:"));
        form.add(rDaysField);

        JButton rentBtn = new JButton("Rent Vehicle");
        JButton returnBtn = new JButton("Return Selected");
        form.add(rentBtn);
        form.add(returnBtn);

        rentalTableModel = new DefaultTableModel(
                new String[]{"Rental ID", "Vehicle", "Customer", "Days", "Total Cost ($)", "Status"}, 0);
        rentalTable = new JTable(rentalTableModel);

        rentBtn.addActionListener(e -> rentVehicleAction());
        returnBtn.addActionListener(e -> returnVehicleAction());

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(rentalTable), BorderLayout.CENTER);
        return panel;
    }

    // --- EVENT HANDLERS ---
    private void addVehicleAction() {
        try {
            String id = vIdField.getText().trim();
            String type = (String) vTypeBox.getSelectedItem();
            String brand = vBrandField.getText().trim();
            String model = vModelField.getText().trim();
            double rate = Double.parseDouble(vRateField.getText().trim());
            double extra = Double.parseDouble(vExtraField.getText().trim());

            if (id.isEmpty() || brand.isEmpty() || model.isEmpty() || rate <= 0) {
                JOptionPane.showMessageDialog(this, "Please fill all fields with valid values.");
                return;
            }

            Vehicle v;
            if (type.equals("Car")) {
                v = new Car(id, brand, model, rate, (int) extra, vAcCheck.isSelected());
            } else if (type.equals("Van")) {
                v = new Van(id, brand, model, rate, extra);
            } else {
                v = new Motorbike(id, brand, model, rate, (int) extra);
            }

            if (manager.addVehicle(v)) {
                refreshAll();
                vIdField.setText("");
                vBrandField.setText("");
                vModelField.setText("");
                vRateField.setText("");
                vExtraField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Vehicle ID already exists!");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Rate and Seats/Cargo/CC must be numbers.");
        }
    }

    private void updateVehicleAction() {
        int row = vehicleTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a vehicle row first.");
            return;
        }
        String id = (String) vehicleTableModel.getValueAt(row, 0);
        String input = JOptionPane.showInputDialog(this, "Enter new daily rate ($):");
        if (input != null) {
            try {
                double newRate = Double.parseDouble(input.trim());
                Vehicle v = manager.searchVehicle(id);
                if (v != null && newRate > 0) {
                    v.setDailyRate(newRate);
                    refreshAll();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid number.");
            }
        }
    }

    private void deleteVehicleAction() {
        int row = vehicleTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a vehicle row first.");
            return;
        }
        String id = (String) vehicleTableModel.getValueAt(row, 0);
        if (manager.deleteVehicle(id)) {
            refreshAll();
        } else {
            JOptionPane.showMessageDialog(this, "Cannot delete a rented vehicle!");
        }
    }

    private void addCustomerAction() {
        String id = cIdField.getText().trim();
        String name = cNameField.getText().trim();
        String phone = cPhoneField.getText().trim();
        String license = cLicenseField.getText().trim();

        if (id.isEmpty() || name.isEmpty() || phone.isEmpty() || license.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all customer fields.");
            return;
        }

        if (manager.addCustomer(new Customer(id, name, phone, license))) {
            refreshAll();
            cIdField.setText("");
            cNameField.setText("");
            cPhoneField.setText("");
            cLicenseField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Customer ID already exists!");
        }
    }

    private void updateCustomerAction() {
        int row = customerTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a customer row first.");
            return;
        }
        String id = (String) customerTableModel.getValueAt(row, 0);
        String newPhone = JOptionPane.showInputDialog(this, "Enter new phone number:");
        if (newPhone != null && !newPhone.trim().isEmpty()) {
            Customer c = manager.searchCustomer(id);
            if (c != null) {
                c.setPhone(newPhone.trim());
                refreshAll();
            }
        }
    }

    private void deleteCustomerAction() {
        int row = customerTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a customer row first.");
            return;
        }
        String id = (String) customerTableModel.getValueAt(row, 0);
        if (manager.deleteCustomer(id)) {
            refreshAll();
        } else {
            JOptionPane.showMessageDialog(this, "Cannot delete customer with active rentals!");
        }
    }

    private void rentVehicleAction() {
        Vehicle v = (Vehicle) rVehicleBox.getSelectedItem();
        Customer c = (Customer) rCustomerBox.getSelectedItem();
        if (v == null || c == null) {
            JOptionPane.showMessageDialog(this, "No available vehicle or customer selected.");
            return;
        }
        try {
            int days = Integer.parseInt(rDaysField.getText().trim());
            Rental rental = manager.rentVehicle(v.getVehicleId(), c.getCustomerId(), days);
            if (rental != null) {
                refreshAll();
                JOptionPane.showMessageDialog(this,
                        "Rented successfully!\nTotal Cost: $" + rental.getTotalCost());
            } else {
                JOptionPane.showMessageDialog(this, "Rental failed. Check days (> 0) and availability.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Days must be a whole number.");
        }
    }

    private void returnVehicleAction() {
        int row = rentalTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a rental row first.");
            return;
        }
        String rentalId = (String) rentalTableModel.getValueAt(row, 0);
        if (manager.returnVehicle(rentalId)) {
            refreshAll();
            JOptionPane.showMessageDialog(this, "Vehicle returned and marked Available.");
        } else {
            JOptionPane.showMessageDialog(this, "This rental is already returned.");
        }
    }

    private void refreshAll() {
        vehicleTableModel.setRowCount(0);
        rVehicleBox.removeAllItems();
        for (int i = 0; i < manager.getVehicles().size(); i++) {
            Vehicle v = manager.getVehicles().get(i);
            vehicleTableModel.addRow(new Object[]{
                    v.getVehicleId(), v.getVehicleType(), v.getBrand(),
                    v.getModel(), v.getDailyRate(), v.getDetails(), v.getStatus()
            });
            if (v.getStatus().equals("Available")) {
                rVehicleBox.addItem(v);
            }
        }

        customerTableModel.setRowCount(0);
        rCustomerBox.removeAllItems();
        for (int i = 0; i < manager.getCustomers().size(); i++) {
            Customer c = manager.getCustomers().get(i);
            customerTableModel.addRow(new Object[]{
                    c.getCustomerId(), c.getName(), c.getPhone(), c.getLicenseNo()
            });
            rCustomerBox.addItem(c);
        }

        rentalTableModel.setRowCount(0);
        for (int i = 0; i < manager.getRentals().size(); i++) {
            Rental r = manager.getRentals().get(i);
            rentalTableModel.addRow(new Object[]{
                    r.getRentalId(),
                    r.getVehicle().getBrand() + " " + r.getVehicle().getModel(),
                    r.getCustomer().getName(),
                    r.getDays(),
                    r.getTotalCost(),
                    r.getStatus()
            });
        }
    }
}
