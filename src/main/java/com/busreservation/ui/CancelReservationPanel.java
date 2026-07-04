package com.busreservation.ui;

import com.busreservation.exception.BusNotFoundException;
import com.busreservation.exception.InvalidBookingException;
import com.busreservation.model.Booking;
import com.busreservation.model.Bus;
import com.busreservation.model.Passenger;
import com.busreservation.service.ReservationService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Panel to search and cancel an existing reservation.
 */
public class CancelReservationPanel extends JPanel {
    private final ReservationService service;
    private final MainDashboard parentFrame;

    private JTextField searchField;
    private JButton searchBtn;
    private JButton cancelBtn;

    // Booking Details display labels
    private JPanel detailsPanel;
    private JLabel ticketIdVal;
    private JLabel passengerVal;
    private JLabel routeVal;
    private JLabel seatVal;
    private JLabel dateVal;
    private JLabel statusVal;

    private Booking loadedBooking = null;

    public CancelReservationPanel(ReservationService service, MainDashboard parentFrame) {
        this.service = service;
        this.parentFrame = parentFrame;

        setLayout(new BorderLayout(24, 24));
        setBackground(new Color(248, 250, 252)); // slate-50
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Create Panel Header
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        headerPanel.setBackground(new Color(248, 250, 252));
        
        JLabel titleLabel = new JLabel("Cancel Reservation");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(15, 23, 42)); // slate-900
        
        JLabel subtitleLabel = new JLabel("Locate a booking by Ticket ID and process cancellation to release seat availability");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 116, 139)); // slate-500
        
        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);
        add(headerPanel, BorderLayout.NORTH);

        // Center Panel: Search Bar + Booking Details Card
        JPanel mainContent = new JPanel(new BorderLayout(20, 20));
        mainContent.setBackground(new Color(248, 250, 252));

        // Search Bar at Top of Content
        JPanel searchBarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        searchBarPanel.setBackground(new Color(248, 250, 252));
        
        JLabel searchLabel = new JLabel("Enter Ticket ID:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchLabel.setForeground(new Color(71, 85, 105));
        
        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(280, 38));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        
        searchBtn = createStyledButton("Search Ticket", new Color(59, 130, 246));
        searchBtn.addActionListener(e -> searchBooking());

        searchBarPanel.add(searchLabel);
        searchBarPanel.add(searchField);
        searchBarPanel.add(searchBtn);
        mainContent.add(searchBarPanel, BorderLayout.NORTH);

        // Booking details card
        detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(24, 24, 24, 24)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 12, 10, 12);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Label header for details
        JLabel detailsHeader = new JLabel("Reservation Information");
        detailsHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        detailsHeader.setForeground(new Color(15, 23, 42));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weightx = 1.0;
        detailsPanel.add(detailsHeader, gbc);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(241, 245, 249));
        gbc.gridy = 1;
        detailsPanel.add(sep, gbc);

        gbc.gridwidth = 1;

        // Ticket ID
        gbc.gridy = 2; gbc.gridx = 0; gbc.weightx = 0.3;
        detailsPanel.add(createDetailHeaderLabel("Ticket ID:"), gbc);
        ticketIdVal = createDetailValueLabel("—");
        gbc.gridx = 1; gbc.weightx = 0.7;
        detailsPanel.add(ticketIdVal, gbc);

        // Passenger
        gbc.gridy = 3; gbc.gridx = 0; gbc.weightx = 0.3;
        detailsPanel.add(createDetailHeaderLabel("Passenger:"), gbc);
        passengerVal = createDetailValueLabel("—");
        gbc.gridx = 1; gbc.weightx = 0.7;
        detailsPanel.add(passengerVal, gbc);

        // Bus Route
        gbc.gridy = 4; gbc.gridx = 0; gbc.weightx = 0.3;
        detailsPanel.add(createDetailHeaderLabel("Bus Route & Time:"), gbc);
        routeVal = createDetailValueLabel("—");
        gbc.gridx = 1; gbc.weightx = 0.7;
        detailsPanel.add(routeVal, gbc);

        // Seat Number
        gbc.gridy = 5; gbc.gridx = 0; gbc.weightx = 0.3;
        detailsPanel.add(createDetailHeaderLabel("Seat Number:"), gbc);
        seatVal = createDetailValueLabel("—");
        gbc.gridx = 1; gbc.weightx = 0.7;
        detailsPanel.add(seatVal, gbc);

        // Booking Date
        gbc.gridy = 6; gbc.gridx = 0; gbc.weightx = 0.3;
        detailsPanel.add(createDetailHeaderLabel("Booking Date:"), gbc);
        dateVal = createDetailValueLabel("—");
        gbc.gridx = 1; gbc.weightx = 0.7;
        detailsPanel.add(dateVal, gbc);

        // Booking Status
        gbc.gridy = 7; gbc.gridx = 0; gbc.weightx = 0.3;
        detailsPanel.add(createDetailHeaderLabel("Status:"), gbc);
        statusVal = createDetailValueLabel("—");
        gbc.gridx = 1; gbc.weightx = 0.7;
        detailsPanel.add(statusVal, gbc);

        // Spacer to push button down
        gbc.gridy = 8; gbc.gridx = 0; gbc.gridwidth = 2; gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        detailsPanel.add(new JPanel() {{ setOpaque(false); }}, gbc);

        // Cancel Button (At the bottom of the card)
        gbc.gridy = 9; gbc.gridx = 0; gbc.gridwidth = 2; gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        cancelBtn = createStyledButton("Cancel Reservation", new Color(239, 68, 68)); // red-500
        cancelBtn.setEnabled(false);
        cancelBtn.addActionListener(e -> processCancellation());
        detailsPanel.add(cancelBtn, gbc);

        mainContent.add(detailsPanel, BorderLayout.CENTER);
        add(mainContent, BorderLayout.CENTER);
    }

    private JLabel createDetailHeaderLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(new Color(100, 116, 139)); // slate-500
        return label;
    }

    private JLabel createDetailValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        label.setForeground(new Color(15, 23, 42)); // slate-900
        return label;
    }

    private JButton createStyledButton(String text, Color baseColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (!isEnabled()) {
                    g2.setColor(new Color(226, 232, 240)); // light gray for disabled
                } else if (getModel().isPressed()) {
                    g2.setColor(baseColor.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(baseColor.brighter());
                } else {
                    g2.setColor(baseColor);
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
        button.setPreferredSize(new Dimension(180, 40));
        return button;
    }

    private void searchBooking() {
        String searchTicket = searchField.getText().trim();
        if (searchTicket.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Ticket ID to search.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Booking booking = service.getBookingById(searchTicket);
            if (booking != null) {
                loadedBooking = booking;
                Passenger p = booking.getPassenger();
                Bus b = booking.getBus();

                ticketIdVal.setText(booking.getTicketId());
                passengerVal.setText(p.getName() + " (" + p.getAge() + " yrs, " + p.getGender() + ")");
                routeVal.setText(b.getBusNumber() + ": " + b.getSource() + " \u2192 " + b.getDestination() + " (" + b.getDepartureTime() + ")");
                seatVal.setText("Seat #" + p.getSeatNumber());
                dateVal.setText(booking.getBookingDate().toString());
                
                statusVal.setText(booking.getStatus().name());
                if (booking.getStatus() == Booking.Status.BOOKED) {
                    statusVal.setForeground(new Color(16, 185, 129)); // emerald green
                    cancelBtn.setEnabled(true);
                } else {
                    statusVal.setForeground(new Color(156, 163, 175)); // gray
                    cancelBtn.setEnabled(false);
                }
            } else {
                clearBookingDetails();
                JOptionPane.showMessageDialog(this, "No booking found with Ticket ID: " + searchTicket, "Not Found", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            parentFrame.showError("Database Error", "Failed to retrieve booking information:\n" + e.getMessage());
        }
    }

    private void processCancellation() {
        if (loadedBooking == null) return;

        int confirm = JOptionPane.showConfirmDialog(
                this, 
                "Are you sure you want to cancel the reservation for Ticket ID: " + loadedBooking.getTicketId() + "?", 
                "Confirm Cancellation", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.cancelReservation(loadedBooking.getTicketId());
                
                JOptionPane.showMessageDialog(
                        this, 
                        "Reservation for Ticket ID " + loadedBooking.getTicketId() + " has been successfully cancelled.\nSeat availability is restored.", 
                        "Cancellation Confirmed", 
                        JOptionPane.INFORMATION_MESSAGE
                );

                // Reload search details
                searchBooking();
                parentFrame.refreshAllPanels();

            } catch (InvalidBookingException | BusNotFoundException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Cancellation Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException e) {
                parentFrame.showError("Database Transaction Error", "An error occurred during booking status updates:\n" + e.getMessage());
            }
        }
    }

    private void clearBookingDetails() {
        loadedBooking = null;
        ticketIdVal.setText("—");
        passengerVal.setText("—");
        routeVal.setText("—");
        seatVal.setText("—");
        dateVal.setText("—");
        statusVal.setText("—");
        statusVal.setForeground(new Color(15, 23, 42));
        cancelBtn.setEnabled(false);
    }

    public void resetPanel() {
        searchField.setText("");
        clearBookingDetails();
    }
}
