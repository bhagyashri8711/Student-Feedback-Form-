package com.feedback.ui;

import com.feedback.model.FeedbackForm;
import com.feedback.util.Theme;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * Dedicated window for Students accessing a shared Feedback Form link.
 * Restricts access strictly to filling out and submitting the shared form.
 */
public class StudentPortalFrame extends JFrame {

    public StudentPortalFrame(FeedbackForm sharedForm, String studentId, String studentName, String studentEmail) {
        setTitle("Student Feedback Portal - " + sharedForm.getTitle());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 740);
        setMinimumSize(new Dimension(840, 620));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG_CANVAS);

        // Top Navy Blue Header Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Theme.SIDEBAR_BG);
        topBar.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

        JPanel leftInfo = new JPanel();
        leftInfo.setOpaque(false);
        leftInfo.setLayout(new BoxLayout(leftInfo, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("STUDENT FEEDBACK PORTAL");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JLabel studentMeta = new JLabel(
                "Student: " + studentName + " (" + studentId + ")   |   Form: " +
                sharedForm.getTitle() + " [" + sharedForm.getCourseCode() + "]");
        studentMeta.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        studentMeta.setForeground(new Color(147, 197, 253));

        leftInfo.add(title);
        leftInfo.add(studentMeta);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        rightActions.setOpaque(false);
        JButton signOutBtn = Theme.createButton("Sign Out", new Color(185, 28, 28));
        signOutBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        rightActions.add(signOutBtn);

        topBar.add(leftInfo, BorderLayout.WEST);
        topBar.add(rightActions, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // Student Feedback Panel locked to the shared form & logged-in student
        StudentFeedbackPanel feedbackPanel = new StudentFeedbackPanel(null);
        feedbackPanel.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        feedbackPanel.configureStudentSession(sharedForm, studentId, studentName, studentEmail);

        root.add(feedbackPanel, BorderLayout.CENTER);
        setContentPane(root);
    }
}
