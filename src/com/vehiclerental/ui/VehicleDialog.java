package com.vehiclerental.ui;

import com.vehiclerental.exception.RentalException;
import com.vehiclerental.exception.ValidationException;
import com.vehiclerental.model.Car;
import com.vehiclerental.model.FuelType;
import com.vehiclerental.model.Motorbike;
import com.vehiclerental.model.Van;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.VehicleStatus;
import com.vehiclerental.service.RentalService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;

/**
 * Modal dialog for creating or editing Car, Van, and Motorbike entities.
 */
public class VehicleDialog extends JDialog {
    private final RentalService service;
    private final Vehicle editingVehicle;
    private boolean saved;

    private final JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Car", "Van", "Motorbike"});
    private final JTextField idField = new JTextField();
    private final JTextField brandField = new JTextField();
    private final JTextField modelField = new JTextField();
    private final JTextField yearField = new JTextField();
    private final JTextField regField = new JTextField();
    private final JTextField rateField = new JTextField();

    // Car fields
    private final JTextField seatsField = new JTextField("5");
    private final JComboBox<FuelType> fuelCombo = new JComboBox<>(FuelType.values());
    private final JCheckBox acCheck = new JCheckBox("Air Conditioning Included", true);

    // Van fields
    private final JTextField cargoField = new JTextField("1000");
    private final JTextField vanPassengersField = new JTextField("9");
    private final JCheckBox permitCheck = new JCheckBox("Requires Commercial Permit", false);

    // Motorbike fields
    private final JTextField engineCcField = new JTextField("150");
    private final JCheckBox helmetCheck = new JCheckBox("Helmet Included", true);

    private final CardLayout typeCardLayout = new CardLayout();
    private final JPanel typeSpecificPanel = new JPanel(typeCardLayout);

    public VehicleDialog(Frame owner, RentalService service, Vehicle editingVehicle) {
        super(owner, editingVehicle == null ? "Add New Vehicle" : "Edit Vehicle", true);
        this.service = service;
        this.editingVehicle = editingVehicle;

        buildUi();
        populateFields();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        UiTheme.addFormPadding(root);

        JPanel commonPanel = new JPanel(new GridLayout(0, 2, 10, 8));
        commonPanel.add(new JLabel("Vehicle Type:"));
        commonPanel.add(typeCombo);
        commonPanel.add(new JLabel("Vehicle ID:"));
        idField.setEditable(false);
        commonPanel.add(idField);
        commonPanel.add(new JLabel("Brand:"));
        commonPanel.add(brandField);
        commonPanel.add(new JLabel("Model:"));
        commonPanel.add(modelField);
        commonPanel.add(new JLabel("Year:"));
        commonPanel.add(yearField);
        commonPanel.add(new JLabel("Registration No:"));
        commonPanel.add(regField);
        commonPanel.add(new JLabel("Daily Rate ($):"));
        commonPanel.add(rateField);

        // Type-specific cards
        JPanel carPanel = new JPanel(new GridLayout(0, 2, 10, 8));
        carPanel.setBorder(BorderFactory.createTitledBorder("Car Specifications"));
        carPanel.add(new JLabel("Seating Capacity (2-9):"));
        carPanel.add(seatsField);
        carPanel.add(new JLabel("Fuel Type:"));
        carPanel.add(fuelCombo);
        carPanel.add(new JLabel("Climate Control:"));
        carPanel.add(acCheck);

        JPanel vanPanel = new JPanel(new GridLayout(0, 2, 10, 8));
        vanPanel.setBorder(BorderFactory.createTitledBorder("Van Specifications"));
        vanPanel.add(new JLabel("Cargo Capacity (kg):"));
        vanPanel.add(cargoField);
        vanPanel.add(new JLabel("Passenger Capacity (2-18):"));
        vanPanel.add(vanPassengersField);
        vanPanel.add(new JLabel("Permit:"));
        vanPanel.add(permitCheck);

        JPanel bikePanel = new JPanel(new GridLayout(0, 2, 10, 8));
        bikePanel.setBorder(BorderFactory.createTitledBorder("Motorbike Specifications"));
        bikePanel.add(new JLabel("Engine CC (50-2500):"));
        bikePanel.add(engineCcField);
        bikePanel.add(new JLabel("Safety Gear:"));
        bikePanel.add(helmetCheck);

        typeSpecificPanel.add(carPanel, "Car");
        typeSpecificPanel.add(vanPanel, "Van");
        typeSpecificPanel.add(bikePanel, "Motorbike");

        typeCombo.addActionListener(e -> {
            String selected = (String) typeCombo.getSelectedItem();
            typeCardLayout.show(typeSpecificPanel, selected);
        });

        JPanel formStack = new JPanel(new BorderLayout(0, 10));
        formStack.add(commonPanel, BorderLayout.NORTH);
        formStack.add(typeSpecificPanel, BorderLayout.CENTER);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton cancelBtn = UiTheme.createSecondaryButton("Cancel");
        JButton saveBtn = UiTheme.createButton(editingVehicle == null ? "Add Vehicle" : "Save Changes", UiTheme.PRIMARY);
        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> onSave());
        buttonBar.add(cancelBtn);
        buttonBar.add(saveBtn);

        root.add(formStack, BorderLayout.CENTER);
        root.add(buttonBar, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void populateFields() {
        if (editingVehicle == null) {
            idField.setText(service.nextVehicleId());
            yearField.setText("2024");
            typeCardLayout.show(typeSpecificPanel, "Car");
            return;
        }

        typeCombo.setSelectedItem(editingVehicle.getVehicleType());
        typeCombo.setEnabled(false);
        idField.setText(editingVehicle.getVehicleId());
        brandField.setText(editingVehicle.getBrand());
        modelField.setText(editingVehicle.getModel());
        yearField.setText(String.valueOf(editingVehicle.getYear()));
        regField.setText(editingVehicle.getRegistrationNumber());
        rateField.setText(String.valueOf(editingVehicle.getDailyRate()));

        if (editingVehicle instanceof Car car) {
            seatsField.setText(String.valueOf(car.getSeatingCapacity()));
            fuelCombo.setSelectedItem(car.getFuelType());
            acCheck.setSelected(car.isHasAirConditioning());
        } else if (editingVehicle instanceof Van van) {
            cargoField.setText(String.valueOf(van.getCargoCapacityKg()));
            vanPassengersField.setText(String.valueOf(van.getPassengerCapacity()));
            permitCheck.setSelected(van.isRequiresCommercialPermit());
        } else if (editingVehicle instanceof Motorbike bike) {
            engineCcField.setText(String.valueOf(bike.getEngineCC()));
            helmetCheck.setSelected(bike.isHelmetIncluded());
        }
        typeCardLayout.show(typeSpecificPanel, editingVehicle.getVehicleType());
    }

    private void onSave() {
        try {
            String id = idField.getText().trim();
            String brand = brandField.getText();
            String model = modelField.getText();
            int year = parseInt(yearField.getText(), "Year");
            String reg = regField.getText();
            double rate = parseDouble(rateField.getText(), "Daily Rate");

            String type = (String) typeCombo.getSelectedItem();
            Vehicle built = switch (type) {
                case "Car" -> new Car(
                        id, brand, model, year, reg, rate,
                        parseInt(seatsField.getText(), "Seating Capacity"),
                        (FuelType) fuelCombo.getSelectedItem(),
                        acCheck.isSelected()
                );
                case "Van" -> new Van(
                        id, brand, model, year, reg, rate,
                        parseDouble(cargoField.getText(), "Cargo Capacity"),
                        parseInt(vanPassengersField.getText(), "Passenger Capacity"),
                        permitCheck.isSelected()
                );
                case "Motorbike" -> new Motorbike(
                        id, brand, model, year, reg, rate,
                        parseInt(engineCcField.getText(), "Engine CC"),
                        helmetCheck.isSelected()
                );
                default -> throw new ValidationException("Unsupported vehicle type.");
            };

            if (editingVehicle == null) {
                service.addVehicle(built);
            } else {
                VehicleStatus currentStatus = editingVehicle.getStatus();
                built.setStatus(currentStatus);
                service.updateVehicle(built);
            }
            saved = true;
            dispose();
        } catch (RentalException ex) {
            UiTheme.showError(this, ex.getMessage());
        }
    }

    private static int parseInt(String raw, String field) throws ValidationException {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a valid whole number.");
        }
    }

    private static double parseDouble(String raw, String field) throws ValidationException {
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a valid decimal number.");
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
