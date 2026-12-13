package com.feedback.dao;

import com.feedback.model.Question;
import com.feedback.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for the questions table.
 */
public class QuestionDAO {

    public int create(Question question) throws SQLException {
        String sql = "INSERT INTO questions (form_id, question_text, question_type, display_order, is_required) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, question.getFormId());
            ps.setString(2, question.getQuestionText());
            ps.setString(3, question.getQuestionType());
            ps.setInt(4, question.getDisplayOrder());
            ps.setBoolean(5, question.isRequired());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        question.setQuestionId(id);
                        return id;
                    }
                }
            }
        }
        return -1;
    }

    public List<Question> findAll() throws SQLException {
        String sql = "SELECT q.question_id, q.form_id, f.title AS form_title, q.question_text, " +
                     "       q.question_type, q.display_order, q.is_required, q.created_at " +
                     "FROM questions q " +
                     "INNER JOIN feedback_forms f ON q.form_id = f.form_id " +
                     "ORDER BY q.form_id DESC, q.display_order ASC, q.question_id ASC";
        List<Question> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Question> findByFormId(int formId) throws SQLException {
        String sql = "SELECT q.question_id, q.form_id, f.title AS form_title, q.question_text, " +
                     "       q.question_type, q.display_order, q.is_required, q.created_at " +
                     "FROM questions q " +
                     "INNER JOIN feedback_forms f ON q.form_id = f.form_id " +
                     "WHERE q.form_id = ? " +
                     "ORDER BY q.display_order ASC, q.question_id ASC";
        List<Question> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, formId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Question findById(int questionId) throws SQLException {
        String sql = "SELECT q.question_id, q.form_id, f.title AS form_title, q.question_text, " +
                     "       q.question_type, q.display_order, q.is_required, q.created_at " +
                     "FROM questions q " +
                     "INNER JOIN feedback_forms f ON q.form_id = f.form_id " +
                     "WHERE q.question_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Question> search(String keyword) throws SQLException {
        String sql = "SELECT q.question_id, q.form_id, f.title AS form_title, q.question_text, " +
                     "       q.question_type, q.display_order, q.is_required, q.created_at " +
                     "FROM questions q " +
                     "INNER JOIN feedback_forms f ON q.form_id = f.form_id " +
                     "WHERE CAST(q.question_id AS CHAR) LIKE ? OR f.title LIKE ? " +
                     "   OR q.question_text LIKE ? OR q.question_type LIKE ? " +
                     "ORDER BY q.form_id DESC, q.display_order ASC, q.question_id ASC";
        String like = "%" + keyword.trim() + "%";
        List<Question> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean update(Question question) throws SQLException {
        String sql = "UPDATE questions " +
                     "SET form_id = ?, question_text = ?, question_type = ?, display_order = ?, is_required = ? " +
                     "WHERE question_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, question.getFormId());
            ps.setString(2, question.getQuestionText());
            ps.setString(3, question.getQuestionType());
            ps.setInt(4, question.getDisplayOrder());
            ps.setBoolean(5, question.isRequired());
            ps.setInt(6, question.getQuestionId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int questionId) throws SQLException {
        String sql = "DELETE FROM questions WHERE question_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            return ps.executeUpdate() > 0;
        }
    }

    private Question mapRow(ResultSet rs) throws SQLException {
        Question q = new Question();
        q.setQuestionId(rs.getInt("question_id"));
        q.setFormId(rs.getInt("form_id"));
        q.setFormTitle(rs.getString("form_title"));
        q.setQuestionText(rs.getString("question_text"));
        q.setQuestionType(rs.getString("question_type"));
        q.setDisplayOrder(rs.getInt("display_order"));
        q.setRequired(rs.getBoolean("is_required"));
        q.setCreatedAt(rs.getTimestamp("created_at"));
        return q;
    }
}
