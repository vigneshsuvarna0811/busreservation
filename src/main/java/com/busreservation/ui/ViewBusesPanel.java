package com.busreservation.ui;

import com.busreservation.model.Bus;
import com.busreservation.service.ReservationService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel that lists all buses in a styled table.
 */
public class ViewBusesPanel extends JPanel {
    private final ReservationService service;
    private JTable busTable;
    private DefaultTableModel tableModel;
    private final MainDashboard parentFrame;

    public ViewBusesPanel(ReservationService service, MainDashboard parentFrame) {
        this.service = service;
        this.parentFrame = parentFrame;
        
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(248, 250, 252)); // slate-50
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Create Panel Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(248, 250, 252));
        
        JLabel titleLabel = new JLabel("Available Buses");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(15, 23, 42)); // slate-900
        
        JLabel subtitleLabel = new JLabel("Real-time routes, seat availability, and fare information");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 116, 139)); // slate-500
        
        JPanel titleGroup = new JPanel(new GridLayout(2, 1, 4, 4));
        titleGroup.setBackground(new Color(248, 250, 252));
        titleGroup.add(titleLabel);
        titleGroup.add(subtitleLabel);
        
        JButton refreshBtn = createStyledButton("Refresh List");
        refreshBtn.addActionListener(e -> loadBusData());

        headerPanel.add(titleGroup, BorderLayout.WEST);
        headerPanel.add(refreshBtn, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);

        // Table initialization
        String[] columns = {"ID", "Bus Number", "Source", "Destination", "Departure", "Arrival", "Total Seats", "Available Seats", "Fare ($)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        busTable = new JTable(tableModel);
        styleTable(busTable);

        JScrollPane scrollPane = new JScrollPane(busTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);

        loadBusData();
    }

    private void styleTable(JTable table) {
        table.setRowHeight(38);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(239, 246, 255)); // light blue
        table.setSelectionForeground(new Color(25, 99, 235));
        table.setShowGrid(true);
        table.setGridColor(new Color(241, 245, 249));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(241, 245, 249)); // slate-100
        header.setForeground(new Color(71, 85, 105)); // slate-600
        header.setPreferredSize(new Dimension(100, 40));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(203, 213, 225)));

        // Center or format specific columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(7).setCellRenderer(centerRenderer);

        // Bold and right align fare
        DefaultTableCellRenderer fareRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFoc, int row, int col) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(t, val, isSel, hasFoc, row, col);
                label.setFont(new Font("Segoe UI", Font.BOLD, 14));
                label.setForeground(new Color(16, 185, 129)); // emerald green
                label.setHorizontalAlignment(JLabel.RIGHT);
                return label;
            }
        };
        table.getColumnModel().getColumn(8).setCellRenderer(fareRenderer);

        // Highlight available seats
        DefaultTableCellRenderer seatRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFoc, int row, int col) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(t, val, isSel, hasFoc, row, col);
                label.setHorizontalAlignment(JLabel.CENTER);
                if (val instanceof Integer) {
                    int seats = (Integer) val;
                    if (seats == 0) {
                        label.setForeground(new Color(239, 68, 68)); // red-500
                        label.setText("SOLD OUT");
                    } else if (seats < 5) {
                        label.setForeground(new Color(245, 158, 11)); // amber-500
                        label.setText(seats + " left");
                    } else {
                        label.setForeground(new Color(16, 185, 129)); // emerald-500
                    }
                }
                return label;
            }
        };
        table.getColumnModel().getColumn(7).setCellRenderer(seatRenderer);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(new Color(29, 78, 216)); // darker blue
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(37, 99, 235)); // accent blue
                } else {
                    g2.setColor(new Color(59, 130, 246)); // primary blue
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(130, 40));
        return button;
    }

    public void loadBusData() {
        tableModel.setRowCount(0);
        try {
            List<Bus> buses = service.getAllBuses();
            for (Bus bus : buses) {
                tableModel.addRow(new Object[]{
                    bus.getBusId(),
                    bus.getBusNumber(),
                    bus.getSource(),
                    bus.getDestination(),
                    bus.getDepartureTime(),
                    bus.getArrivalTime(),
                    bus.getTotalSeats(),
                    bus.getAvailableSeats(),
                    bus.getFarePerSeat()
                });
            }
        } catch (SQLException e) {
            parentFrame.showError("Database Error", "Failed to retrieve bus data:\n" + e.getMessage());
        }
    }
}
