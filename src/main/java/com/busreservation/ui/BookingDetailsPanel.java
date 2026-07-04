package com.busreservation.ui;

import com.busreservation.model.Booking;
import com.busreservation.model.Bus;
import com.busreservation.model.Passenger;
import com.busreservation.service.ReservationService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel to search and view reservation records.
 * Supports searching by ticket ID or passenger name.
 */
public class BookingDetailsPanel extends JPanel {
    private final ReservationService service;
    private final MainDashboard parentFrame;

    private JTextField searchField;
    private JTable resultTable;
    private DefaultTableModel tableModel;

    public BookingDetailsPanel(ReservationService service, MainDashboard parentFrame) {
        this.service = service;
        this.parentFrame = parentFrame;

        setLayout(new BorderLayout(24, 24));
        setBackground(new Color(248, 250, 252)); // slate-50
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Create Panel Header
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        headerPanel.setBackground(new Color(248, 250, 252));
        
        JLabel titleLabel = new JLabel("Search Bookings");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(15, 23, 42)); // slate-900
        
        JLabel subtitleLabel = new JLabel("Query database records using a Ticket ID or Passenger Name");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 116, 139)); // slate-500
        
        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);
        add(headerPanel, BorderLayout.NORTH);

        // Center Panel: Search Form + Table results
        JPanel contentPanel = new JPanel(new BorderLayout(20, 20));
        contentPanel.setBackground(new Color(248, 250, 252));

        // Search Control Bar
        JPanel controlBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        controlBar.setBackground(new Color(248, 250, 252));

        JLabel inputLabel = new JLabel("Search Query:");
        inputLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        inputLabel.setForeground(new Color(71, 85, 105));

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(300, 38));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        
        // Add listener to search on Enter key press
        searchField.addActionListener(e -> performSearch());

        JButton searchBtn = createStyledButton("Search");
        searchBtn.addActionListener(e -> performSearch());

        JButton clearBtn = createStyledButton("Clear");
        clearBtn.setBackground(new Color(226, 232, 240)); // light slate
        clearBtn.setForeground(new Color(71, 85, 105));
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            tableModel.setRowCount(0);
        });

        controlBar.add(inputLabel);
        controlBar.add(searchField);
        controlBar.add(searchBtn);
        controlBar.add(clearBtn);
        contentPanel.add(controlBar, BorderLayout.NORTH);

        // Table definition
        String[] columns = {"Ticket ID", "Passenger Name", "Age/Gender", "Contact No.", "Bus No.", "Route", "Seat", "Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        resultTable = new JTable(tableModel);
        styleTable(resultTable);

        JScrollPane scrollPane = new JScrollPane(resultTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);
    }

    private void styleTable(JTable table) {
        table.setRowHeight(38);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(239, 246, 255));
        table.setSelectionForeground(new Color(25, 99, 235));
        table.setShowGrid(true);
        table.setGridColor(new Color(241, 245, 249));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(new Color(71, 85, 105));
        header.setPreferredSize(new Dimension(100, 40));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(203, 213, 225)));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setPreferredWidth(95);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(7).setCellRenderer(centerRenderer);

        // Styled Status column
        DefaultTableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFoc, int row, int col) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(t, val, isSel, hasFoc, row, col);
                label.setHorizontalAlignment(JLabel.CENTER);
                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                if (val != null) {
                    String status = val.toString();
                    if ("BOOKED".equals(status)) {
                        label.setForeground(new Color(16, 185, 129)); // emerald green
                    } else if ("CANCELLED".equals(status)) {
                        label.setForeground(new Color(156, 163, 175)); // gray
                    }
                }
                return label;
            }
        };
        table.getColumnModel().getColumn(8).setCellRenderer(statusRenderer);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(new Color(29, 78, 216));
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(37, 99, 235));
                } else {
                    g2.setColor(new Color(59, 130, 246));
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
        button.setPreferredSize(new Dimension(100, 38));
        return button;
    }

    private void performSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a ticket ID or passenger name to search.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        tableModel.setRowCount(0);
        List<Booking> results = new ArrayList<>();

        try {
            // First search: check for exact ticket ID
            Booking byId = service.getBookingById(query);
            if (byId != null) {
                results.add(byId);
            } else {
                // Second search: check passenger name
                results.addAll(service.getBookingsByPassengerName(query));
            }

            if (results.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No records found matching: " + query, "No Results", JOptionPane.INFORMATION_MESSAGE);
            } else {
                for (Booking booking : results) {
                    Passenger p = booking.getPassenger();
                    Bus b = booking.getBus();
                    tableModel.addRow(new Object[]{
                        booking.getTicketId(),
                        p.getName(),
                        p.getAge() + " / " + p.getGender(),
                        p.getContactNumber(),
                        b.getBusNumber(),
                        b.getSource() + " \u2192 " + b.getDestination(),
                        p.getSeatNumber(),
                        booking.getBookingDate().toString(),
                        booking.getStatus().name()
                    });
                }
            }
        } catch (SQLException e) {
            parentFrame.showError("Database Error", "Search query failed:\n" + e.getMessage());
        }
    }

    public void resetPanel() {
        searchField.setText("");
        tableModel.setRowCount(0);
    }
}
