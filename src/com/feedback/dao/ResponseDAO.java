package com.feedback.dao;

import com.feedback.model.DashboardStats;
import com.feedback.model.Response;
import com.feedback.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for the responses table and dashboard aggregate queries.
 */
public class ResponseDAO {
    private static volatile boolean semesterColumnVerified = false;

    private void ensureSemesterColumn(Connection conn) throws SQLException {
        if (semesterColumnVerified) {
            return;
        }
        synchronized (ResponseDAO.class) {
            if (semesterColumnVerified) {
                return;
            }
            try (ResultSet cols = conn.getMetaData().getColumns(conn.getCatalog(), null, "responses", "student_semester")) {
                if (!cols.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate("ALTER TABLE responses ADD COLUMN student_semester VARCHAR(30) NULL AFTER student_email");
                    }
                }
            }
            semesterColumnVerified = true;
        }
    }

    public int create(Response response) throws SQLException {
        String sql = "INSERT INTO responses (form_id, question_id, student_id, student_name, student_email, student_semester, rating_value, answer_text) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            ensureSemesterColumn(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                bindInsertOrUpdate(ps, response);
                int affected = ps.executeUpdate();
                if (affected > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            int id = keys.getInt(1);
                            response.setResponseId(id);
                            return id;
                        }
                    }
                }
            }
        }
        return -1;
    }

    /**
     * Submits a batch of student feedback answers inside a single database transaction.
     */
    public void submitBatch(List<Response> responses) throws SQLException {
        String sql = "INSERT INTO responses (form_id, question_id, student_id, student_name, student_email, student_semester, rating_value, answer_text) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            ensureSemesterColumn(conn);
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Response response : responses) {
                    bindInsertOrUpdate(ps, response);
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(originalAutoCommit);
            }
        }
    }

    public List<Response> findAll() throws SQLException {
        String sql = "SELECT r.response_id, r.form_id, f.title AS form_title, " +
                     "       r.question_id, q.question_text, " +
                     "       r.student_id, r.student_name, r.student_email, r.student_semester, " +
                     "       r.rating_value, r.answer_text, r.submitted_at " +
                     "FROM responses r " +
                     "INNER JOIN feedback_forms f ON r.form_id = f.form_id " +
                     "INNER JOIN questions q ON r.question_id = q.question_id " +
                     "ORDER BY r.response_id DESC";
        List<Response> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            ensureSemesterColumn(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Response findById(int responseId) throws SQLException {
        String sql = "SELECT r.response_id, r.form_id, f.title AS form_title, " +
                     "       r.question_id, q.question_text, " +
                     "       r.student_id, r.student_name, r.student_email, r.student_semester, " +
                     "       r.rating_value, r.answer_text, r.submitted_at " +
                     "FROM responses r " +
                     "INNER JOIN feedback_forms f ON r.form_id = f.form_id " +
                     "INNER JOIN questions q ON r.question_id = q.question_id " +
                     "WHERE r.response_id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            ensureSemesterColumn(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, responseId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs);
                    }
                }
            }
        }
        return null;
    }

    public List<Response> search(String keyword) throws SQLException {
        String sql = "SELECT r.response_id, r.form_id, f.title AS form_title, " +
                     "       r.question_id, q.question_text, " +
                     "       r.student_id, r.student_name, r.student_email, r.student_semester, " +
                     "       r.rating_value, r.answer_text, r.submitted_at " +
                     "FROM responses r " +
                     "INNER JOIN feedback_forms f ON r.form_id = f.form_id " +
                     "INNER JOIN questions q ON r.question_id = q.question_id " +
                     "WHERE CAST(r.response_id AS CHAR) LIKE ? OR f.title LIKE ? " +
                     "   OR q.question_text LIKE ? OR r.student_id LIKE ? " +
                     "   OR r.student_name LIKE ? OR r.student_semester LIKE ? OR r.answer_text LIKE ? " +
                     "ORDER BY r.response_id DESC";
        String like = "%" + keyword.trim() + "%";
        List<Response> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            ensureSemesterColumn(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (int i = 1; i <= 7; i++) {
                    ps.setString(i, like);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapRow(rs));
                    }
                }
            }
        }
        return list;
    }

    public boolean update(Response response) throws SQLException {
        String sql = "UPDATE responses " +
                     "SET form_id = ?, question_id = ?, student_id = ?, student_name = ?, " +
                     "    student_email = ?, student_semester = ?, rating_value = ?, answer_text = ? " +
                     "WHERE response_id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            ensureSemesterColumn(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                bindInsertOrUpdate(ps, response);
                ps.setInt(9, response.getResponseId());
                return ps.executeUpdate() > 0;
            }
        }
    }

    public boolean delete(int responseId) throws SQLException {
        String sql = "DELETE FROM responses WHERE response_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, responseId);
            return ps.executeUpdate() > 0;
        }
    }

    public DashboardStats fetchDashboardStats() throws SQLException {
        DashboardStats stats = new DashboardStats();
        String sql = "SELECT " +
                     "  (SELECT COUNT(*) FROM feedback_forms) AS total_forms, " +
                     "  (SELECT COUNT(*) FROM feedback_forms WHERE status = 'ACTIVE') AS active_forms, " +
                     "  (SELECT COUNT(*) FROM questions) AS total_questions, " +
                     "  (SELECT COUNT(*) FROM responses) AS total_responses, " +
                     "  (SELECT COALESCE(AVG(rating_value), 0) FROM responses WHERE rating_value IS NOT NULL) AS avg_rating";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                stats.setTotalForms(rs.getInt("total_forms"));
                stats.setActiveForms(rs.getInt("active_forms"));
                stats.setTotalQuestions(rs.getInt("total_questions"));
                stats.setTotalResponses(rs.getInt("total_responses"));
                stats.setAverageRating(rs.getDouble("avg_rating"));
            }
        }
        return stats;
    }

    private void bindInsertOrUpdate(PreparedStatement ps, Response r) throws SQLException {
        ps.setInt(1, r.getFormId());
        ps.setInt(2, r.getQuestionId());
        ps.setString(3, r.getStudentId());
        ps.setString(4, r.getStudentName());
        ps.setString(5, r.getStudentEmail());
        if (r.getStudentSemester() == null || r.getStudentSemester().trim().isEmpty()) {
            ps.setNull(6, Types.VARCHAR);
        } else {
            ps.setString(6, r.getStudentSemester().trim());
        }
        if (r.getRatingValue() == null) {
            ps.setNull(7, Types.INTEGER);
        } else {
            ps.setInt(7, r.getRatingValue());
        }
        ps.setString(8, r.getAnswerText());
    }

    private Response mapRow(ResultSet rs) throws SQLException {
        Response r = new Response();
        r.setResponseId(rs.getInt("response_id"));
        r.setFormId(rs.getInt("form_id"));
        r.setFormTitle(rs.getString("form_title"));
        r.setQuestionId(rs.getInt("question_id"));
        r.setQuestionText(rs.getString("question_text"));
        r.setStudentId(rs.getString("student_id"));
        r.setStudentName(rs.getString("student_name"));
        r.setStudentEmail(rs.getString("student_email"));
        r.setStudentSemester(rs.getString("student_semester"));
        int rating = rs.getInt("rating_value");
        r.setRatingValue(rs.wasNull() ? null : rating);
        r.setAnswerText(rs.getString("answer_text"));
        r.setSubmittedAt(rs.getTimestamp("submitted_at"));
        return r;
    }
}
