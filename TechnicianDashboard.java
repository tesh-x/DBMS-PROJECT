import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class TechnicianDashboard extends JFrame {
    // Modern color scheme (matching PublicDashboard)
    private final Color background = new Color(240, 242, 247);
    private final Color cardBg = new Color(255, 255, 255);
    private final Color primary = new Color(52, 152, 219);
    private final Color secondary = new Color(41, 128, 185);
    private final Color success = new Color(46, 204, 113);
    private final Color warning = new Color(241, 196, 15);
    private final Color danger = new Color(231, 76, 60);
    private final Color textDark = new Color(44, 62, 80);
    private final Color textLight = new Color(127, 140, 141);

    // Modern fonts (matching PublicDashboard)
    private final Font titleFont = new Font("Segoe UI", Font.BOLD, 24);
    private final Font headerFont = new Font("Segoe UI", Font.BOLD, 18);
    private final Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
    private final Font inputFont = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font buttonFont = new Font("Segoe UI", Font.BOLD, 14);
    private final Font dialogFont = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font dialogTitleFont = new Font("Segoe UI", Font.BOLD, 16);

    public TechnicianDashboard() {
        setTitle("PowerUp Tracker - Technician Dashboard");
        setSize(900, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        getContentPane().setBackground(background);
        setLayout(new BorderLayout());

        // Header Panel (matching PublicDashboard style)
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(primary);
        headerPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        headerPanel.setLayout(new BorderLayout());

        JPanel headerContent = new JPanel();
        headerContent.setBackground(primary);
        headerContent.setLayout(new BoxLayout(headerContent, BoxLayout.Y_AXIS));

        JLabel headerTitle = new JLabel("Technician Control Panel");
        headerTitle.setFont(titleFont);
        headerTitle.setForeground(Color.WHITE);
        headerTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Power Management & Outage Control System");
        subtitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        subtitle.setForeground(new Color(236, 240, 241));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerContent.add(Box.createVerticalStrut(8));
        headerContent.add(headerTitle);
        headerContent.add(Box.createVerticalStrut(5));
        headerContent.add(subtitle);

        headerPanel.add(headerContent, BorderLayout.CENTER);

        // Main content panel (matching PublicDashboard structure)
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(background);
        mainPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        mainPanel.setLayout(new BorderLayout(0, 20));

        // Input card panel (matching PublicDashboard card style)
        JPanel inputCardPanel = new JPanel();
        inputCardPanel.setBackground(cardBg);
        inputCardPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 221, 225), 1),
                new EmptyBorder(25, 25, 25, 25)
        ));
        inputCardPanel.setLayout(new BorderLayout());

        // Input header (matching PublicDashboard header style)
        JPanel inputHeaderPanel = new JPanel();
        inputHeaderPanel.setBackground(cardBg);
        inputHeaderPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

        JLabel inputHeaderLabel = new JLabel("Area Management");
        inputHeaderLabel.setFont(headerFont);
        inputHeaderLabel.setForeground(textDark);
        inputHeaderPanel.add(inputHeaderLabel);

        // Input section with better spacing
        JPanel inputSection = new JPanel();
        inputSection.setBackground(cardBg);
        inputSection.setLayout(new BorderLayout(0, 15));

        JLabel areaLabel = new JLabel("Enter Area Name:");
        areaLabel.setFont(labelFont);
        areaLabel.setForeground(textDark);

        JTextField areaInput = new JTextField();
        areaInput.setFont(inputFont);
        areaInput.setBackground(new Color(248, 249, 250));
        areaInput.setForeground(textDark);
        areaInput.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 221, 225), 1),
                new EmptyBorder(5, 15, 15, 15)
        ));
        areaInput.setPreferredSize(new Dimension(400, 40));

        JPanel inputFieldPanel = new JPanel();
        inputFieldPanel.setBackground(cardBg);
        inputFieldPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        inputFieldPanel.add(areaInput);

        inputSection.add(areaLabel, BorderLayout.NORTH);
        inputSection.add(inputFieldPanel, BorderLayout.CENTER);

        inputCardPanel.add(inputHeaderPanel, BorderLayout.NORTH);
        inputCardPanel.add(Box.createVerticalStrut(15), BorderLayout.CENTER);
        inputCardPanel.add(inputSection, BorderLayout.SOUTH);

        // Action buttons panel (matching PublicDashboard button layout)
        JPanel actionPanel = new JPanel();
        actionPanel.setBackground(background);
        actionPanel.setLayout(new GridLayout(2, 2, 20, 15));

        // Create modern buttons (matching PublicDashboard style)
        JButton restore = createModernActionButton("Restore Power", success, Color.WHITE, buttonFont);
        JButton update = createModernActionButton("Update Outage Time", warning, Color.WHITE, buttonFont);
        JButton view = createModernActionButton("View Outage List", secondary, Color.WHITE, buttonFont);
        JButton auditBtn = createModernActionButton("View Login History", new Color(155, 89, 182), Color.WHITE, buttonFont);
        JButton exit = createModernActionButton("Exit Dashboard", danger, Color.WHITE, buttonFont);

        // Button actions with modern dialogs
        restore.addActionListener(e -> {
            String area = areaInput.getText().trim();
            if (area.isEmpty()) {
                showModernMessageDialog("Input Required",
                        "Please enter an area name before restoring power.", warning);
                return;
            }
            if (showModernConfirmDialog("Confirm Power Restoration",
                    "Are you sure you want to restore power for area: " + area + "?", success)) {
                callProc("RestorePower", area);
            }
        });

        update.addActionListener(e -> {
            String area = areaInput.getText().trim();
            if (area.isEmpty()) {
                showModernMessageDialog("Input Required",
                        "Please enter an area name before updating outage time.", warning);
                return;
            }
            String newTime = showModernInputDialog("Update Outage Time",
                    "Enter new outage time for " + area + " (yyyy-MM-dd HH:mm):");
            if (newTime != null && !newTime.trim().isEmpty()) {
                try (Connection con = DBConnection.getConnection()) {
                    CallableStatement cs = con.prepareCall("{call UpdateOutageTime(?,?)}");
                    cs.setString(1, area);
                    cs.setString(2, newTime);
                    cs.execute();
                    showModernMessageDialog("Success",
                            "Outage time updated successfully for area: " + area, success);
                } catch (Exception ex) {
                    showModernMessageDialog("System Error",
                            "Error updating outage time: " + ex.getMessage(), danger);
                }
            }
        });

        view.addActionListener(e -> showOutageTable());
        auditBtn.addActionListener(e -> showAuditLog());
        exit.addActionListener(e -> {
            if (showModernConfirmDialog("Exit Confirmation",
                    "Are you sure you want to exit the technician dashboard?", danger)) {
                dispose();
                new LoginMenu();
            }
        });

        actionPanel.add(restore);
        actionPanel.add(update);
        actionPanel.add(view);
        actionPanel.add(auditBtn);
        actionPanel.add(exit);

        // Add components to main panel
        mainPanel.add(inputCardPanel, BorderLayout.CENTER);
        mainPanel.add(actionPanel, BorderLayout.SOUTH);

        // Footer panel (matching PublicDashboard)
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(new Color(52, 73, 94));
        footerPanel.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel footerLabel = new JLabel("PowerUp Tracker | Technician Control Panel", SwingConstants.CENTER);
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footerLabel.setForeground(new Color(189, 195, 199));
        footerPanel.add(footerLabel);

        // Add all panels to frame
        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);

        setVisible(true);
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
        return button;
    }

    private void callProc(String proc, String area) {
        try (Connection con = DBConnection.getConnection()) {
            CallableStatement cs = con.prepareCall("{call " + proc + "(?)}");
            cs.setString(1, area);
            cs.execute();
            showModernMessageDialog("Success", proc + " executed for area: " + area, success);
        } catch (Exception ex) {
            showModernMessageDialog("System Error", "Error: " + ex.getMessage(), danger);
        }
    }

    private void showOutageTable() {
        try (Connection con = DBConnection.getConnection()) {
            CallableStatement cs = con.prepareCall("{call ViewOutages}");
            ResultSet rs = cs.executeQuery();

            // Create table model
            String[] columnNames = {"Area Name", "Reported Time", "Status"};
            DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            // Populate table
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                Object[] row = {
                        rs.getString("AreaName"),
                        rs.getTimestamp("ReportedAt"),
                        "Active"
                };
                tableModel.addRow(row);
            }

            if (!hasData) {
                Object[] row = {"No active outages", "", ""};
                tableModel.addRow(row);
            }

            // Create and style table
            JTable table = new JTable(tableModel);
            table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            table.setRowHeight(35);
            table.setBackground(Color.WHITE);
            table.setForeground(textDark);
            table.setSelectionBackground(new Color(52, 152, 219, 50));
            table.setSelectionForeground(textDark);
            table.setGridColor(new Color(220, 221, 225));
            table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
            table.getTableHeader().setBackground(new Color(248, 249, 250));
            table.getTableHeader().setForeground(textDark);
            table.getTableHeader().setBorder(new LineBorder(new Color(220, 221, 225)));

            // Center align cells
            DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
            centerRenderer.setHorizontalAlignment(JLabel.CENTER);
            for (int i = 0; i < table.getColumnCount(); i++) {
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }

            // Create dialog (matching PublicDashboard dialog style)
            JDialog dialog = new JDialog(this, "Active Outages List", true);
            dialog.setSize(750, 500);
            dialog.setLocationRelativeTo(this);
            dialog.setResizable(true);

            // Main panel
            JPanel mainPanel = new JPanel();
            mainPanel.setBackground(cardBg);
            mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
            mainPanel.setLayout(new BorderLayout(15, 15));

            // Header
            JPanel headerPanel = new JPanel();
            headerPanel.setBackground(cardBg);
            headerPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

            JLabel titleLabel = new JLabel("Active Power Outages");
            titleLabel.setFont(dialogTitleFont);
            titleLabel.setForeground(textDark);

            headerPanel.add(titleLabel);

            // Table in scroll pane
            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(new Color(220, 221, 225), 1),
                    BorderFactory.createEmptyBorder()
            ));
            scrollPane.setBackground(cardBg);
            scrollPane.getViewport().setBackground(Color.WHITE);

            // Button panel
            JPanel buttonPanel = new JPanel();
            buttonPanel.setBackground(cardBg);
            buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));

            JButton refreshButton = createModernDialogButton("Refresh", secondary, Color.WHITE);
            JButton closeButton = createModernDialogButton("Close", new Color(108, 117, 125), Color.WHITE);

            refreshButton.addActionListener(e -> {
                dialog.dispose();
                showOutageTable();
            });

            closeButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(refreshButton);
            buttonPanel.add(closeButton);

            mainPanel.add(headerPanel, BorderLayout.NORTH);
            mainPanel.add(scrollPane, BorderLayout.CENTER);
            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            dialog.add(mainPanel);
            dialog.setVisible(true);

        } catch (Exception ex) {
            showModernMessageDialog("System Error",
                    "Failed to retrieve outage data: " + ex.getMessage(), danger);
        }
    }




    // Modern custom dialogs (matching PublicDashboard style)
    private boolean showModernConfirmDialog(String title, String message, Color themeColor) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(450, 200);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(cardBg);
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
        mainPanel.setLayout(new BorderLayout(15, 15));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(cardBg);
        headerPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(dialogTitleFont);
        titleLabel.setForeground(textDark);
        titleLabel.setBorder(new EmptyBorder(0, 10, 0, 0));

        headerPanel.add(titleLabel);

        // Message panel
        JLabel messageLabel = new JLabel("<html><div style='width: 350px;'>" + message + "</div></html>");
        messageLabel.setFont(dialogFont);
        messageLabel.setForeground(textLight);

        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(cardBg);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));

        final boolean[] result = {false};

        JButton yesButton = createModernDialogButton("Yes", themeColor, Color.WHITE);
        JButton noButton = createModernDialogButton("No", new Color(108, 117, 125), Color.WHITE);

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

    private void showAuditLog() {
        try (Connection con = DBConnection.getConnection()) {
            CallableStatement cs = con.prepareCall("{call GetUserLoginHistory}");
            ResultSet rs = cs.executeQuery();

            String[] columnNames = {"User", "Action", "Time", "Details"};
            DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            while (rs.next()) {
                Object[] row = {
                        rs.getString("UserName"),
                        rs.getString("Action"),
                        rs.getTimestamp("Timestamp"),
                        rs.getString("Details")
                };
                tableModel.addRow(row);
            }

            JTable table = new JTable(tableModel);
            table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            table.setRowHeight(30);
            table.setBackground(Color.WHITE);
            table.setGridColor(new Color(220, 221, 225));
            table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
            table.getTableHeader().setBackground(new Color(248, 249, 250));
            table.getTableHeader().setForeground(textDark);

            JDialog dialog = new JDialog(this, "User Login History", true);
            dialog.setSize(800, 500);
            dialog.setLocationRelativeTo(this);

            JScrollPane scrollPane = new JScrollPane(table);
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBorder(new EmptyBorder(20, 20, 20, 20));
            panel.add(scrollPane, BorderLayout.CENTER);

            dialog.add(panel);
            dialog.setVisible(true);
        } catch (Exception ex) {
            showModernMessageDialog("System Error",
                    "Failed to retrieve audit log: " + ex.getMessage(), danger);
        }
    }


    private String showModernInputDialog(String title, String message) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(500, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(cardBg);
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
        mainPanel.setLayout(new BorderLayout(15, 15));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(cardBg);
        headerPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(dialogTitleFont);
        titleLabel.setForeground(textDark);
        titleLabel.setBorder(new EmptyBorder(0, 10, 0, 0));

        headerPanel.add(titleLabel);

        // Message and input panel
        JPanel contentPanel = new JPanel();
        contentPanel.setBackground(cardBg);
        contentPanel.setLayout(new BorderLayout(0, 15));

        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(dialogFont);
        messageLabel.setForeground(textLight);

        JTextField inputField = new JTextField();
        inputField.setFont(inputFont);
        inputField.setBackground(new Color(248, 249, 250));
        inputField.setForeground(textDark);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 221, 225), 1),
                new EmptyBorder(15, 15, 15, 15)
        ));
        inputField.setPreferredSize(new Dimension(350, 40));

        contentPanel.add(messageLabel, BorderLayout.NORTH);
        contentPanel.add(inputField, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(cardBg);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));

        final String[] result = {null};

        JButton submitButton = createModernDialogButton("Submit", primary, Color.WHITE);
        JButton cancelButton = createModernDialogButton("Cancel", new Color(108, 117, 125), Color.WHITE);

        submitButton.addActionListener(e -> {
            result[0] = inputField.getText().trim();
            dialog.dispose();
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
        inputField.requestFocus();
        dialog.setVisible(true);

        return result[0];
    }

    private void showModernMessageDialog(String title, String message, Color themeColor) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(400, 180);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(cardBg);
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
        mainPanel.setLayout(new BorderLayout(15, 15));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(cardBg);
        headerPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(dialogTitleFont);
        titleLabel.setForeground(textDark);
        titleLabel.setBorder(new EmptyBorder(0, 10, 0, 0));

        headerPanel.add(titleLabel);

        // Message
        JLabel messageLabel = new JLabel("<html><div style='width: 300px;'>" + message + "</div></html>");
        messageLabel.setFont(dialogFont);
        messageLabel.setForeground(textLight);

        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(cardBg);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 0));

        JButton okButton = createModernDialogButton("OK", themeColor, Color.WHITE);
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
        button.setPreferredSize(new Dimension(80, 35));

        // Hover effect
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TechnicianDashboard::new);
    }
}