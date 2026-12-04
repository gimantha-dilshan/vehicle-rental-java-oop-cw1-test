package com.vehiclerental.ui;

import com.vehiclerental.exception.RentalException;
import com.vehiclerental.model.Customer;
import com.vehiclerental.service.RentalService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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
 * Customer management tab providing full CRUD and live search.
 */
public class CustomersPanel extends JPanel {
    private final Frame ownerFrame;
    private final RentalService service;
    private final Runnable onDataChanged;

    private final JTextField searchField = new JTextField(22);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Customer ID", "Full Name", "Driver License", "Phone", "Email"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public CustomersPanel(Frame ownerFrame, RentalService service, Runnable onDataChanged) {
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

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search Customers:"));
        searchPanel.add(searchField);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton addBtn = UiTheme.createButton("+ Register Customer", UiTheme.PRIMARY);
        JButton editBtn = UiTheme.createSecondaryButton("Edit");
        JButton delBtn = UiTheme.createButton("Delete", UiTheme.ACCENT_RED);

        addBtn.addActionListener(e -> openAddDialog());
        editBtn.addActionListener(e -> editSelected());
        delBtn.addActionListener(e -> deleteSelected());

        actions.add(addBtn);
        actions.add(editBtn);
        actions.add(delBtn);

        topBar.add(searchPanel, BorderLayout.WEST);
        topBar.add(actions, BorderLayout.EAST);

        UiTheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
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

        add(topBar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void openAddDialog() {
        CustomerDialog dialog = new CustomerDialog(ownerFrame, service, null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            onDataChanged.run();
        }
    }

    private Customer getSelectedCustomer() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiTheme.showError(this, "Please select a customer row first.");
            return null;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        try {
            return service.getCustomerById(id);
        } catch (RentalException e) {
            UiTheme.showError(this, e.getMessage());
            return null;
        }
    }

    private void editSelected() {
        Customer c = getSelectedCustomer();
        if (c == null) return;
        CustomerDialog dialog = new CustomerDialog(ownerFrame, service, c);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            onDataChanged.run();
        }
    }

    private void deleteSelected() {
        Customer c = getSelectedCustomer();
        if (c == null) return;
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete customer " + c.getFullName() + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.deleteCustomer(c.getCustomerId());
                onDataChanged.run();
            } catch (RentalException ex) {
                UiTheme.showError(this, ex.getMessage());
            }
        }
    }

    public void refresh() {
        List<Customer> customers = service.searchCustomers(searchField.getText());
        tableModel.setRowCount(0);
        for (Customer c : customers) {
            tableModel.addRow(new Object[]{
                    c.getCustomerId(),
                    c.getFullName(),
                    c.getDriverLicenseNumber(),
                    c.getPhoneNumber(),
                    c.getEmail()
            });
        }
    }
}
