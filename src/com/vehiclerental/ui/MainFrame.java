package com.vehiclerental.ui;

import com.vehiclerental.exception.RentalException;
import com.vehiclerental.service.RentalService;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Primary application window hosting the header and tabbed management modules.
 */
public class MainFrame extends JFrame {
    private final RentalService service;
    private DashboardPanel dashboardPanel;
    private VehiclesPanel vehiclesPanel;
    private CustomersPanel customersPanel;
    private RentalsPanel rentalsPanel;
    private JTabbedPane tabbedPane;

    public MainFrame(RentalService service) {
        super("Vehicle Rental Management System - OOP CW1");
        this.service = service;

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 680));
        setSize(1200, 740);
        setLocationRelativeTo(null);

        buildUi();
        registerWindowClosing();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG_APP);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("Vehicle Rental Management System");
        title.setFont(UiTheme.FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Standalone Java OOP Application  |  Fleet, Customers & Rental Billing");
        subtitle.setFont(UiTheme.FONT_SUBTITLE);
        subtitle.setForeground(new Color(191, 219, 254));

        JPanel titleStack = new JPanel(new BorderLayout(0, 2));
        titleStack.setOpaque(false);
        titleStack.add(title, BorderLayout.NORTH);
        titleStack.add(subtitle, BorderLayout.SOUTH);
        header.add(titleStack, BorderLayout.WEST);

        vehiclesPanel = new VehiclesPanel(this, service, this::refreshAllTabs);
        customersPanel = new CustomersPanel(this, service, this::refreshAllTabs);
        rentalsPanel = new RentalsPanel(this, service, this::refreshAllTabs);
        dashboardPanel = new DashboardPanel(
                service,
                () -> {
                    tabbedPane.setSelectedIndex(3);
                    rentalsPanel.openNewRentalDialog();
                },
                () -> {
                    tabbedPane.setSelectedIndex(1);
                    vehiclesPanel.openAddDialog();
                },
                () -> {
                    tabbedPane.setSelectedIndex(2);
                    customersPanel.openAddDialog();
                }
        );

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UiTheme.FONT_BOLD);
        tabbedPane.addTab("Dashboard", dashboardPanel);
        tabbedPane.addTab("Vehicles (Fleet)", vehiclesPanel);
        tabbedPane.addTab("Customers", customersPanel);
        tabbedPane.addTab("Rentals & Returns", rentalsPanel);

        root.add(header, BorderLayout.NORTH);
        root.add(tabbedPane, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void refreshAllTabs() {
        dashboardPanel.refresh();
        vehiclesPanel.refresh();
        customersPanel.refresh();
        rentalsPanel.refresh();
    }

    private void registerWindowClosing() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                try {
                    service.save();
                } catch (RentalException ex) {
                    UiTheme.showError(MainFrame.this, "Could not save data on exit: " + ex.getMessage());
                }
                dispose();
                System.exit(0);
            }
        });
    }
}
