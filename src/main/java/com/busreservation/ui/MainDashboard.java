package com.busreservation.ui;

import com.busreservation.service.ReservationService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;

/**
 * Main application window providing a sidebar navigation and dashboard content switching.
 */
public class MainDashboard extends JFrame {
    private final ReservationService service;
    
    private CardLayout cardLayout;
    private JPanel cardPanel;
    
    private final Map<String, JButton> navButtons = new HashMap<>();
    private String activeScreen = "VIEW_BUSES";

    // Panels
    private ViewBusesPanel viewBusesPanel;
    private ReserveSeatPanel reserveSeatPanel;
    private CancelReservationPanel cancelReservationPanel;
    private BookingDetailsPanel bookingDetailsPanel;

    // Modern Colors
    private static final Color SIDEBAR_BG = new Color(15, 23, 42); // slate-900 (Dark Slate)
    private static final Color SIDEBAR_HOVER = new Color(30, 41, 59); // slate-800
    private static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235); // blue-600
    private static final Color TEXT_INACTIVE = new Color(148, 163, 184); // slate-400
    private static final Color TEXT_ACTIVE = Color.WHITE;

    public MainDashboard(ReservationService service) {
        this.service = service;

        setTitle("Bus Ticket Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(950, 600));
        setLocationRelativeTo(null); // Center on screen

        // Set modern Look and Feel (System default or FlatLaf if available)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Set window icon if available, otherwise default
        setLayout(new BorderLayout());

        // Create Sidebar Layout
        JPanel sidebarPanel = createSidebar();
        add(sidebarPanel, BorderLayout.WEST);

        // Create Card Panel (Main Content Container)
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setBackground(new Color(248, 250, 252));

        // Initialize panels
        viewBusesPanel = new ViewBusesPanel(service, this);
        reserveSeatPanel = new ReserveSeatPanel(service, this);
        cancelReservationPanel = new CancelReservationPanel(service, this);
        bookingDetailsPanel = new BookingDetailsPanel(service, this);

        // Add to card panel
        cardPanel.add(viewBusesPanel, "VIEW_BUSES");
        cardPanel.add(reserveSeatPanel, "RESERVE_SEAT");
        cardPanel.add(cancelReservationPanel, "CANCEL_RESERVATION");
        cardPanel.add(bookingDetailsPanel, "BOOKING_DETAILS");

        add(cardPanel, BorderLayout.CENTER);

        // Set default active button state
        updateNavSelection("VIEW_BUSES");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(240, getHeight()));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(30, 41, 59)));

        // Sidebar Header
        JPanel brandingPanel = new JPanel(new GridBagLayout());
        brandingPanel.setBackground(SIDEBAR_BG);
        brandingPanel.setMaximumSize(new Dimension(240, 90));
        brandingPanel.setPreferredSize(new Dimension(240, 90));

        JLabel brandTitle = new JLabel("TRANSIT PRO");
        brandTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        brandTitle.setForeground(Color.WHITE);
        
        JLabel brandSubtitle = new JLabel("Bus Reservation System");
        brandSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        brandSubtitle.setForeground(TEXT_INACTIVE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 20, 2, 20);
        brandingPanel.add(brandTitle, gbc);
        gbc.gridy = 1;
        brandingPanel.add(brandSubtitle, gbc);

        sidebar.add(brandingPanel);
        sidebar.add(Box.createVerticalStrut(15));

        // Nav Buttons
        addNavButton(sidebar, "View Buses", "VIEW_BUSES");
        addNavButton(sidebar, "Reserve Seat", "RESERVE_SEAT");
        addNavButton(sidebar, "Cancel Booking", "CANCEL_RESERVATION");
        addNavButton(sidebar, "Search Records", "BOOKING_DETAILS");

        sidebar.add(Box.createVerticalGlue());

        // Exit Button at Bottom
        JButton exitBtn = new JButton("Exit Application") {
            @Override
            protected void paintComponent(Graphics g) {
                if (getModel().isPressed()) {
                    g.setColor(new Color(220, 38, 38)); // dark red
                } else if (getModel().isRollover()) {
                    g.setColor(new Color(239, 68, 68)); // red-500
                } else {
                    g.setColor(new Color(30, 41, 59)); // slate-800
                }
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        exitBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        exitBtn.setForeground(Color.WHITE);
        exitBtn.setFocusPainted(false);
        exitBtn.setBorderPainted(false);
        exitBtn.setContentAreaFilled(false);
        exitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        exitBtn.setMaximumSize(new Dimension(200, 40));
        exitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this, 
                    "Are you sure you want to exit the application?", 
                    "Exit Confirmation", 
                    JOptionPane.YES_NO_OPTION, 
                    JOptionPane.QUESTION_MESSAGE
            );
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        sidebar.add(exitBtn);
        sidebar.add(Box.createVerticalStrut(25));

        return sidebar;
    }

    private void addNavButton(JPanel sidebar, String labelText, String screenName) {
        JButton button = new JButton(labelText) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (screenName.equals(activeScreen)) {
                    g2.setColor(SIDEBAR_ACTIVE);
                    g2.fillRoundRect(8, 0, getWidth() - 16, getHeight(), 8, 8);
                } else if (getModel().isRollover()) {
                    g2.setColor(SIDEBAR_HOVER);
                    g2.fillRoundRect(8, 0, getWidth() - 16, getHeight(), 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(TEXT_INACTIVE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(240, 46));
        button.setPreferredSize(new Dimension(240, 46));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!screenName.equals(activeScreen)) {
                    button.setForeground(TEXT_ACTIVE);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!screenName.equals(activeScreen)) {
                    button.setForeground(TEXT_INACTIVE);
                }
            }
        });

        button.addActionListener(e -> {
            activeScreen = screenName;
            cardLayout.show(cardPanel, screenName);
            updateNavSelection(screenName);
            
            // Perform panel-specific refresh operations on navigate
            if ("VIEW_BUSES".equals(screenName)) {
                viewBusesPanel.loadBusData();
            } else if ("RESERVE_SEAT".equals(screenName)) {
                reserveSeatPanel.loadBusesIntoComboBox();
            } else if ("CANCEL_RESERVATION".equals(screenName)) {
                cancelReservationPanel.resetPanel();
            } else if ("BOOKING_DETAILS".equals(screenName)) {
                bookingDetailsPanel.resetPanel();
            }
        });

        navButtons.put(screenName, button);
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(6));
    }

    private void updateNavSelection(String activeScreenName) {
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton btn = entry.getValue();
            if (entry.getKey().equals(activeScreenName)) {
                btn.setForeground(TEXT_ACTIVE);
            } else {
                btn.setForeground(TEXT_INACTIVE);
            }
        }
        repaint();
    }

    /**
     * Helper to show errors using a formatted dialog.
     */
    public void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Refreshes data across all screens when underlying data changes.
     */
    public void refreshAllPanels() {
        viewBusesPanel.loadBusData();
        reserveSeatPanel.loadBusesIntoComboBox();
    }
}
