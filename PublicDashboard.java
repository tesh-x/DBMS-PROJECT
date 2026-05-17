import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

public class PublicDashboard extends JFrame {
    private String area;


    // Modern color scheme
    private final Color background = new Color(240, 242, 247);
    private final Color cardBg = new Color(255, 255, 255);
    private final Color primary = new Color(52, 152, 219);
    private final Color secondary = new Color(41, 128, 185);
    private final Color success = new Color(46, 204, 113);
    private final Color warning = new Color(241, 196, 15);
    private final Color danger = new Color(231, 76, 60);
    private final Color textDark = new Color(44, 62, 80);
    private final Color textLight = new Color(127, 140, 141);

    // Modern fonts
    private final Font titleFont = new Font("Segoe UI", Font.BOLD, 24);
    private final Font headerFont = new Font("Segoe UI", Font.BOLD, 18);
    private final Font buttonFont = new Font("Segoe UI", Font.BOLD, 14);
    private final Font statusFont = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font dialogFont = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font dialogTitleFont = new Font("Segoe UI", Font.BOLD, 16);
    private final Font tableFont = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font tableHeaderFont = new Font("Segoe UI", Font.BOLD, 14);

    // Table for status display
    private JTable statusTable;
    private DefaultTableModel tableModel;

    public PublicDashboard(String area) {
        this.area = area;

        setTitle("PowerUp Tracker - Public Dashboard");
        setSize(900, 700); // Increased height to accommodate the table better
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        getContentPane().setBackground(background);
        setLayout(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(primary);
        headerPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        headerPanel.setLayout(new BorderLayout());

        JPanel headerContent = new JPanel();
        headerContent.setBackground(primary);
        headerContent.setLayout(new BoxLayout(headerContent, BoxLayout.Y_AXIS));

        JLabel headerTitle = new JLabel("Power Status Dashboard");
        headerTitle.setFont(titleFont);
        headerTitle.setForeground(Color.WHITE);
        headerTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel areaLabel = new JLabel("Area: " + area.toUpperCase());
        areaLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        areaLabel.setForeground(new Color(236, 240, 241));
        areaLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerContent.add(Box.createVerticalStrut(8));
        headerContent.add(headerTitle);
        headerContent.add(Box.createVerticalStrut(5));
        headerContent.add(areaLabel);

        headerPanel.add(headerContent, BorderLayout.CENTER);

        // Main content panel
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(background);
        mainPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        mainPanel.setLayout(new BorderLayout(0, 25)); // Increased vertical gap

        // Status card panel with table
        JPanel statusCardPanel = new JPanel();
        statusCardPanel.setBackground(cardBg);
        statusCardPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 221, 225), 1),
                new EmptyBorder(25, 25, 25, 25)
        ));
        statusCardPanel.setLayout(new BorderLayout(0, 15)); // Vertical gap for header and table

        // Status header
        JPanel statusHeaderPanel = new JPanel();
        statusHeaderPanel.setBackground(cardBg);
        statusHeaderPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

        // Retaining original emojis as per provided snippet in this completion request
        JLabel statusHeaderLabel = new JLabel("📊 Current Power Status");
        statusHeaderLabel.setFont(headerFont);
        statusHeaderLabel.setForeground(textDark);
        statusHeaderPanel.add(statusHeaderLabel);

        // Create status table
        createStatusTable();

        JScrollPane scrollPane = new JScrollPane(statusTable);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 221, 225), 1),
                BorderFactory.createEmptyBorder()
        ));
        scrollPane.setBackground(cardBg);
        scrollPane.getViewport().setBackground(cardBg);
        scrollPane.setPreferredSize(new Dimension(820, 250)); // Adjusted preferred size for table display

        statusCardPanel.add(statusHeaderPanel, BorderLayout.NORTH);
        statusCardPanel.add(scrollPane, BorderLayout.CENTER); // Changed to CENTER as it's the main content now

        // Action buttons panel
        JPanel actionPanel = new JPanel();
        actionPanel.setBackground(background);
        actionPanel.setLayout(new GridLayout(2, 2, 20, 15)); // Gap between buttons

        // Create modern buttons (retaining original emojis from provided snippet)
        JButton refreshBtn = createModernActionButton(" Refresh Status", success, Color.WHITE, buttonFont);
        JButton reportBtn = createModernActionButton("Report Outage", warning, Color.WHITE, buttonFont);
        JButton complaintBtn = createModernActionButton("Submit Complaint", secondary, Color.WHITE, buttonFont);
        JButton exitBtn = createModernActionButton("Exit Dashboard", danger, Color.WHITE, buttonFont);

        // Button actions with modern dialogs
        refreshBtn.addActionListener(e -> {
            refreshBtn.setText("Refreshing...");
            refreshBtn.setEnabled(false);
            SwingUtilities.invokeLater(() -> {
                try {
                    showStatus();
                    showModernMessageDialog("Status Updated",
                            "Power status information has been refreshed successfully!", success);
                } catch (Exception ex) {
                    showModernMessageDialog("Refresh Error",
                            "Unable to refresh status: " + ex.getMessage(), danger);
                } finally {
                    refreshBtn.setText("Refresh Status");
                    refreshBtn.setEnabled(true);
                }
            });
        });

        reportBtn.addActionListener(e -> {
            if (showModernConfirmDialog("Confirm Outage Report",
                    "Are you sure you want to report a power outage for " + area.toUpperCase() + "?\n\n" +
                            "This will immediately notify our technical team.", warning)) {
                execute("ReportOutage", area);
                // Refresh status after reporting
                showStatus();
            }
        });

        complaintBtn.addActionListener(e -> {
            String complaint = showModernInputDialog("Submit Complaint",
                    "Please describe your complaint or feedback in detail:");
            if (complaint != null && !complaint.trim().isEmpty()) {
                // Fixed: Pass area as the username parameter for the complaint as per typical public user flow
                execute("SubmitComplaint", area, area, complaint);
            } else if (complaint != null) {
                showModernMessageDialog("Empty Complaint",
                        "Please enter a complaint before submitting.", warning);
            }
        });

        exitBtn.addActionListener(e -> {
            if (showModernConfirmDialog("Exit Confirmation",
                    "Are you sure you want to exit the dashboard?", danger)) {
                dispose();
                new LoginMenu().setVisible(true); // Ensure LoginMenu is visible
            }
        });

        actionPanel.add(refreshBtn);
        actionPanel.add(reportBtn);
        actionPanel.add(complaintBtn);
        actionPanel.add(exitBtn);

        // Add components to main panel
        mainPanel.add(statusCardPanel, BorderLayout.CENTER);
        mainPanel.add(actionPanel, BorderLayout.SOUTH);

        // Footer panel
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(new Color(52, 73, 94));
        footerPanel.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel footerLabel = new JLabel("PowerUp Tracker | Real-time Power Management System", SwingConstants.CENTER);
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footerLabel.setForeground(new Color(189, 195, 199));
        footerPanel.add(footerLabel);

        // Add all panels to frame
        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);

        // Initial status load
        showStatus();
        setVisible(true);
    }

    private void createStatusTable() {
        // Create table model with columns (retaining original emojis from provided snippet)
        String[] columnNames = {" Property", "Information", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };

        statusTable = new JTable(tableModel);
        statusTable.setFont(tableFont);
        statusTable.setRowHeight(40); // Increased row height for better readability
        statusTable.setShowGrid(true);
        statusTable.setGridColor(new Color(230, 230, 230));
        statusTable.setBackground(cardBg);
        statusTable.setSelectionBackground(new Color(52, 152, 219, 50));
        statusTable.setSelectionForeground(textDark);
        statusTable.setIntercellSpacing(new Dimension(1, 1)); // Fine-tune spacing

        // Style the table header
        statusTable.getTableHeader().setFont(tableHeaderFont);
        statusTable.getTableHeader().setBackground(new Color(248, 249, 250));
        statusTable.getTableHeader().setForeground(textDark);
        statusTable.getTableHeader().setBorder(new LineBorder(new Color(220, 221, 225), 1));
        statusTable.getTableHeader().setPreferredSize(new Dimension(0, 45)); // Increased header height

        // Set column widths
        TableColumn propertyColumn = statusTable.getColumnModel().getColumn(0);
        TableColumn valueColumn = statusTable.getColumnModel().getColumn(1);
        TableColumn statusColumn = statusTable.getColumnModel().getColumn(2);

        propertyColumn.setPreferredWidth(180);
        valueColumn.setPreferredWidth(350);
        statusColumn.setPreferredWidth(130);

        // Custom cell renderer for status icons and colors
        statusTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {

                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setFont(tableFont); // Ensure font is set

                // Set alternating row colors
                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(cardBg);
                    } else {
                        c.setBackground(new Color(248, 249, 250));
                    }
                }

                // Color coding for status column (retaining original emojis from provided snippet)
                if (column == 2 && value != null) {
                    String status = value.toString().toLowerCase();
                    if (status.contains("online") || status.contains("operational") || status.contains("✅")) {
                        setForeground(success);
                        setFont(new Font("Segoe UI", Font.BOLD, 12)); // Bold for emphasis
                    } else if (status.contains("offline") || status.contains("outage") || status.contains("❌")) {
                        setForeground(danger);
                        setFont(new Font("Segoe UI", Font.BOLD, 12));
                    } else if (status.contains("maintenance") || status.contains("partial") || status.contains("⚠️")) {
                        setForeground(warning);
                        setFont(new Font("Segoe UI", Font.BOLD, 12));
                    } else {
                        setForeground(textDark);
                    }
                } else {
                    setForeground(textDark); // Default text color for other columns
                }

                setBorder(new EmptyBorder(10, 15, 10, 15)); // Consistent cell padding
                return c;
            }
        });
    }

    private JButton createModernActionButton(String text, Color bgColor, Color textColor, Font font) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(textColor);
        button.setFont(font);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(15, 20, 15, 20));
        button.setPreferredSize(new Dimension(200, 60)); // Increased button height

        // Add hover effect
        Color originalBg = bgColor;
        Color hoverBg = bgColor.darker();

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverBg);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(originalBg);
            }
        });

        return button;
    }

    // Modern custom dialogs (keeping existing implementations but with improvements)
    private boolean showModernConfirmDialog(String title, String message, Color themeColor) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(480, 220); // Adjusted size
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(cardBg);
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
        mainPanel.setLayout(new BorderLayout(15, 15));

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(cardBg);
        headerPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

        // Retaining original emojis as per provided snippet in this completion request
        JLabel titleLabel = new JLabel( title); // Added warning icon
        titleLabel.setFont(dialogTitleFont);
        titleLabel.setForeground(textDark);
        titleLabel.setBorder(new EmptyBorder(0, 10, 0, 0));

        headerPanel.add(titleLabel);

        JLabel messageLabel = new JLabel("<html><div style='width: 380px;'>" + message + "</div></html>"); // Adjusted width
        messageLabel.setFont(dialogFont);
        messageLabel.setForeground(textLight);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(cardBg);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));

        final boolean[] result = {false};

        // Retaining original emojis as per provided snippet in this completion request
        JButton yesButton = createModernDialogButton("✓ Yes", themeColor, Color.WHITE);
        JButton noButton = createModernDialogButton("✗ No", new Color(108, 117, 125), Color.WHITE);

        yesButton.addActionListener(e -> {
            result[0] = true;
            dialog.dispose();
        });

        noButton.addActionListener(e -> {
            result[0] = false;
            dialog.dispose();
        });

        buttonPanel.add(noButton);
        buttonPanel.add(yesButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(messageLabel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);

        return result[0];
    }

    private String showModernInputDialog(String title, String message) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(520, 380); // Adjusted size
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(cardBg);
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
        mainPanel.setLayout(new BorderLayout(15, 15));

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(cardBg);
        headerPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

        // Retaining original emojis as per provided snippet in this completion request
        JLabel titleLabel = new JLabel( title); // Added complaint icon
        titleLabel.setFont(dialogTitleFont);
        titleLabel.setForeground(textDark);
        titleLabel.setBorder(new EmptyBorder(0, 10, 0, 0));

        headerPanel.add(titleLabel);

        JPanel contentPanel = new JPanel();
        contentPanel.setBackground(cardBg);
        contentPanel.setLayout(new BorderLayout(0, 15));

        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(dialogFont);
        messageLabel.setForeground(textLight);

        JTextArea textArea = new JTextArea(6, 40);
        textArea.setFont(dialogFont);
        textArea.setBackground(new Color(248, 249, 250));
        textArea.setForeground(textDark);
        textArea.setBorder(new EmptyBorder(15, 15, 15, 15));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setText(""); // Ensure it starts empty
        // Custom placeholder text (requires JTextComponent with setPlaceholderText, not standard Swing)
        // For standard Swing, you'd typically implement a custom painting for placeholder
        // For simplicity, we'll ensure it's empty, and the message guides the user.
        // For a true placeholder, a custom component or a library would be needed.

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 221, 225), 1),
                BorderFactory.createEmptyBorder()
        ));

        contentPanel.add(messageLabel, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(cardBg);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));

        final String[] result = {null};

        // Retaining original emojis as per provided snippet in this completion request
        JButton submitButton = createModernDialogButton(" Submit", primary, Color.WHITE);
        JButton cancelButton = createModernDialogButton(" Cancel", new Color(108, 117, 125), Color.WHITE);

        submitButton.addActionListener(e -> {
            String text = textArea.getText().trim();
            if (!text.isEmpty()) {
                result[0] = text;
                dialog.dispose();
            } else {
                showModernMessageDialog("Empty Input", "Please enter your complaint before submitting.", warning);
            }
        });

        cancelButton.addActionListener(e -> {
            result[0] = null;
            dialog.dispose();
        });

        buttonPanel.add(cancelButton);
        buttonPanel.add(submitButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        textArea.requestFocus(); // Set focus to text area
        dialog.setVisible(true);

        return result[0];
    }

    private void showModernMessageDialog(String title, String message, Color themeColor) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(420, 200); // Adjusted size
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(cardBg);
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
        mainPanel.setLayout(new BorderLayout(15, 15));

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(cardBg);
        headerPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

        // Dynamic icon based on themeColor (retaining original emojis from provided snippet)
        String icon = themeColor.equals(success) ? "✅" :
                themeColor.equals(danger) ? "❌" :
                        themeColor.equals(warning) ? "⚠️" : "ℹ️";

        JLabel titleLabel = new JLabel(icon + " " + title);
        titleLabel.setFont(dialogTitleFont);
        titleLabel.setForeground(textDark);
        titleLabel.setBorder(new EmptyBorder(0, 10, 0, 0));

        headerPanel.add(titleLabel);

        JLabel messageLabel = new JLabel("<html><div style='width: 320px;'>" + message + "</div></html>"); // Adjusted width
        messageLabel.setFont(dialogFont);
        messageLabel.setForeground(textLight);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(cardBg);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 0));

        // Retaining original emojis as per provided snippet in this completion request
        JButton okButton = createModernDialogButton("✓ OK", themeColor, Color.WHITE);
        okButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(okButton);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(messageLabel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private JButton createModernDialogButton(String text, Color bgColor, Color textColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(textColor);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        button.setPreferredSize(new Dimension(90, 35)); // Adjusted size

        Color originalBg = bgColor;
        Color hoverBg = bgColor.darker();

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverBg);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(originalBg);
            }
        });

        return button;
    }

    // FIXED STATUS DISPLAY METHOD
    private void showStatus() {
        // Clear existing data
        tableModel.setRowCount(0);

        try (Connection con = DBConnection.getConnection()) {
            // Use the correct stored procedure that returns PowerStatus and ExpectedRestorationTime
            // Assuming GetAreaInfo returns: AreaID, AreaName, PowerStatus, ExpectedRestorationTime
            CallableStatement cs = con.prepareCall("{call GetAreaInfo(?)}");
            cs.setString(1, area);
            ResultSet rs = cs.executeQuery();

            if (rs.next()) {
                String powerStatus = rs.getString("PowerStatus");  // Using column name
                Timestamp restorationTime = rs.getTimestamp("ExpectedRestorationTime"); // Using column name

                // Convert status to user-friendly format
                String statusDisplay = getPowerStatusDisplay(powerStatus);
                String statusIcon = getPowerStatusIcon(powerStatus);
                String statusMessage = getStatusMessage(powerStatus);
                String restorationDisplay = getRestorationTimeDisplay(restorationTime); // Call new method

                // Add professional rows to table (retaining original emojis from provided snippet)
                tableModel.addRow(new Object[]{"Service Area", area.toUpperCase(), " Active"});
                tableModel.addRow(new Object[]{" Power Status", statusIcon + " " + statusDisplay,
                        getStatusColorString(powerStatus)}); // Use getStatusColorString
                tableModel.addRow(new Object[]{"System Health", statusMessage,
                        getStatusColorString(powerStatus)}); // Use getStatusColorString

                if (powerStatus != null && powerStatus.equalsIgnoreCase("Off")) {
                    tableModel.addRow(new Object[]{"Expected Restoration", restorationDisplay,
                            restorationTime != null ? " Scheduled" : "Pending"});
                    tableModel.addRow(new Object[]{" Support Action", "Technical team notified", " In Progress"});
                } else {
                    tableModel.addRow(new Object[]{" Service Quality", "Full service available", "Excellent"});
                    tableModel.addRow(new Object[]{" Grid Stability", "Normal operations", "Stable"});
                }

                // Add timestamp
                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy - hh:mm:ss a");
                String timestamp = sdf.format(new Date());
                tableModel.addRow(new Object[]{" Last Updated", timestamp, "Live"});

                // Add service level information
                addServiceLevelInfo(powerStatus);

            } else {
                // Professional error display (retaining original emojis from provided snippet)
                tableModel.addRow(new Object[]{" Service Area", area.toUpperCase(), " Recognized"});
                tableModel.addRow(new Object[]{" Issue Details", "Area not found in system database", "Error"});
                tableModel.addRow(new Object[]{" Data Status", "No information available", " No Data"});
                tableModel.addRow(new Object[]{" Next Steps", "Contact customer service: 115", "Available"});
                tableModel.addRow(new Object[]{" Reported At", new SimpleDateFormat("MMM dd, yyyy - hh:mm:ss a").format(new Date()), "—"});
            }
        } catch (Exception e) {
            // Professional connection error display (retaining original emojis from provided snippet)
            tableModel.addRow(new Object[]{"Service Area", area.toUpperCase(), "Recognized"});
            tableModel.addRow(new Object[]{"Connection Status", "Database connection failed", " Offline"});
            tableModel.addRow(new Object[]{"Error Type", "System connectivity issue", "Critical"});
            tableModel.addRow(new Object[]{"Error Details", e.getMessage() != null ? e.getMessage() : "Unknown system error", " Technical"});
            tableModel.addRow(new Object[]{" Recommended Action", "Refresh in a few moments", "Retry"});
            tableModel.addRow(new Object[]{" Error Time", new SimpleDateFormat("MMM dd, yyyy - hh:mm:ss a").format(new Date()), "—"});
        }
    }

    private void addServiceLevelInfo(String powerStatus) {
        if (powerStatus == null) return;

        switch (powerStatus.trim().toLowerCase()) {
            case "on":
                tableModel.addRow(new Object[]{" Service Level", "Premium - 24/7 Available", "Active"});
                tableModel.addRow(new Object[]{" Uptime Status", "99.9% availability maintained", " Excellent"});
                break;
            case "off":
                tableModel.addRow(new Object[]{" Service Level", "Interrupted - Restoration in progress", " Affected"});
                tableModel.addRow(new Object[]{" Technician Status", "Field team dispatched", " Responding"});
                break;
            case "maintenance":
                tableModel.addRow(new Object[]{"Service Level", "Scheduled maintenance window", "Planned"});
                tableModel.addRow(new Object[]{"Maintenance Window", "As per published schedule", " Scheduled"});
                break;
            case "partial":
                tableModel.addRow(new Object[]{" Service Level", "Limited service - Some areas affected", " Partial"});
                tableModel.addRow(new Object[]{" Recovery Status", "Load balancing in progress", " Optimizing"});
                break;
        }
    }

    private String getPowerStatusDisplay(String powerStatus) {
        if (powerStatus == null) return "UNKNOWN STATUS";

        // Handle different status codes/values
        switch (powerStatus.trim().toLowerCase()) {
            case "on":
                return "FULLY OPERATIONAL";
            case "off":
                return "SERVICE INTERRUPTED";
            case "maintenance":
                return "SCHEDULED MAINTENANCE";
            case "partial":
                return "LIMITED SERVICE";
            default:
                return powerStatus.toUpperCase();
        }
    }

    private String getPowerStatusIcon(String powerStatus) {
        if (powerStatus == null) return "❓";

        switch (powerStatus.trim().toLowerCase()) {
            case "on":
                return "🟢";
            case "off":
                return "🔴";
            case "maintenance":
                return "🟡";
            case "partial":
                return "🟠";
            default:
                return "❓";
        }
    }

    // Changed method name to avoid conflict and return String
    private String getStatusColorString(String powerStatus) {
        if (powerStatus == null) return "❓ Unknown";

        switch (powerStatus.trim().toLowerCase()) {
            case "on":
                return "Online";
            case "off":
                return " Offline";
            case "maintenance":
                return " Maintenance";
            case "partial":
                return " Partial";
            default:
                return " Unknown";
        }
    }

    // New helper method to format restoration time
    private String getRestorationTimeDisplay(Timestamp restorationTime) {
        if (restorationTime == null) {
            return "No current expected restoration time";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy - hh:mm a");
        return sdf.format(restorationTime);
    }

    private String getStatusMessage(String powerStatus) {
        if (powerStatus == null) return "Status information unavailable";

        switch (powerStatus.trim().toLowerCase()) {
            case "on":
                return "All systems operational";
            case "off":
                return "Power outage in progress";
            case "maintenance":
                return "Scheduled maintenance in progress";
            case "partial":
                return "Some areas may be affected";
            default:
                return "Please contact support for details";
        }
    }

    private void execute(String proc, String... params) {
        try (Connection con = DBConnection.getConnection()) {
            String query = "{call " + proc + "(" + "?,".repeat(params.length).replaceAll(",$", "") + ")}";
            CallableStatement cs = con.prepareCall(query);
            for (int i = 0; i < params.length; i++) cs.setString(i + 1, params[i]);
            cs.execute();

            // Success message with modern dialog
            if (proc.equals("ReportOutage")) {
                showModernMessageDialog("Outage Reported",
                        "Outage report has been submitted successfully! Our technical team will be notified immediately.",
                        success);
            } else if (proc.equals("SubmitComplaint")) {
                showModernMessageDialog("Complaint Submitted",
                        "Your complaint has been submitted successfully! We will review it and get back to you soon.",
                        success);
            } else {
                showModernMessageDialog("Success",
                        proc + " executed successfully.",
                        success);
            }
        } catch (Exception ex) {
            showModernMessageDialog("System Error",
                    "Error executing " + proc + ": " + ex.getMessage(),
                    danger);
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PublicDashboard("area").setVisible(true));
    }
}