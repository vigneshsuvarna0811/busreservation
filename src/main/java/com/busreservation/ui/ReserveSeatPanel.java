package com.busreservation.ui;

import com.busreservation.exception.InvalidBookingException;
import com.busreservation.exception.SeatNotAvailableException;
import com.busreservation.model.Booking;
import com.busreservation.model.Bus;
import com.busreservation.model.Passenger;
import com.busreservation.service.ReservationService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel to reserve a seat for a passenger on a selected bus.
 */
public class ReserveSeatPanel extends JPanel {
    private final ReservationService service;
    private final MainDashboard parentFrame;

    private JComboBox<BusWrapper> busComboBox;
    private JTextField nameField;
    private JTextField ageField;
    private JComboBox<String> genderComboBox;
    private JTextField contactField;
    private JTextField seatField;

    // Bus details display fields
    private JLabel routeLabel;
    private JLabel timingLabel;
    private JLabel seatsLabel;
    private JLabel fareLabel;

    public ReserveSeatPanel(ReservationService service, MainDashboard parentFrame) {
        this.service = service;
        this.parentFrame = parentFrame;

        setLayout(new BorderLayout(24, 24));
        setBackground(new Color(248, 250, 252)); // slate-50
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Create Panel Header
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        headerPanel.setBackground(new Color(248, 250, 252));
        
        JLabel titleLabel = new JLabel("Reserve a Seat");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(15, 23, 42)); // slate-900
        
        JLabel subtitleLabel = new JLabel("Choose a bus, enter passenger details, select an available seat, and confirm reservation");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 116, 139)); // slate-500
        
        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);
        add(headerPanel, BorderLayout.NORTH);

        // Center split panel: Form (Left) & Bus Details Preview (Right)
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(new Color(248, 250, 252));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        // LEFT: Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(24, 24, 24, 24)
        ));

        GridBagConstraints fGbc = new GridBagConstraints();
        fGbc.insets = new Insets(8, 8, 8, 8);
        fGbc.anchor = GridBagConstraints.WEST;
        fGbc.fill = GridBagConstraints.HORIZONTAL;

        // Bus Dropdown
        fGbc.gridx = 0; fGbc.gridy = 0; fGbc.weightx = 0.3;
        formPanel.add(createFormLabel("Select Bus:"), fGbc);
        
        fGbc.gridx = 1; fGbc.weightx = 0.7;
        busComboBox = new JComboBox<>();
        busComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        busComboBox.setBackground(Color.WHITE);
        busComboBox.addActionListener(e -> updateBusDetailsPreview());
        formPanel.add(busComboBox, fGbc);

        // Passenger Name
        fGbc.gridx = 0; fGbc.gridy = 1; fGbc.weightx = 0.3;
        formPanel.add(createFormLabel("Passenger Name:"), fGbc);
        
        fGbc.gridx = 1; fGbc.weightx = 0.7;
        nameField = createStyledTextField();
        formPanel.add(nameField, fGbc);

        // Passenger Age
        fGbc.gridx = 0; fGbc.gridy = 2; fGbc.weightx = 0.3;
        formPanel.add(createFormLabel("Passenger Age:"), fGbc);
        
        fGbc.gridx = 1; fGbc.weightx = 0.7;
        ageField = createStyledTextField();
        formPanel.add(ageField, fGbc);

        // Passenger Gender
        fGbc.gridx = 0; fGbc.gridy = 3; fGbc.weightx = 0.3;
        formPanel.add(createFormLabel("Gender:"), fGbc);
        
        fGbc.gridx = 1; fGbc.weightx = 0.7;
        genderComboBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        genderComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        genderComboBox.setBackground(Color.WHITE);
        formPanel.add(genderComboBox, fGbc);

        // Contact Number
        fGbc.gridx = 0; fGbc.gridy = 4; fGbc.weightx = 0.3;
        formPanel.add(createFormLabel("Contact Number:"), fGbc);
        
        fGbc.gridx = 1; fGbc.weightx = 0.7;
        contactField = createStyledTextField();
        formPanel.add(contactField, fGbc);

        // Seat Number
        fGbc.gridx = 0; fGbc.gridy = 5; fGbc.weightx = 0.3;
        formPanel.add(createFormLabel("Seat Number:"), fGbc);
        
        fGbc.gridx = 1; fGbc.weightx = 0.7;
        seatField = createStyledTextField();
        formPanel.add(seatField, fGbc);

        // Submit Button
        fGbc.gridx = 1; fGbc.gridy = 6; fGbc.weightx = 0.7;
        fGbc.anchor = GridBagConstraints.EAST;
        fGbc.fill = GridBagConstraints.NONE;
        JButton confirmBtn = createStyledButton("Confirm Booking");
        confirmBtn.addActionListener(e -> processBooking());
        formPanel.add(confirmBtn, fGbc);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.6;
        contentPanel.add(formPanel, gbc);

        // RIGHT: Bus Details Preview Card
        JPanel previewCard = new JPanel(new GridBagLayout());
        previewCard.setBackground(new Color(15, 23, 42)); // dark slate/navy slate-900
        previewCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(30, 41, 59), 1),
                BorderFactory.createEmptyBorder(24, 24, 24, 24)
        ));

        GridBagConstraints pGbc = new GridBagConstraints();
        pGbc.insets = new Insets(10, 8, 10, 8);
        pGbc.anchor = GridBagConstraints.WEST;
        pGbc.fill = GridBagConstraints.HORIZONTAL;
        pGbc.weightx = 1.0;

        JLabel previewTitle = new JLabel("Bus Details Summary");
        previewTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        previewTitle.setForeground(Color.WHITE);
        pGbc.gridx = 0; pGbc.gridy = 0; pGbc.gridwidth = 2;
        previewCard.add(previewTitle, pGbc);

        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(51, 65, 85));
        pGbc.gridy = 1;
        previewCard.add(separator, pGbc);

        pGbc.gridwidth = 1;
        
        pGbc.gridy = 2; pGbc.gridx = 0;
        previewCard.add(createPreviewHeaderLabel("Route:"), pGbc);
        routeLabel = createPreviewValueLabel("N/A");
        pGbc.gridx = 1;
        previewCard.add(routeLabel, pGbc);

        pGbc.gridy = 3; pGbc.gridx = 0;
        previewCard.add(createPreviewHeaderLabel("Timing:"), pGbc);
        timingLabel = createPreviewValueLabel("N/A");
        pGbc.gridx = 1;
        previewCard.add(timingLabel, pGbc);

        pGbc.gridy = 4; pGbc.gridx = 0;
        previewCard.add(createPreviewHeaderLabel("Available Seats:"), pGbc);
        seatsLabel = createPreviewValueLabel("N/A");
        pGbc.gridx = 1;
        previewCard.add(seatsLabel, pGbc);

        pGbc.gridy = 5; pGbc.gridx = 0;
        previewCard.add(createPreviewHeaderLabel("Fare per Seat:"), pGbc);
        fareLabel = createPreviewValueLabel("N/A");
        pGbc.gridx = 1;
        previewCard.add(fareLabel, pGbc);

        // Add a nice visual placeholder
        pGbc.gridy = 6; pGbc.gridx = 0; pGbc.gridwidth = 2; pGbc.weighty = 1.0;
        pGbc.fill = GridBagConstraints.BOTH;
        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        previewCard.add(spacer, pGbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.4;
        gbc.insets = new Insets(0, 20, 0, 0);
        contentPanel.add(previewCard, gbc);

        add(contentPanel, BorderLayout.CENTER);

        loadBusesIntoComboBox();
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(new Color(71, 85, 105)); // slate-600
        return label;
    }

    private JTextField createStyledTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setPreferredSize(new Dimension(200, 36));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        return tf;
    }

    private JLabel createPreviewHeaderLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(148, 163, 184)); // slate-400
        return label;
    }

    private JLabel createPreviewValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(Color.WHITE);
        return label;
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
        button.setPreferredSize(new Dimension(160, 42));
        return button;
    }

    public void loadBusesIntoComboBox() {
        busComboBox.removeAllItems();
        try {
            List<Bus> buses = service.getAllBuses();
            for (Bus bus : buses) {
                busComboBox.addItem(new BusWrapper(bus));
            }
        } catch (SQLException e) {
            parentFrame.showError("Database Error", "Failed to retrieve buses:\n" + e.getMessage());
        }
        updateBusDetailsPreview();
    }

    private void updateBusDetailsPreview() {
        BusWrapper wrapper = (BusWrapper) busComboBox.getSelectedItem();
        if (wrapper != null) {
            Bus bus = wrapper.getBus();
            routeLabel.setText(bus.getSource() + " \u2192 " + bus.getDestination());
            timingLabel.setText(bus.getDepartureTime() + " - " + bus.getArrivalTime());
            
            if (bus.getAvailableSeats() == 0) {
                seatsLabel.setText("SOLD OUT");
                seatsLabel.setForeground(new Color(239, 68, 68));
            } else {
                seatsLabel.setText(bus.getAvailableSeats() + " / " + bus.getTotalSeats() + " seats available");
                seatsLabel.setForeground(new Color(52, 211, 153)); // emerald-400
            }
            fareLabel.setText("$" + String.format("%.2f", bus.getFarePerSeat()));
        } else {
            routeLabel.setText("N/A");
            timingLabel.setText("N/A");
            seatsLabel.setText("N/A");
            seatsLabel.setForeground(Color.WHITE);
            fareLabel.setText("N/A");
        }
    }

    private void processBooking() {
        BusWrapper wrapper = (BusWrapper) busComboBox.getSelectedItem();
        if (wrapper == null) {
            JOptionPane.showMessageDialog(this, "Please select a bus.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Bus bus = wrapper.getBus();

        String name = nameField.getText().trim();
        String ageStr = ageField.getText().trim();
        String gender = (String) genderComboBox.getSelectedItem();
        String contact = contactField.getText().trim();
        String seatStr = seatField.getText().trim();

        // UI-level validations
        if (name.isEmpty() || ageStr.isEmpty() || contact.isEmpty() || seatStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All passenger details and seat number must be filled.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
            if (age <= 0 || age > 120) {
                JOptionPane.showMessageDialog(this, "Please enter a valid age between 1 and 120.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Age must be a valid integer number.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int seatNumber;
        try {
            seatNumber = Integer.parseInt(seatStr);
            if (seatNumber <= 0 || seatNumber > bus.getTotalSeats()) {
                JOptionPane.showMessageDialog(this, "Seat number must be between 1 and " + bus.getTotalSeats() + ".", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Seat number must be a valid integer number.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Call Service
        try {
            Passenger passenger = new Passenger(name, age, gender, contact, seatNumber);
            Booking booking = service.reserveSeat(bus, passenger);

            // Success Confirmation Dialog
            showBookingConfirmationDialog(booking);

            // Clear input fields
            nameField.setText("");
            ageField.setText("");
            contactField.setText("");
            seatField.setText("");

            // Reload data in other panels and dropdown
            loadBusesIntoComboBox();
            parentFrame.refreshAllPanels();

        } catch (SeatNotAvailableException | InvalidBookingException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Reservation Failed", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            parentFrame.showError("Database Transaction Error", "An error occurred during booking insertion:\n" + e.getMessage());
        }
    }

    private void showBookingConfirmationDialog(Booking booking) {
        Passenger p = booking.getPassenger();
        Bus b = booking.getBus();
        
        JPanel messagePanel = new JPanel(new GridLayout(0, 1, 6, 6));
        messagePanel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel successHeader = new JLabel("Ticket Issued Successfully!");
        successHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        successHeader.setForeground(new Color(16, 185, 129));
        messagePanel.add(successHeader);
        messagePanel.add(new JSeparator());

        messagePanel.add(new JLabel("Ticket ID: " + booking.getTicketId()));
        messagePanel.add(new JLabel("Passenger: " + p.getName() + " (" + p.getAge() + " yrs, " + p.getGender() + ")"));
        messagePanel.add(new JLabel("Contact: " + p.getContactNumber()));
        messagePanel.add(new JLabel("Bus Code: " + b.getBusNumber()));
        messagePanel.add(new JLabel("Route: " + b.getSource() + " -> " + b.getDestination()));
        messagePanel.add(new JLabel("Seat Number: " + p.getSeatNumber()));
        messagePanel.add(new JLabel("Fare Paid: $" + String.format("%.2f", b.getFarePerSeat())));
        messagePanel.add(new JLabel("Booking Date: " + booking.getBookingDate()));

        JOptionPane.showMessageDialog(this, messagePanel, "Reservation Confirmed", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Private inner class wrapping a Bus object to format its display inside the JComboBox.
     */
    private static class BusWrapper {
        private final Bus bus;

        public BusWrapper(Bus bus) {
            this.bus = bus;
        }

        public Bus getBus() {
            return bus;
        }

        @Override
        public String toString() {
            return bus.getBusNumber() + " (" + bus.getSource() + " \u2192 " + bus.getDestination() + ")";
        }
    }
}
