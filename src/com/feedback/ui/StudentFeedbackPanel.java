package com.feedback.ui;

import com.feedback.dao.FeedbackFormDAO;
import com.feedback.dao.QuestionDAO;
import com.feedback.dao.ResponseDAO;
import com.feedback.model.FeedbackForm;
import com.feedback.model.Question;
import com.feedback.model.Response;
import com.feedback.util.Theme;
import com.feedback.util.ValidationUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

/**
 * Interactive Student Feedback submission module.
 * Loads active feedback forms and their questions directly from MySQL and stores
 * submitted student responses permanently in the responses table.
 */
public class StudentFeedbackPanel extends JPanel {
    private final FeedbackFormDAO formDAO = new FeedbackFormDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final ResponseDAO responseDAO = new ResponseDAO();
    private final Runnable onDataChanged;

    private final JComboBox<FeedbackForm> activeFormCombo = new JComboBox<>();
    private final JTextField studentIdField = Theme.createTextField();
    private final JTextField studentNameField = Theme.createTextField();
    private final JTextField studentEmailField = Theme.createTextField();

    private final JPanel questionsContainer = new JPanel();
    private final List<QuestionInputHolder> inputHolders = new ArrayList<>();
    private final JButton reloadFormBtn = Theme.createOutlineButton("Load Form Questions");
    private ButtonGroup semesterGroup;
    private boolean lockedSession = false;

    public StudentFeedbackPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG_CANVAS);

        // Header
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel hTitle = new JLabel("Student Feedback Portal");
        hTitle.setFont(Theme.FONT_TITLE);
        hTitle.setForeground(Theme.PRIMARY_DARK);
        JLabel hSub = new JLabel("Select an active feedback form, answer all required questions, and save responses to MySQL");
        hSub.setFont(Theme.FONT_SUBTITLE);
        hSub.setForeground(Theme.TEXT_SECONDARY);
        header.add(hTitle);
        header.add(hSub);
        add(header, BorderLayout.NORTH);

        // Student Details + Form Selector Card
        JPanel topCard = Theme.createCard();
        topCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Theme.styleComboBox(activeFormCombo);

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0.12; topCard.add(Theme.createFieldLabel("Active Form *"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.63; gbc.gridwidth = 3; topCard.add(activeFormCombo, gbc);
        gbc.gridwidth = 1;
        gbc.gridx = 4; gbc.weightx = 0.25; gbc.gridwidth = 2; topCard.add(reloadFormBtn, gbc);
        gbc.gridwidth = 1;

        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0.12; topCard.add(Theme.createFieldLabel("Student ID *"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.21; topCard.add(studentIdField, gbc);
        gbc.gridx = 2; gbc.weightx = 0.12; topCard.add(Theme.createFieldLabel("Student Name *"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.22; topCard.add(studentNameField, gbc);
        gbc.gridx = 4; gbc.weightx = 0.11; topCard.add(Theme.createFieldLabel("Email"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.22; topCard.add(studentEmailField, gbc);

        // Dynamic Questions Card
        JPanel questionsCard = Theme.createCard();
        questionsCard.setLayout(new BorderLayout(0, 10));

        JLabel qHeader = new JLabel("Survey Questions");
        qHeader.setFont(Theme.FONT_SECTION);
        qHeader.setForeground(Theme.PRIMARY_DARK);
        questionsCard.add(qHeader, BorderLayout.NORTH);

        questionsContainer.setLayout(new BoxLayout(questionsContainer, BoxLayout.Y_AXIS));
        questionsContainer.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(questionsContainer);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        questionsCard.add(scrollPane, BorderLayout.CENTER);

        JPanel footerBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footerBar.setBackground(Theme.CARD_BG);
        JButton clearBtn = Theme.createButton("Clear", Theme.NEUTRAL_SLATE);
        JButton submitBtn = Theme.createButton("Submit Feedback", Theme.SUCCESS_GREEN);
        footerBar.add(clearBtn);
        footerBar.add(submitBtn);
        questionsCard.add(footerBar, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.add(topCard, BorderLayout.NORTH);
        body.add(questionsCard, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        activeFormCombo.addActionListener(e -> loadQuestionsForSelectedForm());
        reloadFormBtn.addActionListener(e -> refreshData());
        clearBtn.addActionListener(e -> clearAll());
        submitBtn.addActionListener(e -> onSubmitFeedback());
    }

    public void configureStudentSession(FeedbackForm sharedForm, String studentId,
                                        String studentName, String studentEmail) {
        this.lockedSession = true;
        activeFormCombo.removeAllItems();
        activeFormCombo.addItem(sharedForm);
        activeFormCombo.setSelectedItem(sharedForm);
        activeFormCombo.setEnabled(false);
        reloadFormBtn.setVisible(false);

        studentIdField.setText(studentId);
        studentIdField.setEditable(false);
        studentIdField.setBackground(Theme.BG_CANVAS);

        studentNameField.setText(studentName);
        studentNameField.setEditable(false);
        studentNameField.setBackground(Theme.BG_CANVAS);

        studentEmailField.setText(studentEmail == null ? "" : studentEmail);
        studentEmailField.setEditable(false);
        studentEmailField.setBackground(Theme.BG_CANVAS);

        loadQuestionsForSelectedForm();
    }

    public void refreshData() {
        if (lockedSession) {
            loadQuestionsForSelectedForm();
            return;
        }
        try {
            FeedbackForm current = (FeedbackForm) activeFormCombo.getSelectedItem();
            int prevId = current != null ? current.getFormId() : -1;

            activeFormCombo.removeAllItems();
            List<FeedbackForm> forms = formDAO.findActiveForms();
            for (FeedbackForm f : forms) {
                activeFormCombo.addItem(f);
                if (f.getFormId() == prevId) {
                    activeFormCombo.setSelectedItem(f);
                }
            }
            loadQuestionsForSelectedForm();
        } catch (SQLException ex) {
            Theme.showError(this, "Failed to load active feedback forms:\n" + ex.getMessage());
        }
    }

    private void loadQuestionsForSelectedForm() {
        questionsContainer.removeAll();
        inputHolders.clear();
        semesterGroup = null;

        FeedbackForm selected = (FeedbackForm) activeFormCombo.getSelectedItem();
        if (selected == null) {
            JLabel empty = new JLabel("No ACTIVE feedback forms found. Create an ACTIVE form in Feedback Forms first.");
            empty.setFont(Theme.FONT_BODY);
            empty.setForeground(Theme.TEXT_SECONDARY);
            empty.setBorder(BorderFactory.createEmptyBorder(20, 14, 20, 14));
            questionsContainer.add(empty);
            questionsContainer.revalidate();
            questionsContainer.repaint();
            return;
        }

        try {
            List<Question> questions = questionDAO.findByFormId(selected.getFormId());
            if (questions.isEmpty()) {
                JLabel empty = new JLabel("This form currently has no questions. Add questions in the Questions module.");
                empty.setFont(Theme.FONT_BODY);
                empty.setForeground(Theme.TEXT_SECONDARY);
                empty.setBorder(BorderFactory.createEmptyBorder(20, 14, 20, 14));
                questionsContainer.add(empty);
            } else {
                questionsContainer.add(createSemesterCard(selected.getSemester()));
                questionsContainer.add(Box.createVerticalStrut(10));
                int index = 1;
                for (Question q : questions) {
                    QuestionInputHolder holder = createQuestionCard(index++, q);
                    inputHolders.add(holder);
                    questionsContainer.add(holder.panel);
                    questionsContainer.add(Box.createVerticalStrut(10));
                }
            }
        } catch (SQLException ex) {
            Theme.showError(this, "Error loading questions for form #" + selected.getFormId() + ":\n" + ex.getMessage());
        }

        questionsContainer.revalidate();
        questionsContainer.repaint();
    }

    private JPanel createSemesterCard(String formSemester) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("SEMESTER *");
        title.setFont(Theme.FONT_LABEL);
        title.setForeground(Theme.PRIMARY_DARK);
        card.add(title, BorderLayout.NORTH);

        JPanel optionsPanel = new JPanel();
        optionsPanel.setOpaque(false);
        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));

        semesterGroup = new ButtonGroup();
        String[] labels = {
                "Sem 1 (1ST)", "Sem 2 (2ND)", "Sem 3 (3RD)",
                "Sem 4 (4TH)", "Sem 5 (5TH)", "Sem 6 (6TH)", "Sem 7 (7TH)"
        };
        String[] values = {"Sem 1", "Sem 2", "Sem 3", "Sem 4", "Sem 5", "Sem 6", "Sem 7"};
        String normalizedFormSem = formSemester == null ? "" : formSemester.trim().toLowerCase();

        for (int i = 0; i < labels.length; i++) {
            JRadioButton rb = new JRadioButton(labels[i]);
            rb.setActionCommand(values[i]);
            rb.setOpaque(false);
            rb.setFont(Theme.FONT_BODY);
            rb.setForeground(Theme.TEXT_PRIMARY);
            rb.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
            if (!normalizedFormSem.contains("all")
                    && (normalizedFormSem.equals(values[i].toLowerCase())
                    || normalizedFormSem.contains(String.valueOf(i + 1)))) {
                rb.setSelected(true);
            }
            semesterGroup.add(rb);
            optionsPanel.add(rb);
        }

        card.add(optionsPanel, BorderLayout.CENTER);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        return card;
    }

    private QuestionInputHolder createQuestionCard(int number, Question q) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Theme.ROW_ALT);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 175));

        String reqMark = q.isRequired() ? " *" : " (Optional)";
        JLabel qLabel = new JLabel("Q" + number + ". " + q.getQuestionText() + reqMark + "  [" + q.getQuestionType() + "]");
        qLabel.setFont(Theme.FONT_LABEL);
        qLabel.setForeground(Theme.PRIMARY_DARK);
        card.add(qLabel, BorderLayout.NORTH);

        QuestionInputHolder holder = new QuestionInputHolder(q, card);

        if ("RATING".equals(q.getQuestionType())) {
            JPanel ratingRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 2));
            ratingRow.setOpaque(false);
            ButtonGroup group = new ButtonGroup();
            String[] labels = {"1 - Poor", "2 - Fair", "3 - Good", "4 - Very Good", "5 - Excellent"};
            for (int i = 0; i < labels.length; i++) {
                JRadioButton rb = new JRadioButton(labels[i]);
                rb.setActionCommand(String.valueOf(i + 1));
                rb.setOpaque(false);
                rb.setFont(Theme.FONT_BODY);
                rb.setForeground(Theme.TEXT_PRIMARY);
                group.add(rb);
                ratingRow.add(rb);
            }
            holder.buttonGroup = group;
            card.add(ratingRow, BorderLayout.CENTER);
        } else if ("YES_NO".equals(q.getQuestionType())) {
            JPanel ynRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 2));
            ynRow.setOpaque(false);
            ButtonGroup group = new ButtonGroup();
            JRadioButton yesBtn = new JRadioButton("Yes");
            yesBtn.setActionCommand("Yes");
            yesBtn.setOpaque(false);
            yesBtn.setFont(Theme.FONT_BODY);

            JRadioButton noBtn = new JRadioButton("No");
            noBtn.setActionCommand("No");
            noBtn.setOpaque(false);
            noBtn.setFont(Theme.FONT_BODY);

            group.add(yesBtn);
            group.add(noBtn);
            ynRow.add(yesBtn);
            ynRow.add(noBtn);
            holder.buttonGroup = group;
            card.add(ynRow, BorderLayout.CENTER);
        } else {
            JTextArea textArea = Theme.createTextArea(3);
            holder.textArea = textArea;
            card.add(Theme.wrapTextArea(textArea), BorderLayout.CENTER);
        }

        return holder;
    }

    private void onSubmitFeedback() {
        FeedbackForm selectedForm = (FeedbackForm) activeFormCombo.getSelectedItem();
        if (selectedForm == null) {
            Theme.showError(this, "No active feedback form selected.");
            return;
        }
        if (inputHolders.isEmpty()) {
            Theme.showError(this, "The selected feedback form has no questions to submit.");
            return;
        }

        try {
            String studentId = ValidationUtil.validateStudentId(studentIdField.getText());
            String studentName = ValidationUtil.validateStudentName(studentNameField.getText());
            String studentEmail = ValidationUtil.validateOptionalEmail(studentEmailField.getText());
            String studentSemester = getSelectedCommand(semesterGroup);
            if (studentSemester == null) {
                throw new IllegalArgumentException("Please select your Semester (Sem 1 to Sem 7).");
            }

            List<Response> batch = new ArrayList<>();
            for (int i = 0; i < inputHolders.size(); i++) {
                QuestionInputHolder h = inputHolders.get(i);
                Question q = h.question;
                Response r = new Response();
                r.setFormId(selectedForm.getFormId());
                r.setQuestionId(q.getQuestionId());
                r.setStudentId(studentId);
                r.setStudentName(studentName);
                r.setStudentEmail(studentEmail);
                r.setStudentSemester(studentSemester);

                if ("RATING".equals(q.getQuestionType())) {
                    String cmd = getSelectedCommand(h.buttonGroup);
                    if (cmd == null) {
                        if (q.isRequired()) {
                            throw new IllegalArgumentException("Please select a rating for Question #" + (i + 1) + ".");
                        }
                        continue;
                    }
                    int rating = Integer.parseInt(cmd);
                    r.setRatingValue(rating);
                    r.setAnswerText("Rating: " + rating + "/5");
                } else if ("YES_NO".equals(q.getQuestionType())) {
                    String cmd = getSelectedCommand(h.buttonGroup);
                    if (cmd == null) {
                        if (q.isRequired()) {
                            throw new IllegalArgumentException("Please select Yes or No for Question #" + (i + 1) + ".");
                        }
                        continue;
                    }
                    r.setRatingValue(null);
                    r.setAnswerText(cmd);
                } else {
                    String ans = h.textArea.getText() == null ? "" : h.textArea.getText().trim();
                    if (ans.isEmpty()) {
                        if (q.isRequired()) {
                            throw new IllegalArgumentException("Please provide an answer for Question #" + (i + 1) + ".");
                        }
                        continue;
                    }
                    r.setRatingValue(null);
                    r.setAnswerText(ans);
                }
                batch.add(r);
            }

            if (batch.isEmpty()) {
                throw new IllegalArgumentException("Please answer at least one question before submitting.");
            }

            responseDAO.submitBatch(batch);
            clearAnswersOnly();
            if (onDataChanged != null) {
                onDataChanged.run();
            }
            Theme.showSuccess(this, "Thank you! " + batch.size() + " feedback response(s) saved permanently to MySQL.");
        } catch (IllegalArgumentException ex) {
            Theme.showError(this, ex.getMessage());
        } catch (SQLException ex) {
            Theme.showError(this, "Database error while submitting feedback:\n" + ex.getMessage());
        }
    }

    private String getSelectedCommand(ButtonGroup group) {
        if (group == null || group.getSelection() == null) {
            return null;
        }
        return group.getSelection().getActionCommand();
    }

    private void clearAnswersOnly() {
        if (!lockedSession) {
            studentIdField.setText("");
            studentNameField.setText("");
            studentEmailField.setText("");
        }
        if (semesterGroup != null) {
            semesterGroup.clearSelection();
        }
        for (QuestionInputHolder h : inputHolders) {
            if (h.buttonGroup != null) {
                h.buttonGroup.clearSelection();
                Enumeration<javax.swing.AbstractButton> btns = h.buttonGroup.getElements();
                while (btns.hasMoreElements()) {
                    btns.nextElement().setSelected(false);
                }
            }
            if (h.textArea != null) {
                h.textArea.setText("");
            }
        }
    }

    private void clearAll() {
        clearAnswersOnly();
    }

    private static final class QuestionInputHolder {
        final Question question;
        final JPanel panel;
        ButtonGroup buttonGroup;
        JTextArea textArea;

        QuestionInputHolder(Question question, JPanel panel) {
            this.question = question;
            this.panel = panel;
        }
    }
}
