package com.feedback.ui;

import com.feedback.dao.ResponseDAO;
import com.feedback.model.DashboardStats;
import com.feedback.model.Response;
import com.feedback.util.Theme;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;

/**
 * Admin Dashboard Overview showing live MySQL counts and recent student responses.
 */
public class OverviewPanel extends JPanel {
    private final ResponseDAO responseDAO = new ResponseDAO();

    private final JLabel totalFormsVal = createMetricValueLabel();
    private final JLabel activeFormsVal = createMetricValueLabel();
    private final JLabel totalQuestionsVal = createMetricValueLabel();
    private final JLabel totalResponsesVal = createMetricValueLabel();
    private final JLabel avgRatingVal = createMetricValueLabel();

    private final DefaultTableModel recentModel;
    private final JTable recentTable;

    public OverviewPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BG_CANVAS);

        // Top Header + Refresh button
        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.PRIMARY_DARK);
        JLabel subtitle = new JLabel("Live summary statistics and recent submissions from MySQL");
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(Theme.TEXT_SECONDARY);
        titleBox.add(title);
        titleBox.add(subtitle);

        JButton refreshBtn = Theme.createButton("Refresh Live Stats", Theme.PRIMARY_BLUE);
        refreshBtn.addActionListener(e -> refreshData());

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        btnWrap.setOpaque(false);
        btnWrap.add(refreshBtn);

        headerBar.add(titleBox, BorderLayout.WEST);
        headerBar.add(btnWrap, BorderLayout.EAST);
        add(headerBar, BorderLayout.NORTH);

        // Center content: KPI cards + Recent Responses table
        JPanel center = new JPanel(new BorderLayout(0, 18));
        center.setOpaque(false);

        JPanel cardsGrid = new JPanel(new GridLayout(1, 5, 14, 0));
        cardsGrid.setOpaque(false);
        cardsGrid.add(buildStatCard("Total Forms", totalFormsVal, Theme.PRIMARY_BLUE));
        cardsGrid.add(buildStatCard("Active Forms", activeFormsVal, Theme.SUCCESS_GREEN));
        cardsGrid.add(buildStatCard("Total Questions", totalQuestionsVal, Theme.PRIMARY_DARK));
        cardsGrid.add(buildStatCard("Total Responses", totalResponsesVal, new Color(37, 99, 235)));
        cardsGrid.add(buildStatCard("Avg Rating (1-5)", avgRatingVal, Theme.WARNING_AMBER));

        center.add(cardsGrid, BorderLayout.NORTH);

        JPanel tableCard = Theme.createCard();
        tableCard.setLayout(new BorderLayout(0, 10));

        JLabel recentLabel = new JLabel("Recent Student Responses");
        recentLabel.setFont(Theme.FONT_SECTION);
        recentLabel.setForeground(Theme.PRIMARY_DARK);
        tableCard.add(recentLabel, BorderLayout.NORTH);

        recentModel = new DefaultTableModel(
                new String[]{"ID", "Form", "Question", "Student ID", "Student Name", "Rating", "Answer", "Submitted At"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        recentTable = new JTable(recentModel);
        Theme.styleTable(recentTable);
        recentTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        recentTable.getColumnModel().getColumn(5).setPreferredWidth(60);

        JScrollPane scrollPane = new JScrollPane(recentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        center.add(tableCard, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private static JLabel createMetricValueLabel() {
        JLabel label = new JLabel("0");
        label.setFont(new Font("Segoe UI", Font.BOLD, 28));
        label.setForeground(Theme.TEXT_PRIMARY);
        return label;
    }

    private JPanel buildStatCard(String caption, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(160, 108));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 1, 1, 1, accentColor),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JLabel title = new JLabel(caption);
        title.setFont(Theme.FONT_LABEL);
        title.setForeground(Theme.TEXT_SECONDARY);

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        try {
            DashboardStats stats = responseDAO.fetchDashboardStats();
            totalFormsVal.setText(String.valueOf(stats.getTotalForms()));
            activeFormsVal.setText(String.valueOf(stats.getActiveForms()));
            totalQuestionsVal.setText(String.valueOf(stats.getTotalQuestions()));
            totalResponsesVal.setText(String.valueOf(stats.getTotalResponses()));
            avgRatingVal.setText(stats.getAverageRating() > 0
                    ? String.format("%.2f", stats.getAverageRating())
                    : "N/A");

            recentModel.setRowCount(0);
            List<Response> responses = responseDAO.findAll();
            int limit = Math.min(responses.size(), 15);
            for (int i = 0; i < limit; i++) {
                Response r = responses.get(i);
                recentModel.addRow(new Object[]{
                        r.getResponseId(),
                        r.getFormTitle(),
                        r.getQuestionText(),
                        r.getStudentId(),
                        r.getStudentName(),
                        r.getRatingValue() == null ? "-" : r.getRatingValue(),
                        r.getAnswerText(),
                        r.getSubmittedAt()
                });
            }
        } catch (SQLException ex) {
            Theme.showError(this, "Unable to load dashboard data from MySQL:\n" + ex.getMessage());
        }
    }
}
