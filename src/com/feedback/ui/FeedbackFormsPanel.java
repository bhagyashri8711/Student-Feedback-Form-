package com.feedback.ui;

import com.feedback.dao.FeedbackFormDAO;
import com.feedback.model.FeedbackForm;
import com.feedback.util.Theme;
import com.feedback.util.ValidationUtil;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.sql.SQLException;
import java.util.List;

/**
 * Feedback Forms CRUD module backed by feedback_forms table.
 */
public class FeedbackFormsPanel extends JPanel {
    private final FeedbackFormDAO formDAO = new FeedbackFormDAO();
    private final Runnable onDataChanged;

    private final JTextField idField = Theme.createTextField();
    private final JTextField titleField = Theme.createTextField();
    private final JTextField courseCodeField = Theme.createTextField();
    private final JTextField departmentField = Theme.createTextField();
    private final JComboBox<String> semesterCombo = new JComboBox<>(
            new String[]{"All Semesters", "Sem 1", "Sem 2", "Sem 3", "Sem 4", "Sem 5", "Sem 6", "Sem 7"});
    private final JComboBox<String> statusCombo = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE", "CLOSED"});
    private final JTextField shareLinkField = Theme.createTextField();
    private final JTextArea descriptionArea = Theme.createTextArea(3);
    private final JTextField searchField = Theme.createTextField();

    private final DefaultTableModel tableModel;
    private final JTable table;

    public FeedbackFormsPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG_CANVAS);

        // Header
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel hTitle = new JLabel("Feedback Forms Management");
        hTitle.setFont(Theme.FONT_TITLE);
        hTitle.setForeground(Theme.PRIMARY_DARK);
        JLabel hSub = new JLabel("Create, view, update, search, and delete feedback forms in MySQL (feedback_forms)");
        hSub.setFont(Theme.FONT_SUBTITLE);
        hSub.setForeground(Theme.TEXT_SECONDARY);
        header.add(hTitle);
        header.add(hSub);
        add(header, BorderLayout.NORTH);

        // Form Card
        JPanel formCard = Theme.createCard();
        formCard.setLayout(new BorderLayout(0, 12));

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Theme.CARD_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        idField.setEditable(false);
        idField.setBackground(Theme.BG_CANVAS);
        shareLinkField.setEditable(false);
        shareLinkField.setBackground(Theme.BG_CANVAS);
        semesterCombo.setEditable(true);
        Theme.styleComboBox(semesterCombo);
        Theme.styleComboBox(statusCombo);

        // Row 0: Form ID | Form Title | Course Code
        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0.08; grid.add(Theme.createFieldLabel("Form ID"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.14; grid.add(idField, gbc);
        gbc.gridx = 2; gbc.weightx = 0.10; grid.add(Theme.createFieldLabel("Title *"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.36; grid.add(titleField, gbc);
        gbc.gridx = 4; gbc.weightx = 0.10; grid.add(Theme.createFieldLabel("Course Code *"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.22; grid.add(courseCodeField, gbc);

        // Row 1: Department | Semester | Status
        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0.08; grid.add(Theme.createFieldLabel("Department *"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.24; grid.add(departmentField, gbc);
        gbc.gridx = 2; gbc.weightx = 0.10; grid.add(Theme.createFieldLabel("Semester *"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.26; grid.add(semesterCombo, gbc);
        gbc.gridx = 4; gbc.weightx = 0.10; grid.add(Theme.createFieldLabel("Status *"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.22; grid.add(statusCombo, gbc);

        // Row 2: Share Link
        gbc.gridy = 2;
        gbc.gridx = 0; gbc.weightx = 0.08; grid.add(Theme.createFieldLabel("Form Link"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 5; gbc.weightx = 0.92;
        grid.add(shareLinkField, gbc);
        gbc.gridwidth = 1;

        // Row 3: Description
        gbc.gridy = 3;
        gbc.gridx = 0; gbc.weightx = 0.08; grid.add(Theme.createFieldLabel("Description"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 5; gbc.weightx = 0.92;
        grid.add(Theme.wrapTextArea(descriptionArea), gbc);
        gbc.gridwidth = 1;

        formCard.add(grid, BorderLayout.CENTER);

        // Action Bar (Add, View, Update, Delete, Clear, Copy Form Link)
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnBar.setBackground(Theme.CARD_BG);
        JButton addBtn = Theme.createButton("Add", Theme.PRIMARY_BLUE);
        JButton viewBtn = Theme.createButton("View", Theme.PRIMARY_DARK);
        JButton updateBtn = Theme.createButton("Update", Theme.WARNING_AMBER);
        JButton deleteBtn = Theme.createButton("Delete", Theme.DANGER_RED);
        JButton clearBtn = Theme.createButton("Clear", Theme.NEUTRAL_SLATE);
        JButton copyLinkBtn = Theme.createOutlineButton("Copy Form Link");

        btnBar.add(addBtn);
        btnBar.add(viewBtn);
        btnBar.add(updateBtn);
        btnBar.add(deleteBtn);
        btnBar.add(clearBtn);
        btnBar.add(copyLinkBtn);
        formCard.add(btnBar, BorderLayout.SOUTH);

        // Table Card + Search Bar
        JPanel tableCard = Theme.createCard();
        tableCard.setLayout(new BorderLayout(0, 10));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setBackground(Theme.CARD_BG);
        searchField.setPreferredSize(new Dimension(280, 34));
        JButton searchBtn = Theme.createButton("Search", Theme.PRIMARY_BLUE);
        JButton showAllBtn = Theme.createOutlineButton("View All");
        searchBar.add(Theme.createFieldLabel("Search Forms:"));
        searchBar.add(searchField);
        searchBar.add(searchBtn);
        searchBar.add(showAllBtn);
        tableCard.add(searchBar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Form ID", "Title", "Course Code", "Department", "Semester", "Status", "Form Link", "Description", "Created At"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(65);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(95);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.add(formCard, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        // Listeners
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFieldsFromSelection();
            }
        });

        addBtn.addActionListener(e -> onAdd());
        viewBtn.addActionListener(e -> onView());
        updateBtn.addActionListener(e -> onUpdate());
        deleteBtn.addActionListener(e -> onDelete());
        clearBtn.addActionListener(e -> clearForm());
        copyLinkBtn.addActionListener(e -> onCopyLink());
        searchBtn.addActionListener(e -> onSearch());
        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
        });
        searchField.addActionListener(e -> onSearch());
    }

    public void refreshTable() {
        try {
            populateTable(formDAO.findAll());
        } catch (SQLException ex) {
            Theme.showError(this, "Failed to load feedback forms:\n" + ex.getMessage());
        }
    }

    private void populateTable(List<FeedbackForm> forms) {
        tableModel.setRowCount(0);
        for (FeedbackForm f : forms) {
            tableModel.addRow(new Object[]{
                    f.getFormId(),
                    f.getTitle(),
                    f.getCourseCode(),
                    f.getDepartment(),
                    f.getSemester(),
                    f.getStatus(),
                    f.getFormLink(),
                    f.getDescription(),
                    f.getCreatedAt()
            });
        }
    }

    private void populateFieldsFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        titleField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        courseCodeField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        departmentField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        semesterCombo.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 4)));
        statusCombo.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 5)));
        Object link = tableModel.getValueAt(row, 6);
        shareLinkField.setText(link == null ? "" : link.toString());
        Object desc = tableModel.getValueAt(row, 7);
        descriptionArea.setText(desc == null ? "" : desc.toString());
    }

    private FeedbackForm buildValidatedForm(boolean requireId) {
        FeedbackForm form = new FeedbackForm();
        if (requireId) {
            form.setFormId(ValidationUtil.parsePositiveInt(idField.getText(), "Form ID", 1, Integer.MAX_VALUE));
        }
        form.setTitle(ValidationUtil.requireNonEmpty(titleField.getText(), "Title", 150));
        form.setCourseCode(ValidationUtil.validateCourseCode(courseCodeField.getText()));
        form.setDepartment(ValidationUtil.requireNonEmpty(departmentField.getText(), "Department", 100));
        Object semRaw = semesterCombo.isEditable()
                ? semesterCombo.getEditor().getItem()
                : semesterCombo.getSelectedItem();
        form.setSemester(ValidationUtil.requireNonEmpty(semRaw == null ? "" : semRaw.toString(), "Semester", 30));
        String desc = descriptionArea.getText() == null ? "" : descriptionArea.getText().trim();
        if (desc.length() > 1000) {
            throw new IllegalArgumentException("Description must not exceed 1000 characters.");
        }
        form.setDescription(desc);
        form.setStatus((String) statusCombo.getSelectedItem());
        return form;
    }

    private void onAdd() {
        try {
            FeedbackForm form = buildValidatedForm(false);
            int id = formDAO.create(form);
            if (id > 0) {
                refreshTable();
                clearForm();
                if (onDataChanged != null) {
                    onDataChanged.run();
                }
                Theme.showSuccess(this,
                        "Feedback Form created successfully (Form ID: " + id + ").\n" +
                        "Shareable Student Link:\n" + form.getFormLink());
            }
        } catch (IllegalArgumentException ex) {
            Theme.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            Theme.showError(this, "Database error while creating form:\n" + ex.getMessage());
        }
    }

    private void onView() {
        int row = table.getSelectedRow();
        if (row < 0 && ValidationUtil.isBlank(idField.getText())) {
            refreshTable();
            Theme.showInfo(this, "Feedback Forms Refreshed",
                    "Table refreshed from MySQL. Select any row in the table and click View to inspect its full details.");
            return;
        }
        try {
            int formId = row >= 0
                    ? Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)))
                    : ValidationUtil.parsePositiveInt(idField.getText(), "Form ID", 1, Integer.MAX_VALUE);
            FeedbackForm f = formDAO.findById(formId);
            if (f == null) {
                Theme.showError(this, "Feedback Form #" + formId + " no longer exists in the database.");
                refreshTable();
                return;
            }
            String details = "Form ID: " + f.getFormId() +
                    "\nTitle: " + f.getTitle() +
                    "\nCourse Code: " + f.getCourseCode() +
                    "\nDepartment: " + f.getDepartment() +
                    "\nSemester: " + f.getSemester() +
                    "\nStatus: " + f.getStatus() +
                    "\nShareable Link: " + (f.getFormLink() == null ? "(None)" : f.getFormLink()) +
                    "\nDescription: " + (f.getDescription() == null || f.getDescription().isEmpty() ? "(None)" : f.getDescription()) +
                    "\nCreated At: " + f.getCreatedAt() +
                    "\nUpdated At: " + f.getUpdatedAt();
            Theme.showInfo(this, "Feedback Form Details", details);
        } catch (Exception ex) {
            Theme.showError(this, "Unable to view form:\n" + ex.getMessage());
        }
    }

    private void onUpdate() {
        if (ValidationUtil.isBlank(idField.getText())) {
            Theme.showError(this, "Please select a Feedback Form from the table before clicking Update.");
            return;
        }
        try {
            FeedbackForm form = buildValidatedForm(true);
            boolean updated = formDAO.update(form);
            if (updated) {
                refreshTable();
                if (onDataChanged != null) {
                    onDataChanged.run();
                }
                Theme.showSuccess(this, "Feedback Form #" + form.getFormId() + " updated successfully.");
            } else {
                Theme.showError(this, "No record found with Form ID " + form.getFormId() + ".");
            }
        } catch (IllegalArgumentException ex) {
            Theme.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            Theme.showError(this, "Database error while updating form:\n" + ex.getMessage());
        }
    }

    private void onDelete() {
        if (ValidationUtil.isBlank(idField.getText())) {
            Theme.showError(this, "Please select a Feedback Form from the table before clicking Delete.");
            return;
        }
        try {
            int formId = ValidationUtil.parsePositiveInt(idField.getText(), "Form ID", 1, Integer.MAX_VALUE);
            if (!Theme.confirmDelete(this, "Feedback Form #" + formId + " (and its linked questions/responses)")) {
                return;
            }
            boolean deleted = formDAO.delete(formId);
            if (deleted) {
                refreshTable();
                clearForm();
                if (onDataChanged != null) {
                    onDataChanged.run();
                }
                Theme.showSuccess(this, "Feedback Form #" + formId + " deleted permanently.");
            } else {
                Theme.showError(this, "No record found with Form ID " + formId + ".");
            }
        } catch (SQLException ex) {
            Theme.showError(this, "Database error while deleting form:\n" + ex.getMessage());
        }
    }

    private void onSearch() {
        String keyword = searchField.getText();
        if (ValidationUtil.isBlank(keyword)) {
            refreshTable();
            return;
        }
        try {
            List<FeedbackForm> results = formDAO.search(keyword);
            populateTable(results);
            if (results.isEmpty()) {
                Theme.showInfo(this, "Search Results", "No feedback forms matched \"" + keyword.trim() + "\".");
            }
        } catch (SQLException ex) {
            Theme.showError(this, "Database search error:\n" + ex.getMessage());
        }
    }

    private void clearForm() {
        idField.setText("");
        titleField.setText("");
        courseCodeField.setText("");
        departmentField.setText("");
        semesterCombo.setSelectedIndex(0);
        statusCombo.setSelectedIndex(0);
        shareLinkField.setText("");
        descriptionArea.setText("");
        table.clearSelection();
    }

    private void onCopyLink() {
        String link = shareLinkField.getText();
        if (ValidationUtil.isBlank(link)) {
            Theme.showError(this, "Please select a Feedback Form from the table to copy its shareable link.");
            return;
        }
        StringSelection selection = new StringSelection(link.trim());
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
        Theme.showSuccess(this,
                "Form link copied to clipboard!\nShare this link with students so they can sign in and submit feedback:\n\n" + link.trim());
    }
}
