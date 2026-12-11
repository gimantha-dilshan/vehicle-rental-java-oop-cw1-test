import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class RentalForm extends javax.swing.JFrame {

    private RentalManager manager;
    private DefaultTableModel vehicleTableModel;
    private DefaultTableModel customerTableModel;
    private DefaultTableModel rentalTableModel;
    private DefaultTableModel ongoingRentalTableModel;
    private JLabel summaryVehiclesValue;
    private JLabel summaryCustomersValue;
    private JLabel summaryRentalsValue;
    private JLabel summaryOngoingValue;
    private JLabel summaryCompletedValue;
    private JLabel summaryIncomeValue;
    private JLabel summaryOutstandingValue;
    private JLabel summaryTotalValue;

    public RentalForm(RentalManager manager) {
        this.manager = manager;
        initComponents();
        setLocationRelativeTo(null);

        vehicleTableModel = (DefaultTableModel) tblVehicles.getModel();
        customerTableModel = (DefaultTableModel) tblCustomers.getModel();
        rentalTableModel = (DefaultTableModel) tblRentals.getModel();

        tabbedPane.addTab("Ongoing & Summary", createSummaryPanel());
        refreshAll();
    }

    private JPanel createSummaryPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel title = new JLabel("Rental overview");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JLabel subtitle = new JLabel("Live rental status and financial summary. Income below is calculated from returned rentals; payments are not tracked separately.");
        subtitle.setForeground(new Color(95, 105, 115));
        JPanel heading = new JPanel(new BorderLayout(0, 5));
        heading.add(title, BorderLayout.NORTH);
        heading.add(subtitle, BorderLayout.CENTER);

        JPanel metrics = new JPanel(new GridLayout(2, 4, 10, 10));
        metrics.setBorder(BorderFactory.createEmptyBorder(14, 0, 8, 0));
        summaryVehiclesValue = new JLabel("0");
        summaryCustomersValue = new JLabel("0");
        summaryRentalsValue = new JLabel("0");
        summaryOngoingValue = new JLabel("0");
        summaryCompletedValue = new JLabel("0");
        summaryIncomeValue = new JLabel("$0.00");
        summaryOutstandingValue = new JLabel("$0.00");
        summaryTotalValue = new JLabel("$0.00");
        metrics.add(createMetricCard("Vehicles", summaryVehiclesValue));
        metrics.add(createMetricCard("Customers", summaryCustomersValue));
        metrics.add(createMetricCard("All rentals", summaryRentalsValue));
        metrics.add(createMetricCard("Ongoing rentals", summaryOngoingValue));
        metrics.add(createMetricCard("Returned rentals", summaryCompletedValue));
        metrics.add(createMetricCard("Income from returned rentals", summaryIncomeValue));
        metrics.add(createMetricCard("Ongoing rental value", summaryOutstandingValue));
        metrics.add(createMetricCard("Total rental value", summaryTotalValue));

        JPanel top = new JPanel(new BorderLayout());
        top.add(heading, BorderLayout.NORTH);
        top.add(metrics, BorderLayout.CENTER);

        ongoingRentalTableModel = new DefaultTableModel(
                new Object[][]{},
                new String[]{"Rental ID", "Vehicle", "Customer", "Days", "Rental Value ($)"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable ongoingTable = new JTable(ongoingRentalTableModel);
        ongoingTable.setRowHeight(26);
        ongoingTable.setFillsViewportHeight(true);
        JScrollPane ongoingScroll = new JScrollPane(ongoingTable);
        ongoingScroll.setBorder(BorderFactory.createTitledBorder("Currently ongoing rentals"));

        panel.add(top, BorderLayout.NORTH);
        panel.add(ongoingScroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMetricCard(String title, JLabel value) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 232)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        JLabel caption = new JLabel(title);
        caption.setForeground(new Color(95, 105, 115));
        value.setFont(value.getFont().deriveFont(Font.BOLD, 20f));
        value.setForeground(new Color(33, 75, 120));
        value.setHorizontalAlignment(SwingConstants.LEFT);
        card.add(caption, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tabbedPane = new javax.swing.JTabbedPane();
        panelVehicles = new javax.swing.JPanel();
        lblVId = new javax.swing.JLabel();
        txtVId = new javax.swing.JTextField();
        lblVType = new javax.swing.JLabel();
        cmbVType = new javax.swing.JComboBox<String>();
        lblVBrand = new javax.swing.JLabel();
        txtVBrand = new javax.swing.JTextField();
        lblVModel = new javax.swing.JLabel();
        txtVModel = new javax.swing.JTextField();
        lblVRate = new javax.swing.JLabel();
        txtVRate = new javax.swing.JTextField();
        lblVExtra = new javax.swing.JLabel();
        txtVExtra = new javax.swing.JTextField();
        chkAC = new javax.swing.JCheckBox();
        btnAddVehicle = new javax.swing.JButton();
        btnUpdateRate = new javax.swing.JButton();
        btnDeleteVehicle = new javax.swing.JButton();
        scrollVehicles = new javax.swing.JScrollPane();
        tblVehicles = new javax.swing.JTable();
        panelCustomers = new javax.swing.JPanel();
        lblCId = new javax.swing.JLabel();
        txtCId = new javax.swing.JTextField();
        lblCName = new javax.swing.JLabel();
        txtCName = new javax.swing.JTextField();
        lblCPhone = new javax.swing.JLabel();
        txtCPhone = new javax.swing.JTextField();
        lblCLicense = new javax.swing.JLabel();
        txtCLicense = new javax.swing.JTextField();
        btnAddCustomer = new javax.swing.JButton();
        btnUpdatePhone = new javax.swing.JButton();
        btnDeleteCustomer = new javax.swing.JButton();
        scrollCustomers = new javax.swing.JScrollPane();
        tblCustomers = new javax.swing.JTable();
        panelRentals = new javax.swing.JPanel();
        lblRVehicle = new javax.swing.JLabel();
        cmbRVehicle = new javax.swing.JComboBox<Vehicle>();
        lblRCustomer = new javax.swing.JLabel();
        cmbRCustomer = new javax.swing.JComboBox<Customer>();
        lblRDays = new javax.swing.JLabel();
        txtRDays = new javax.swing.JTextField();
        btnRent = new javax.swing.JButton();
        btnReturn = new javax.swing.JButton();
        scrollRentals = new javax.swing.JScrollPane();
        tblRentals = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Vehicle Rental Management System");

        lblVId.setText("ID:");

        lblVType.setText("Type:");

        cmbVType.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[] { "Car", "Van", "Motorbike" }));

        lblVBrand.setText("Brand:");

        lblVModel.setText("Model:");

        lblVRate.setText("Rate ($):");

        lblVExtra.setText("Seats/Cargo/CC:");

        chkAC.setSelected(true);
        chkAC.setText("AC (Car)");

        btnAddVehicle.setText("Add Vehicle");
        btnAddVehicle.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddVehicleActionPerformed(evt);
            }
        });

        btnUpdateRate.setText("Update Rate");
        btnUpdateRate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateRateActionPerformed(evt);
            }
        });

        btnDeleteVehicle.setText("Delete Selected");
        btnDeleteVehicle.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteVehicleActionPerformed(evt);
            }
        });

        tblVehicles.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Type", "Brand", "Model", "Rate ($/day)", "Details", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollVehicles.setViewportView(tblVehicles);

        javax.swing.GroupLayout panelVehiclesLayout = new javax.swing.GroupLayout(panelVehicles);
        panelVehicles.setLayout(panelVehiclesLayout);
        panelVehiclesLayout.setHorizontalGroup(
            panelVehiclesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelVehiclesLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelVehiclesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollVehicles)
                    .addGroup(panelVehiclesLayout.createSequentialGroup()
                        .addGroup(panelVehiclesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelVehiclesLayout.createSequentialGroup()
                                .addComponent(lblVId)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtVId, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(lblVType)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbVType, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(lblVBrand)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtVBrand, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(lblVModel)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtVModel, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(lblVRate)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtVRate, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(lblVExtra)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtVExtra, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(chkAC))
                            .addGroup(panelVehiclesLayout.createSequentialGroup()
                                .addComponent(btnAddVehicle)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnUpdateRate)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnDeleteVehicle)))
                        .addGap(0, 12, Short.MAX_VALUE)))
                .addGap(12, 12, 12))
        );
        panelVehiclesLayout.setVerticalGroup(
            panelVehiclesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelVehiclesLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelVehiclesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblVId)
                    .addComponent(txtVId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblVType)
                    .addComponent(cmbVType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblVBrand)
                    .addComponent(txtVBrand, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblVModel)
                    .addComponent(txtVModel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblVRate)
                    .addComponent(txtVRate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblVExtra)
                    .addComponent(txtVExtra, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkAC))
                .addGap(10, 10, 10)
                .addGroup(panelVehiclesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddVehicle)
                    .addComponent(btnUpdateRate)
                    .addComponent(btnDeleteVehicle))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scrollVehicles, javax.swing.GroupLayout.DEFAULT_SIZE, 420, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );

        tabbedPane.addTab("Vehicles", panelVehicles);

        lblCId.setText("ID:");

        lblCName.setText("Name:");

        lblCPhone.setText("Phone:");

        lblCLicense.setText("License No:");

        btnAddCustomer.setText("Add Customer");
        btnAddCustomer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddCustomerActionPerformed(evt);
            }
        });

        btnUpdatePhone.setText("Update Phone");
        btnUpdatePhone.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdatePhoneActionPerformed(evt);
            }
        });

        btnDeleteCustomer.setText("Delete Selected");
        btnDeleteCustomer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteCustomerActionPerformed(evt);
            }
        });

        tblCustomers.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Name", "Phone", "License No"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollCustomers.setViewportView(tblCustomers);

        javax.swing.GroupLayout panelCustomersLayout = new javax.swing.GroupLayout(panelCustomers);
        panelCustomers.setLayout(panelCustomersLayout);
        panelCustomersLayout.setHorizontalGroup(
            panelCustomersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustomersLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelCustomersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollCustomers)
                    .addGroup(panelCustomersLayout.createSequentialGroup()
                        .addComponent(lblCId)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCId, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblCName)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCName, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblCPhone)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCPhone, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblCLicense)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCLicense, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnAddCustomer)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnUpdatePhone)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnDeleteCustomer)
                        .addGap(0, 12, Short.MAX_VALUE)))
                .addGap(12, 12, 12))
        );
        panelCustomersLayout.setVerticalGroup(
            panelCustomersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustomersLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelCustomersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCId)
                    .addComponent(txtCId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCName)
                    .addComponent(txtCName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCPhone)
                    .addComponent(txtCPhone, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCLicense)
                    .addComponent(txtCLicense, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAddCustomer)
                    .addComponent(btnUpdatePhone)
                    .addComponent(btnDeleteCustomer))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scrollCustomers, javax.swing.GroupLayout.DEFAULT_SIZE, 453, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );

        tabbedPane.addTab("Customerssss", panelCustomers);

        lblRVehicle.setText("Vehicle:");

        lblRCustomer.setText("Customer:");

        lblRDays.setText("Days:");

        txtRDays.setText("3");

        btnRent.setText("Rent Vehicle");
        btnRent.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRentActionPerformed(evt);
            }
        });

        btnReturn.setText("Return Selected");
        btnReturn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReturnActionPerformed(evt);
            }
        });

        tblRentals.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Rental ID", "Vehicle", "Customer", "Days", "Total Cost ($)", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollRentals.setViewportView(tblRentals);

        javax.swing.GroupLayout panelRentalsLayout = new javax.swing.GroupLayout(panelRentals);
        panelRentals.setLayout(panelRentalsLayout);
        panelRentalsLayout.setHorizontalGroup(
            panelRentalsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRentalsLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelRentalsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollRentals)
                    .addGroup(panelRentalsLayout.createSequentialGroup()
                        .addComponent(lblRVehicle)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbRVehicle, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblRCustomer)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbRCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblRDays)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtRDays, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnRent)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnReturn)
                        .addGap(0, 12, Short.MAX_VALUE)))
                .addGap(12, 12, 12))
        );
        panelRentalsLayout.setVerticalGroup(
            panelRentalsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRentalsLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelRentalsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRVehicle)
                    .addComponent(cmbRVehicle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblRCustomer)
                    .addComponent(cmbRCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblRDays)
                    .addComponent(txtRDays, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRent)
                    .addComponent(btnReturn))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scrollRentals, javax.swing.GroupLayout.DEFAULT_SIZE, 453, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );

        tabbedPane.addTab("Rentals", panelRentals);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tabbedPane)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tabbedPane)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddVehicleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddVehicleActionPerformed
        try {
            String id = txtVId.getText().trim();
            String type = (String) cmbVType.getSelectedItem();
            String brand = txtVBrand.getText().trim();
            String model = txtVModel.getText().trim();
            double rate = Double.parseDouble(txtVRate.getText().trim());
            double extra = Double.parseDouble(txtVExtra.getText().trim());

            if (id.isEmpty() || brand.isEmpty() || model.isEmpty() || rate <= 0) {
                JOptionPane.showMessageDialog(this, "Please fill all fields with valid values.");
                return;
            }

            Vehicle v;
            if (type.equals("Car")) {
                v = new Car(id, brand, model, rate, (int) extra, chkAC.isSelected());
            } else if (type.equals("Van")) {
                v = new Van(id, brand, model, rate, extra);
            } else {
                v = new Motorbike(id, brand, model, rate, (int) extra);
            }

            if (manager.addVehicle(v)) {
                refreshAll();
                txtVId.setText("");
                txtVBrand.setText("");
                txtVModel.setText("");
                txtVRate.setText("");
                txtVExtra.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Vehicle ID already exists!");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Rate and Seats/Cargo/CC must be numbers.");
        }
    }//GEN-LAST:event_btnAddVehicleActionPerformed

    private void btnUpdateRateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateRateActionPerformed
        int row = tblVehicles.getSelectedRow();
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
    }//GEN-LAST:event_btnUpdateRateActionPerformed

    private void btnDeleteVehicleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteVehicleActionPerformed
        int row = tblVehicles.getSelectedRow();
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
    }//GEN-LAST:event_btnDeleteVehicleActionPerformed

    private void btnAddCustomerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddCustomerActionPerformed
        String id = txtCId.getText().trim();
        String name = txtCName.getText().trim();
        String phone = txtCPhone.getText().trim();
        String license = txtCLicense.getText().trim();

        if (id.isEmpty() || name.isEmpty() || phone.isEmpty() || license.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all customer fields.");
            return;
        }

        if (manager.addCustomer(new Customer(id, name, phone, license))) {
            refreshAll();
            txtCId.setText("");
            txtCName.setText("");
            txtCPhone.setText("");
            txtCLicense.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Customer ID already exists!");
        }
    }//GEN-LAST:event_btnAddCustomerActionPerformed

    private void btnUpdatePhoneActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdatePhoneActionPerformed
        int row = tblCustomers.getSelectedRow();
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
    }//GEN-LAST:event_btnUpdatePhoneActionPerformed

    private void btnDeleteCustomerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteCustomerActionPerformed
        int row = tblCustomers.getSelectedRow();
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
    }//GEN-LAST:event_btnDeleteCustomerActionPerformed

    private void btnRentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRentActionPerformed
        Vehicle v = (Vehicle) cmbRVehicle.getSelectedItem();
        Customer c = (Customer) cmbRCustomer.getSelectedItem();
        if (v == null || c == null) {
            JOptionPane.showMessageDialog(this, "No available vehicle or customer selected.");
            return;
        }
        try {
            int days = Integer.parseInt(txtRDays.getText().trim());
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
    }//GEN-LAST:event_btnRentActionPerformed

    private void btnReturnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReturnActionPerformed
        int row = tblRentals.getSelectedRow();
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
    }//GEN-LAST:event_btnReturnActionPerformed

    private void refreshAll() {
        vehicleTableModel.setRowCount(0);
        cmbRVehicle.removeAllItems();
        for (int i = 0; i < manager.getVehicles().size(); i++) {
            Vehicle v = manager.getVehicles().get(i);
            vehicleTableModel.addRow(new Object[]{
                    v.getVehicleId(), v.getVehicleType(), v.getBrand(),
                    v.getModel(), v.getDailyRate(), v.getDetails(), v.getStatus()
            });
            if (v.getStatus().equals("Available")) {
                cmbRVehicle.addItem(v);
            }
        }

        customerTableModel.setRowCount(0);
        cmbRCustomer.removeAllItems();
        for (int i = 0; i < manager.getCustomers().size(); i++) {
            Customer c = manager.getCustomers().get(i);
            customerTableModel.addRow(new Object[]{
                    c.getCustomerId(), c.getName(), c.getPhone(), c.getLicenseNo()
            });
            cmbRCustomer.addItem(c);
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

        refreshSummaryTab();
    }

    private void refreshSummaryTab() {
        ongoingRentalTableModel.setRowCount(0);
        int ongoingCount = 0;
        int completedCount = 0;
        double ongoingValue = 0.0;
        double completedIncome = 0.0;
        double totalRentalValue = 0.0;

        for (Rental rental : manager.getRentals()) {
            totalRentalValue += rental.getTotalCost();
            if ("Active".equalsIgnoreCase(rental.getStatus())) {
                ongoingCount++;
                ongoingValue += rental.getTotalCost();
                ongoingRentalTableModel.addRow(new Object[]{
                        rental.getRentalId(),
                        rental.getVehicle().getBrand() + " " + rental.getVehicle().getModel(),
                        rental.getCustomer().getName(),
                        rental.getDays(),
                        String.format("$%.2f", rental.getTotalCost())
                });
            } else if ("Returned".equalsIgnoreCase(rental.getStatus())) {
                completedCount++;
                completedIncome += rental.getTotalCost();
            }
        }

        summaryVehiclesValue.setText(String.valueOf(manager.getVehicles().size()));
        summaryCustomersValue.setText(String.valueOf(manager.getCustomers().size()));
        summaryRentalsValue.setText(String.valueOf(manager.getRentals().size()));
        summaryOngoingValue.setText(String.valueOf(ongoingCount));
        summaryCompletedValue.setText(String.valueOf(completedCount));
        summaryIncomeValue.setText(String.format("$%.2f", completedIncome));
        summaryOutstandingValue.setText(String.format("$%.2f", ongoingValue));
        summaryTotalValue.setText(String.format("$%.2f", totalRentalValue));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddCustomer;
    private javax.swing.JButton btnAddVehicle;
    private javax.swing.JButton btnDeleteCustomer;
    private javax.swing.JButton btnDeleteVehicle;
    private javax.swing.JButton btnRent;
    private javax.swing.JButton btnReturn;
    private javax.swing.JButton btnUpdatePhone;
    private javax.swing.JButton btnUpdateRate;
    private javax.swing.JCheckBox chkAC;
    private javax.swing.JComboBox<Customer> cmbRCustomer;
    private javax.swing.JComboBox<Vehicle> cmbRVehicle;
    private javax.swing.JComboBox<String> cmbVType;
    private javax.swing.JLabel lblCId;
    private javax.swing.JLabel lblCLicense;
    private javax.swing.JLabel lblCName;
    private javax.swing.JLabel lblCPhone;
    private javax.swing.JLabel lblRCustomer;
    private javax.swing.JLabel lblRDays;
    private javax.swing.JLabel lblRVehicle;
    private javax.swing.JLabel lblVBrand;
    private javax.swing.JLabel lblVExtra;
    private javax.swing.JLabel lblVId;
    private javax.swing.JLabel lblVModel;
    private javax.swing.JLabel lblVRate;
    private javax.swing.JLabel lblVType;
    private javax.swing.JPanel panelCustomers;
    private javax.swing.JPanel panelRentals;
    private javax.swing.JPanel panelVehicles;
    private javax.swing.JScrollPane scrollCustomers;
    private javax.swing.JScrollPane scrollRentals;
    private javax.swing.JScrollPane scrollVehicles;
    private javax.swing.JTabbedPane tabbedPane;
    private javax.swing.JTable tblCustomers;
    private javax.swing.JTable tblRentals;
    private javax.swing.JTable tblVehicles;
    private javax.swing.JTextField txtCId;
    private javax.swing.JTextField txtCLicense;
    private javax.swing.JTextField txtCName;
    private javax.swing.JTextField txtCPhone;
    private javax.swing.JTextField txtRDays;
    private javax.swing.JTextField txtVBrand;
    private javax.swing.JTextField txtVExtra;
    private javax.swing.JTextField txtVId;
    private javax.swing.JTextField txtVModel;
    private javax.swing.JTextField txtVRate;
    // End of variables declaration//GEN-END:variables
}
