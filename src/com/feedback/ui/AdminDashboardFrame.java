package com.feedback.ui;

import com.feedback.model.Admin;
import com.feedback.util.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Main Admin Dashboard featuring a deep-blue sidebar layout and CardLayout module switching.
 */
public class AdminDashboardFrame extends JFrame {
    private static final String CARD_OVERVIEW = "OVERVIEW";
    private static final String CARD_FORMS = "FORMS";
    private static final String CARD_QUESTIONS = "QUESTIONS";
    private static final String CARD_RESPONSES = "RESPONSES";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String activeCard = CARD_OVERVIEW;

    private final OverviewPanel overviewPanel;
    private final FeedbackFormsPanel formsPanel;
    private final QuestionsPanel questionsPanel;
    private final ResponsesPanel responsesPanel;

    public AdminDashboardFrame(Admin admin) {
        setTitle("Student Feedback Collection System - Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 760);
        setMinimumSize(new Dimension(1060, 660));
        setLocationRelativeTo(null);

        Runnable refreshAll = this::refreshAllModules;
        overviewPanel = new OverviewPanel();
        formsPanel = new FeedbackFormsPanel(refreshAll);
        questionsPanel = new QuestionsPanel(refreshAll);
        responsesPanel = new ResponsesPanel(refreshAll);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG_CANVAS);

        // Sidebar
        JPanel sidebar = buildSidebar(admin);
        root.add(sidebar, BorderLayout.WEST);

        // Main Content Area
        contentPanel.setBackground(Theme.BG_CANVAS);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        contentPanel.add(overviewPanel, CARD_OVERVIEW);
        contentPanel.add(formsPanel, CARD_FORMS);
        contentPanel.add(questionsPanel, CARD_QUESTIONS);
        contentPanel.add(responsesPanel, CARD_RESPONSES);
        root.add(contentPanel, BorderLayout.CENTER);

        setContentPane(root);

        switchModule(CARD_OVERVIEW);
        refreshAllModules();
    }

    private JPanel buildSidebar(Admin admin) {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(250, 760));
        sidebar.setBackground(Theme.SIDEBAR_BG);
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 16, 18, 16));

        // Top Brand + Logged-in User Info
        JPanel brandPanel = new JPanel();
        brandPanel.setOpaque(false);
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));

        JLabel appLabel = new JLabel("FEEDBACK SYSTEM");
        appLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        appLabel.setForeground(Color.WHITE);
        appLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel roleLabel = new JLabel(admin.getFullName() + " (" + admin.getUsername() + ")");
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        roleLabel.setForeground(new Color(147, 197, 253));
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        brandPanel.add(appLabel);
        brandPanel.add(Box.createVerticalStrut(4));
        brandPanel.add(roleLabel);
        brandPanel.add(Box.createVerticalStrut(18));
        brandPanel.add(createDivider());
        brandPanel.add(Box.createVerticalStrut(16));

        // Navigation Menu
        JPanel navPanel = new JPanel();
        navPanel.setOpaque(false);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));

        addNavButton(navPanel, "Dashboard Overview", CARD_OVERVIEW);
        addNavButton(navPanel, "Feedback Forms", CARD_FORMS);
        addNavButton(navPanel, "Questions", CARD_QUESTIONS);
        addNavButton(navPanel, "Responses", CARD_RESPONSES);

        JPanel topGroup = new JPanel(new BorderLayout());
        topGroup.setOpaque(false);
        topGroup.add(brandPanel, BorderLayout.NORTH);
        topGroup.add(navPanel, BorderLayout.CENTER);
        sidebar.add(topGroup, BorderLayout.NORTH);

        // Bottom Controls
        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.add(createDivider());
        bottomPanel.add(Box.createVerticalStrut(12));

        JButton dbBtn = createFooterButton("Database Settings", new Color(30, 58, 138));
        dbBtn.addActionListener(e -> {
            new DBSettingsDialog(this).setVisible(true);
            refreshAllModules();
        });

        JButton logoutBtn = createFooterButton("Sign Out", new Color(185, 28, 28));
        logoutBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        bottomPanel.add(dbBtn);
        bottomPanel.add(Box.createVerticalStrut(8));
        bottomPanel.add(logoutBtn);
        sidebar.add(bottomPanel, BorderLayout.SOUTH);

        return sidebar;
    }

    private JPanel createDivider() {
        JPanel div = new JPanel();
        div.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        div.setPreferredSize(new Dimension(210, 1));
        div.setBackground(new Color(30, 64, 110));
        div.setAlignmentX(Component.LEFT_ALIGNMENT);
        return div;
    }

    private void addNavButton(JPanel container, String label, String cardName) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Theme.SIDEBAR_TEXT);
        btn.setBackground(Theme.SIDEBAR_BG);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setPreferredSize(new Dimension(218, 42));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!cardName.equals(activeCard)) {
                    btn.setBackground(Theme.SIDEBAR_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!cardName.equals(activeCard)) {
                    btn.setBackground(Theme.SIDEBAR_BG);
                }
            }
        });

        btn.addActionListener(e -> switchModule(cardName));
        navButtons.put(cardName, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(6));
    }

    private JButton createFooterButton(String label, Color bg) {
        JButton btn = Theme.createButton(label, bg);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private void switchModule(String cardName) {
        activeCard = cardName;
        cardLayout.show(contentPanel, cardName);

        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton b = entry.getValue();
            if (entry.getKey().equals(cardName)) {
                b.setBackground(Theme.SIDEBAR_ACTIVE);
                b.setForeground(Color.WHITE);
            } else {
                b.setBackground(Theme.SIDEBAR_BG);
                b.setForeground(Theme.SIDEBAR_TEXT);
            }
        }

        switch (cardName) {
            case CARD_OVERVIEW:
                overviewPanel.refreshData();
                break;
            case CARD_FORMS:
                formsPanel.refreshTable();
                break;
            case CARD_QUESTIONS:
                questionsPanel.refreshData();
                break;
            case CARD_RESPONSES:
                responsesPanel.refreshData();
                break;
            default:
                break;
        }
    }

    private void refreshAllModules() {
        overviewPanel.refreshData();
        formsPanel.refreshTable();
        questionsPanel.refreshData();
        responsesPanel.refreshData();
    }
}
