package com.feedback.ui;

import com.feedback.dao.AdminDAO;
import com.feedback.dao.FeedbackFormDAO;
import com.feedback.dao.QuestionDAO;
import com.feedback.model.Admin;
import com.feedback.model.FeedbackForm;
import com.feedback.model.Question;
import com.feedback.util.Theme;
import com.feedback.util.ValidationUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Modern blue-and-white split-screen Login window supporting separate Admin Login
 * and Student Login via shared Feedback Form Link.
 */
public class LoginFrame extends JFrame {
    private final JTextField usernameField = Theme.createTextField();
    private final JPasswordField passwordField = Theme.createPasswordField();

    private final JTextField formLinkField = Theme.createTextField();
    private final JTextField studentIdField = Theme.createTextField();
    private final JTextField studentNameField = Theme.createTextField();
    private final JTextField studentEmailField = Theme.createTextField();

    private final AdminDAO adminDAO = new AdminDAO();
    private final FeedbackFormDAO formDAO = new FeedbackFormDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();

    public LoginFrame() {
        setTitle("Student Feedback Collection System - Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 580);
        setMinimumSize(new Dimension(840, 520));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));

        // Left branding panel (Deep Navy Blue)
        JPanel leftPanel = new JPanel(new BorderLayout(0, 14));
        leftPanel.setBackground(Theme.SIDEBAR_BG);
        leftPanel.setBorder(BorderFactory.createEmptyBorder(38, 34, 28, 34));

        JPanel brandTop = new JPanel();
        brandTop.setOpaque(false);
        brandTop.setLayout(new BoxLayout(brandTop, BoxLayout.Y_AXIS));

        JLabel badge = new JLabel("ACADEMIC QUALITY PORTAL");
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setForeground(new Color(147, 197, 253));
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel brandTitle = new JLabel("<html>Student Feedback<br>Collection System</html>");
        brandTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        brandTitle.setForeground(Color.WHITE);
        brandTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        brandTop.add(badge);
        brandTop.add(Box.createVerticalStrut(10));
        brandTop.add(brandTitle);

        JPanel illustrationPanel = createIllustrationPanel();

        leftPanel.add(brandTop, BorderLayout.NORTH);
        leftPanel.add(illustrationPanel, BorderLayout.CENTER);

        // Right Panel (Crisp White with Admin Login & Student Login tabs)
        JPanel rightPanel = new JPanel(new BorderLayout(0, 12));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(26, 36, 24, 36));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(Color.WHITE);
        tabs.addTab("Admin Login", buildAdminTab());
        tabs.addTab("Student Login (Form Link)", buildStudentTab());

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        JButton dbConfigBtn = Theme.createOutlineButton("DB Settings");
        JLabel hintLabel = new JLabel("Admin default: admin / admin123", SwingConstants.RIGHT);
        hintLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hintLabel.setForeground(Theme.TEXT_SECONDARY);
        footer.add(dbConfigBtn, BorderLayout.WEST);
        footer.add(hintLabel, BorderLayout.EAST);

        dbConfigBtn.addActionListener(e -> new DBSettingsDialog(this).setVisible(true));

        rightPanel.add(tabs, BorderLayout.CENTER);
        rightPanel.add(footer, BorderLayout.SOUTH);

        root.add(leftPanel);
        root.add(rightPanel);
        setContentPane(root);
    }

    private JPanel createIllustrationPanel() {
        BufferedImage loaded = null;
        try {
            File imgFile = new File("resources/feedback-banner.jpg");
            if (imgFile.exists()) {
                loaded = ImageIO.read(imgFile);
            }
        } catch (IOException ignored) {
            // Leave panel blank with navy background if image cannot be read.
        }
        final BufferedImage banner = loaded;

        JPanel imgPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (banner == null) {
                    return;
                }
                int panelW = getWidth();
                int panelH = getHeight();
                if (panelW <= 0 || panelH <= 0) {
                    return;
                }
                double scale = Math.min((double) panelW / banner.getWidth(), (double) panelH / banner.getHeight());
                int drawW = (int) Math.round(banner.getWidth() * scale);
                int drawH = (int) Math.round(banner.getHeight() * scale);
                int x = (panelW - drawW) / 2;
                int y = (panelH - drawH) / 2;

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.drawImage(banner, x, y, drawW, drawH, null);
                g2.dispose();
            }
        };
        imgPanel.setBackground(Theme.SIDEBAR_BG);
        return imgPanel;
    }

    private JPanel buildAdminTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel heading = new JLabel("Administrator Login");
        heading.setFont(Theme.FONT_TITLE);
        heading.setForeground(Theme.PRIMARY_DARK);
        gbc.gridy = 0; gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(heading, gbc);

        JLabel sub = new JLabel("Create feedback forms, questions, share links, and view responses");
        sub.setFont(Theme.FONT_SUBTITLE);
        sub.setForeground(Theme.TEXT_SECONDARY);
        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(sub, gbc);

        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 6, 0);
        panel.add(Theme.createFieldLabel("Username *"), gbc);

        usernameField.setText("admin");
        gbc.gridy = 3; gbc.insets = new Insets(0, 0, 14, 0);
        panel.add(usernameField, gbc);

        gbc.gridy = 4; gbc.insets = new Insets(0, 0, 6, 0);
        panel.add(Theme.createFieldLabel("Password *"), gbc);

        gbc.gridy = 5; gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(passwordField, gbc);

        JButton loginBtn = Theme.createButton("Sign In as Admin", Theme.PRIMARY_BLUE);
        loginBtn.setPreferredSize(new Dimension(260, 40));
        gbc.gridy = 6; gbc.insets = new Insets(0, 0, 8, 0);
        panel.add(loginBtn, gbc);

        loginBtn.addActionListener(e -> handleAdminLogin());
        passwordField.addActionListener(e -> handleAdminLogin());
        return panel;
    }

    private JPanel buildStudentTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel heading = new JLabel("Student Feedback Access");
        heading.setFont(Theme.FONT_TITLE);
        heading.setForeground(Theme.PRIMARY_DARK);
        gbc.gridy = 0; gbc.insets = new Insets(0, 0, 2, 0);
        panel.add(heading, gbc);

        JLabel sub = new JLabel("Paste the shared Form Link from your instructor and enter your details");
        sub.setFont(Theme.FONT_SUBTITLE);
        sub.setForeground(Theme.TEXT_SECONDARY);
        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 14, 0);
        panel.add(sub, gbc);

        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(Theme.createFieldLabel("Shared Form Link *"), gbc);

        gbc.gridy = 3; gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(formLinkField, gbc);

        gbc.gridy = 4; gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(Theme.createFieldLabel("Student ID *"), gbc);

        gbc.gridy = 5; gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(studentIdField, gbc);

        gbc.gridy = 6; gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(Theme.createFieldLabel("Student Name *"), gbc);

        gbc.gridy = 7; gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(studentNameField, gbc);

        gbc.gridy = 8; gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(Theme.createFieldLabel("Student Email"), gbc);

        gbc.gridy = 9; gbc.insets = new Insets(0, 0, 14, 0);
        panel.add(studentEmailField, gbc);

        JButton openFormBtn = Theme.createButton("Open Shared Feedback Form", Theme.SUCCESS_GREEN);
        openFormBtn.setPreferredSize(new Dimension(260, 40));
        gbc.gridy = 10; gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(openFormBtn, gbc);

        openFormBtn.addActionListener(e -> handleStudentLogin());
        return panel;
    }

    private void handleAdminLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (ValidationUtil.isBlank(username) || ValidationUtil.isBlank(password)) {
            Theme.showError(this, "Please enter both username and password.");
            return;
        }

        try {
            Admin admin = adminDAO.authenticate(username, password);
            if (admin == null) {
                Theme.showError(this, "Invalid admin username or password. Please try again.");
                passwordField.setText("");
                passwordField.requestFocusInWindow();
                return;
            }
            AdminDashboardFrame dashboard = new AdminDashboardFrame(admin);
            dashboard.setVisible(true);
            dispose();
        } catch (SQLException ex) {
            Theme.showError(this,
                    "Database connection or query error:\n" + ex.getMessage() +
                    "\n\nEnsure MySQL is running, schema.sql has been executed, and click 'DB Settings' to verify credentials.");
        }
    }

    private void handleStudentLogin() {
        try {
            String rawLink = ValidationUtil.requireNonEmpty(formLinkField.getText(), "Shared Form Link", 150);
            String studentId = ValidationUtil.validateStudentId(studentIdField.getText());
            String studentName = ValidationUtil.validateStudentName(studentNameField.getText());
            String studentEmail = ValidationUtil.validateOptionalEmail(studentEmailField.getText());

            FeedbackForm form = formDAO.findByShareLink(rawLink);
            if (form == null) {
                Theme.showError(this,
                        "No Feedback Form found for link:\n" + rawLink +
                        "\n\nAsk your administrator for the exact Form Link copied from Feedback Forms Management.");
                return;
            }
            if (!"ACTIVE".equalsIgnoreCase(form.getStatus())) {
                Theme.showError(this,
                        "This Feedback Form (" + form.getTitle() + ") is currently " + form.getStatus() +
                        " and is not accepting responses.");
                return;
            }

            List<Question> questions = questionDAO.findByFormId(form.getFormId());
            if (questions.isEmpty()) {
                Theme.showError(this,
                        "The form \"" + form.getTitle() + "\" does not have any questions yet.\n" +
                        "Please ask your administrator to add questions first.");
                return;
            }

            StudentPortalFrame portal = new StudentPortalFrame(form, studentId, studentName, studentEmail);
            portal.setVisible(true);
            dispose();
        } catch (IllegalArgumentException ex) {
            Theme.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            Theme.showError(this,
                    "Database connection or query error:\n" + ex.getMessage() +
                    "\n\nClick 'DB Settings' to verify MySQL connection settings.");
        }
    }
}
