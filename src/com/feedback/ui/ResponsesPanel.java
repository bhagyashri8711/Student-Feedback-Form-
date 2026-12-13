package com.feedback.ui;

import com.feedback.dao.ResponseDAO;
import com.feedback.model.Response;
import com.feedback.util.Theme;
import com.feedback.util.ValidationUtil;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

/**
 * Admin Responses Viewer & Management module backed by the MySQL responses table.
 * Displays all student-submitted feedback with Search, View Details, and Delete actions.
 */
public class ResponsesPanel extends JPanel {
    private final ResponseDAO responseDAO = new ResponseDAO();
    private final Runnable onDataChanged;

    private final JTextField searchField = Theme.createTextField();
    private final DefaultTableModel tableModel;
    private final JTable table;

    public ResponsesPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG_CANVAS);

        // Header
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel hTitle = new JLabel("Student Responses");
        hTitle.setFont(Theme.FONT_TITLE);
        hTitle.setForeground(Theme.PRIMARY_DARK);
        JLabel hSub = new JLabel("View, search, inspect, and delete student feedback responses received from forms (responses)");
        hSub.setFont(Theme.FONT_SUBTITLE);
        hSub.setForeground(Theme.TEXT_SECONDARY);
        header.add(hTitle);
        header.add(hSub);
        add(header, BorderLayout.NORTH);

        // Main Table Card
        JPanel tableCard = Theme.createCard();
        tableCard.setLayout(new BorderLayout(0, 12));

        // Toolbar: Search on left, View & Delete on right
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(Theme.CARD_BG);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setBackground(Theme.CARD_BG);
        searchField.setPreferredSize(new Dimension(280, 34));
        JButton searchBtn = Theme.createButton("Search", Theme.PRIMARY_BLUE);
        JButton showAllBtn = Theme.createOutlineButton("View All");
        JButton clearBtn = Theme.createButton("Clear", Theme.NEUTRAL_SLATE);
        searchBar.add(Theme.createFieldLabel("Search Responses:"));
        searchBar.add(searchField);
        searchBar.add(searchBtn);
        searchBar.add(showAllBtn);
        searchBar.add(clearBtn);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBar.setBackground(Theme.CARD_BG);
        JButton viewBtn = Theme.createButton("View", Theme.PRIMARY_DARK);
        JButton deleteBtn = Theme.createButton("Delete", Theme.DANGER_RED);
        actionBar.add(viewBtn);
        actionBar.add(deleteBtn);

        toolbar.add(searchBar, BorderLayout.WEST);
        toolbar.add(actionBar, BorderLayout.EAST);
        tableCard.add(toolbar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Form ID", "Form", "Question ID", "Question", "Student ID", "Student Name", "Email", "Semester", "Rating", "Answer", "Submitted At"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(55);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);
        table.getColumnModel().getColumn(8).setPreferredWidth(65);
        table.getColumnModel().getColumn(9).setPreferredWidth(55);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);

        // Listeners
        viewBtn.addActionListener(e -> onView());
        deleteBtn.addActionListener(e -> onDelete());
        searchBtn.addActionListener(e -> onSearch());
        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            refreshData();
        });
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            table.clearSelection();
            refreshData();
        });
        searchField.addActionListener(e -> onSearch());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    onView();
                }
            }
        });
    }

    public void refreshData() {
        try {
            populateTable(responseDAO.findAll());
        } catch (SQLException ex) {
            Theme.showError(this, "Failed to load responses from MySQL:\n" + ex.getMessage());
        }
    }

    private void populateTable(List<Response> responses) {
        tableModel.setRowCount(0);
        for (Response r : responses) {
            tableModel.addRow(new Object[]{
                    r.getResponseId(),
                    r.getFormId(),
                    r.getFormTitle(),
                    r.getQuestionId(),
                    r.getQuestionText(),
                    r.getStudentId(),
                    r.getStudentName(),
                    r.getStudentEmail() == null ? "" : r.getStudentEmail(),
                    r.getStudentSemester() == null || r.getStudentSemester().isEmpty() ? "N/A" : r.getStudentSemester(),
                    r.getRatingValue() == null ? "N/A" : r.getRatingValue(),
                    r.getAnswerText(),
                    r.getSubmittedAt()
            });
        }
    }

    private void onView() {
        int row = table.getSelectedRow();
        if (row < 0) {
            refreshData();
            Theme.showInfo(this, "Responses Refreshed",
                    "Table refreshed from MySQL. Select (or double-click) any response row to inspect its full details.");
            return;
        }
        try {
            int responseId = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)));
            Response r = responseDAO.findById(responseId);
            if (r == null) {
                Theme.showError(this, "Response #" + responseId + " no longer exists in the database.");
                refreshData();
                return;
            }
            String details = "Response ID: " + r.getResponseId() +
                    "\nForm: " + r.getFormId() + " - " + r.getFormTitle() +
                    "\nQuestion: " + r.getQuestionId() + " - " + r.getQuestionText() +
                    "\nStudent ID: " + r.getStudentId() +
                    "\nStudent Name: " + r.getStudentName() +
                    "\nStudent Email: " + (r.getStudentEmail() == null || r.getStudentEmail().isEmpty() ? "(None)" : r.getStudentEmail()) +
                    "\nSemester: " + (r.getStudentSemester() == null || r.getStudentSemester().isEmpty() ? "N/A" : r.getStudentSemester()) +
                    "\nRating: " + (r.getRatingValue() == null ? "N/A" : r.getRatingValue() + " / 5") +
                    "\nAnswer:\n" + r.getAnswerText() +
                    "\n\nSubmitted At: " + r.getSubmittedAt();
            Theme.showInfo(this, "Response Details", details);
        } catch (Exception ex) {
            Theme.showError(this, "Unable to view response:\n" + ex.getMessage());
        }
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Theme.showError(this, "Please select a Response row from the table before clicking Delete.");
            return;
        }
        try {
            int responseId = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)));
            if (!Theme.confirmDelete(this, "Response #" + responseId)) {
                return;
            }
            boolean deleted = responseDAO.delete(responseId);
            if (deleted) {
                refreshData();
                if (onDataChanged != null) {
                    onDataChanged.run();
                }
                Theme.showSuccess(this, "Response #" + responseId + " deleted permanently.");
            } else {
                Theme.showError(this, "No record found with Response ID " + responseId + ".");
            }
        } catch (SQLException ex) {
            Theme.showError(this, "Database error while deleting response:\n" + ex.getMessage());
        }
    }

    private void onSearch() {
        String keyword = searchField.getText();
        if (ValidationUtil.isBlank(keyword)) {
            refreshData();
            return;
        }
        try {
            List<Response> results = responseDAO.search(keyword);
            populateTable(results);
            if (results.isEmpty()) {
                Theme.showInfo(this, "Search Results", "No responses matched \"" + keyword.trim() + "\".");
            }
        } catch (SQLException ex) {
            Theme.showError(this, "Database search error:\n" + ex.getMessage());
        }
    }
}
