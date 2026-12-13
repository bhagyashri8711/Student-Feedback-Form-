package com.feedback.ui;

import com.feedback.dao.FeedbackFormDAO;
import com.feedback.dao.QuestionDAO;
import com.feedback.model.FeedbackForm;
import com.feedback.model.Question;
import com.feedback.util.Theme;
import com.feedback.util.ValidationUtil;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;

/**
 * Questions CRUD module backed by questions table with foreign key to feedback_forms.
 */
public class QuestionsPanel extends JPanel {
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final FeedbackFormDAO formDAO = new FeedbackFormDAO();
    private final Runnable onDataChanged;

    private final JTextField idField = Theme.createTextField();
    private final JComboBox<FeedbackForm> formCombo = new JComboBox<>();
    private final JComboBox<String> typeCombo = new JComboBox<>(new String[]{"RATING", "TEXT", "YES_NO"});
    private final JTextField orderField = Theme.createTextField();
    private final JCheckBox requiredCheck = new JCheckBox("Required Question", true);
    private final JTextArea questionTextArea = Theme.createTextArea(3);
    private final JTextField searchField = Theme.createTextField();

    private final DefaultTableModel tableModel;
    private final JTable table;

    public QuestionsPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG_CANVAS);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel hTitle = new JLabel("Questions Management");
        hTitle.setFont(Theme.FONT_TITLE);
        hTitle.setForeground(Theme.PRIMARY_DARK);
        JLabel hSub = new JLabel("Manage survey questions linked to feedback forms in MySQL (questions)");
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
        Theme.styleComboBox(formCombo);
        Theme.styleComboBox(typeCombo);
        orderField.setText("1");
        requiredCheck.setBackground(Color.WHITE);
        requiredCheck.setFont(Theme.FONT_LABEL);
        requiredCheck.setForeground(Theme.TEXT_PRIMARY);

        // Row 0
        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0.08; grid.add(Theme.createFieldLabel("Question ID"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.14; grid.add(idField, gbc);
        gbc.gridx = 2; gbc.weightx = 0.10; grid.add(Theme.createFieldLabel("Feedback Form *"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.40; grid.add(formCombo, gbc);
        gbc.gridx = 4; gbc.weightx = 0.10; grid.add(Theme.createFieldLabel("Type *"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.18; grid.add(typeCombo, gbc);

        // Row 1
        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0.08; grid.add(Theme.createFieldLabel("Order *"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.14; grid.add(orderField, gbc);
        gbc.gridx = 2; gbc.weightx = 0.10; grid.add(Theme.createFieldLabel("Constraint"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.40; grid.add(requiredCheck, gbc);

        // Row 2
        gbc.gridy = 2;
        gbc.gridx = 0; gbc.weightx = 0.08; grid.add(Theme.createFieldLabel("Question Text *"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 5; gbc.weightx = 0.92;
        grid.add(Theme.wrapTextArea(questionTextArea), gbc);
        gbc.gridwidth = 1;

        formCard.add(grid, BorderLayout.CENTER);

        // Action Bar
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnBar.setBackground(Theme.CARD_BG);
        JButton addBtn = Theme.createButton("Add", Theme.PRIMARY_BLUE);
        JButton viewBtn = Theme.createButton("View", Theme.PRIMARY_DARK);
        JButton updateBtn = Theme.createButton("Update", Theme.WARNING_AMBER);
        JButton deleteBtn = Theme.createButton("Delete", Theme.DANGER_RED);
        JButton clearBtn = Theme.createButton("Clear", Theme.NEUTRAL_SLATE);
        btnBar.add(addBtn);
        btnBar.add(viewBtn);
        btnBar.add(updateBtn);
        btnBar.add(deleteBtn);
        btnBar.add(clearBtn);
        formCard.add(btnBar, BorderLayout.SOUTH);

        // Table Card
        JPanel tableCard = Theme.createCard();
        tableCard.setLayout(new BorderLayout(0, 10));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setBackground(Theme.CARD_BG);
        searchField.setPreferredSize(new Dimension(280, 34));
        JButton searchBtn = Theme.createButton("Search", Theme.PRIMARY_BLUE);
        JButton showAllBtn = Theme.createOutlineButton("View All");
        searchBar.add(Theme.createFieldLabel("Search Questions:"));
        searchBar.add(searchField);
        searchBar.add(searchBtn);
        searchBar.add(showAllBtn);
        tableCard.add(searchBar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Question ID", "Form ID", "Form Title", "Question Text", "Type", "Order", "Required", "Created At"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(75);
        table.getColumnModel().getColumn(1).setPreferredWidth(65);
        table.getColumnModel().getColumn(2).setPreferredWidth(170);
        table.getColumnModel().getColumn(3).setPreferredWidth(260);
        table.getColumnModel().getColumn(4).setPreferredWidth(75);
        table.getColumnModel().getColumn(5).setPreferredWidth(55);
        table.getColumnModel().getColumn(6).setPreferredWidth(65);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.add(formCard, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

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
        searchBtn.addActionListener(e -> onSearch());
        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            refreshData();
        });
        searchField.addActionListener(e -> onSearch());
    }

    public void refreshData() {
        try {
            loadFormDropdown();
            populateTable(questionDAO.findAll());
        } catch (SQLException ex) {
            Theme.showError(this, "Failed to load questions from MySQL:\n" + ex.getMessage());
        }
    }

    private void loadFormDropdown() throws SQLException {
        FeedbackForm selected = (FeedbackForm) formCombo.getSelectedItem();
        int selectedId = selected != null ? selected.getFormId() : -1;

        formCombo.removeAllItems();
        List<FeedbackForm> forms = formDAO.findAll();
        for (FeedbackForm f : forms) {
            formCombo.addItem(f);
            if (f.getFormId() == selectedId) {
                formCombo.setSelectedItem(f);
            }
        }
    }

    private void populateTable(List<Question> questions) {
        tableModel.setRowCount(0);
        for (Question q : questions) {
            tableModel.addRow(new Object[]{
                    q.getQuestionId(),
                    q.getFormId(),
                    q.getFormTitle(),
                    q.getQuestionText(),
                    q.getQuestionType(),
                    q.getDisplayOrder(),
                    q.isRequired() ? "Yes" : "No",
                    q.getCreatedAt()
            });
        }
    }

    private void populateFieldsFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        int formId = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 1)));
        selectFormById(formId);
        questionTextArea.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        typeCombo.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 4)));
        orderField.setText(String.valueOf(tableModel.getValueAt(row, 5)));
        requiredCheck.setSelected("Yes".equalsIgnoreCase(String.valueOf(tableModel.getValueAt(row, 6))));
    }

    private void selectFormById(int formId) {
        for (int i = 0; i < formCombo.getItemCount(); i++) {
            FeedbackForm item = formCombo.getItemAt(i);
            if (item.getFormId() == formId) {
                formCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private Question buildValidatedQuestion(boolean requireId) {
        FeedbackForm selectedForm = (FeedbackForm) formCombo.getSelectedItem();
        if (selectedForm == null) {
            throw new IllegalArgumentException("Please create and select a Feedback Form first.");
        }
        Question q = new Question();
        if (requireId) {
            q.setQuestionId(ValidationUtil.parsePositiveInt(idField.getText(), "Question ID", 1, Integer.MAX_VALUE));
        }
        q.setFormId(selectedForm.getFormId());
        q.setQuestionText(ValidationUtil.requireNonEmpty(questionTextArea.getText(), "Question Text", 500));
        q.setQuestionType((String) typeCombo.getSelectedItem());
        q.setDisplayOrder(ValidationUtil.parsePositiveInt(orderField.getText(), "Display Order", 1, 999));
        q.setRequired(requiredCheck.isSelected());
        return q;
    }

    private void onAdd() {
        try {
            Question q = buildValidatedQuestion(false);
            int id = questionDAO.create(q);
            if (id > 0) {
                refreshData();
                clearForm();
                if (onDataChanged != null) {
                    onDataChanged.run();
                }
                Theme.showSuccess(this, "Question added successfully (Question ID: " + id + ").");
            }
        } catch (IllegalArgumentException ex) {
            Theme.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            Theme.showError(this, "Database error while adding question:\n" + ex.getMessage());
        }
    }

    private void onView() {
        int row = table.getSelectedRow();
        if (row < 0 && ValidationUtil.isBlank(idField.getText())) {
            refreshData();
            Theme.showInfo(this, "Questions Refreshed",
                    "Table refreshed from MySQL. Select any question row and click View to inspect its full details.");
            return;
        }
        try {
            int questionId = row >= 0
                    ? Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)))
                    : ValidationUtil.parsePositiveInt(idField.getText(), "Question ID", 1, Integer.MAX_VALUE);
            Question q = questionDAO.findById(questionId);
            if (q == null) {
                Theme.showError(this, "Question #" + questionId + " no longer exists in the database.");
                refreshData();
                return;
            }
            String details = "Question ID: " + q.getQuestionId() +
                    "\nForm: " + q.getFormId() + " - " + q.getFormTitle() +
                    "\nQuestion Type: " + q.getQuestionType() +
                    "\nDisplay Order: " + q.getDisplayOrder() +
                    "\nRequired: " + (q.isRequired() ? "Yes" : "No") +
                    "\nQuestion Text:\n" + q.getQuestionText() +
                    "\n\nCreated At: " + q.getCreatedAt();
            Theme.showInfo(this, "Question Details", details);
        } catch (Exception ex) {
            Theme.showError(this, "Unable to view question:\n" + ex.getMessage());
        }
    }

    private void onUpdate() {
        if (ValidationUtil.isBlank(idField.getText())) {
            Theme.showError(this, "Please select a Question from the table before clicking Update.");
            return;
        }
        try {
            Question q = buildValidatedQuestion(true);
            boolean updated = questionDAO.update(q);
            if (updated) {
                refreshData();
                if (onDataChanged != null) {
                    onDataChanged.run();
                }
                Theme.showSuccess(this, "Question #" + q.getQuestionId() + " updated successfully.");
            } else {
                Theme.showError(this, "No record found with Question ID " + q.getQuestionId() + ".");
            }
        } catch (IllegalArgumentException ex) {
            Theme.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            Theme.showError(this, "Database error while updating question:\n" + ex.getMessage());
        }
    }

    private void onDelete() {
        if (ValidationUtil.isBlank(idField.getText())) {
            Theme.showError(this, "Please select a Question from the table before clicking Delete.");
            return;
        }
        try {
            int questionId = ValidationUtil.parsePositiveInt(idField.getText(), "Question ID", 1, Integer.MAX_VALUE);
            if (!Theme.confirmDelete(this, "Question #" + questionId + " (and its linked responses)")) {
                return;
            }
            boolean deleted = questionDAO.delete(questionId);
            if (deleted) {
                refreshData();
                clearForm();
                if (onDataChanged != null) {
                    onDataChanged.run();
                }
                Theme.showSuccess(this, "Question #" + questionId + " deleted permanently.");
            } else {
                Theme.showError(this, "No record found with Question ID " + questionId + ".");
            }
        } catch (SQLException ex) {
            Theme.showError(this, "Database error while deleting question:\n" + ex.getMessage());
        }
    }

    private void onSearch() {
        String keyword = searchField.getText();
        if (ValidationUtil.isBlank(keyword)) {
            refreshData();
            return;
        }
        try {
            List<Question> results = questionDAO.search(keyword);
            populateTable(results);
            if (results.isEmpty()) {
                Theme.showInfo(this, "Search Results", "No questions matched \"" + keyword.trim() + "\".");
            }
        } catch (SQLException ex) {
            Theme.showError(this, "Database search error:\n" + ex.getMessage());
        }
    }

    private void clearForm() {
        idField.setText("");
        if (formCombo.getItemCount() > 0) {
            formCombo.setSelectedIndex(0);
        }
        typeCombo.setSelectedIndex(0);
        orderField.setText("1");
        requiredCheck.setSelected(true);
        questionTextArea.setText("");
        table.clearSelection();
    }
}
