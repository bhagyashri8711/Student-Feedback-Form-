package com.feedback.ui;

import com.feedback.util.DBConnection;
import com.feedback.util.Theme;
import com.feedback.util.ValidationUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Properties;

/**
 * Modal dialog allowing the user to configure and test the MySQL JDBC connection settings.
 */
public class DBSettingsDialog extends JDialog {
    private final JTextField urlField;
    private final JTextField userField;
    private final JPasswordField passwordField;

    public DBSettingsDialog(Frame owner) {
        super(owner, "MySQL Database Settings", true);
        setSize(520, 310);
        setLocationRelativeTo(owner);
        setResizable(false);

        Properties props = DBConnection.loadProperties();
        urlField = Theme.createTextField();
        urlField.setText(props.getProperty("db.url", ""));
        userField = Theme.createTextField();
        userField.setText(props.getProperty("db.username", "root"));
        passwordField = Theme.createPasswordField();
        passwordField.setText(props.getProperty("db.password", ""));

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        JLabel title = new JLabel("MySQL JDBC Connection Configuration");
        title.setFont(Theme.FONT_SECTION);
        title.setForeground(Theme.PRIMARY_DARK);
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.25;
        form.add(Theme.createFieldLabel("JDBC URL:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.75;
        form.add(urlField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.25;
        form.add(Theme.createFieldLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.75;
        form.add(userField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.25;
        form.add(Theme.createFieldLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.75;
        form.add(passwordField, gbc);

        root.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(Color.WHITE);
        JButton testBtn = Theme.createOutlineButton("Test Connection");
        JButton saveBtn = Theme.createButton("Save Settings", Theme.PRIMARY_BLUE);
        JButton cancelBtn = Theme.createButton("Cancel", Theme.NEUTRAL_SLATE);

        testBtn.addActionListener(e -> onTest());
        saveBtn.addActionListener(e -> onSave());
        cancelBtn.addActionListener(e -> dispose());

        actions.add(testBtn);
        actions.add(saveBtn);
        actions.add(cancelBtn);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void onTest() {
        try {
            String url = ValidationUtil.requireNonEmpty(urlField.getText(), "JDBC URL", 300);
            String user = ValidationUtil.requireNonEmpty(userField.getText(), "Username", 100);
            String pass = new String(passwordField.getPassword());
            DBConnection.testConnection(url, user, pass);
            Theme.showSuccess(this, "Connected to MySQL database successfully!");
        } catch (Exception ex) {
            Theme.showError(this, "Connection failed:\n" + ex.getMessage());
        }
    }

    private void onSave() {
        try {
            String url = ValidationUtil.requireNonEmpty(urlField.getText(), "JDBC URL", 300);
            String user = ValidationUtil.requireNonEmpty(userField.getText(), "Username", 100);
            String pass = new String(passwordField.getPassword());
            DBConnection.saveProperties(url, user, pass);
            Theme.showSuccess(this, "Database configuration saved to config/db.properties.");
            dispose();
        } catch (Exception ex) {
            Theme.showError(this, "Failed to save settings:\n" + ex.getMessage());
        }
    }
}
