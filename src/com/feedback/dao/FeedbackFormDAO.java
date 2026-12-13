package com.feedback.dao;

import com.feedback.model.FeedbackForm;
import com.feedback.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for the feedback_forms table.
 */
public class FeedbackFormDAO {
    private static final String LINK_PREFIX = "https://feedback.local/form/";
    private static volatile boolean linkColumnVerified = false;

    public static String buildFormLink(int formId, String courseCode) {
        String safeCode = (courseCode == null ? "FORM" : courseCode.trim().toUpperCase())
                .replaceAll("[^A-Z0-9-]", "");
        return LINK_PREFIX + formId + "-" + safeCode;
    }

    private void ensureFormLinkColumn(Connection conn) throws SQLException {
        if (linkColumnVerified) {
            return;
        }
        synchronized (FeedbackFormDAO.class) {
            if (linkColumnVerified) {
                return;
            }
            try (ResultSet cols = conn.getMetaData().getColumns(conn.getCatalog(), null, "feedback_forms", "form_link")) {
                if (!cols.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate("ALTER TABLE feedback_forms ADD COLUMN form_link VARCHAR(150) UNIQUE NULL AFTER description");
                    }
                }
            }
            String selectNull = "SELECT form_id, course_code FROM feedback_forms WHERE form_link IS NULL OR form_link = ''";
            String updateLink = "UPDATE feedback_forms SET form_link = ? WHERE form_id = ?";
            try (PreparedStatement psSelect = conn.prepareStatement(selectNull);
                 ResultSet rs = psSelect.executeQuery();
                 PreparedStatement psUpdate = conn.prepareStatement(updateLink)) {
                while (rs.next()) {
                    int id = rs.getInt("form_id");
                    String code = rs.getString("course_code");
                    psUpdate.setString(1, buildFormLink(id, code));
                    psUpdate.setInt(2, id);
                    psUpdate.addBatch();
                }
                psUpdate.executeBatch();
            }
            linkColumnVerified = true;
        }
    }

    public int create(FeedbackForm form) throws SQLException {
        String sql = "INSERT INTO feedback_forms (title, course_code, department, semester, description, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            ensureFormLinkColumn(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, form.getTitle());
                ps.setString(2, form.getCourseCode());
                ps.setString(3, form.getDepartment());
                ps.setString(4, form.getSemester());
                ps.setString(5, form.getDescription());
                ps.setString(6, form.getStatus());

                int affected = ps.executeUpdate();
                if (affected > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            int id = keys.getInt(1);
                            String link = buildFormLink(id, form.getCourseCode());
                            form.setFormId(id);
                            form.setFormLink(link);
                            try (PreparedStatement psLink = conn.prepareStatement(
                                    "UPDATE feedback_forms SET form_link = ? WHERE form_id = ?")) {
                                psLink.setString(1, link);
                                psLink.setInt(2, id);
                                psLink.executeUpdate();
                            }
                            return id;
                        }
                    }
                }
            }
        }
        return -1;
    }

    public List<FeedbackForm> findAll() throws SQLException {
        String sql = "SELECT form_id, title, course_code, department, semester, description, form_link, status, created_at, updated_at " +
                     "FROM feedback_forms ORDER BY form_id DESC";
        List<FeedbackForm> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            ensureFormLinkColumn(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<FeedbackForm> findActiveForms() throws SQLException {
        String sql = "SELECT form_id, title, course_code, department, semester, description, form_link, status, created_at, updated_at " +
                     "FROM feedback_forms WHERE status = 'ACTIVE' ORDER BY form_id DESC";
        List<FeedbackForm> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            ensureFormLinkColumn(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public FeedbackForm findById(int formId) throws SQLException {
        String sql = "SELECT form_id, title, course_code, department, semester, description, form_link, status, created_at, updated_at " +
                     "FROM feedback_forms WHERE form_id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            ensureFormLinkColumn(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, formId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs);
                    }
                }
            }
        }
        return null;
    }

    /**
     * Resolves a shared form link (full URL or trailing code like "1-BCS404") to a FeedbackForm.
     */
    public FeedbackForm findByShareLink(String linkInput) throws SQLException {
        if (linkInput == null || linkInput.trim().isEmpty()) {
            return null;
        }
        String trimmed = linkInput.trim();
        String normalizedLink = trimmed.startsWith(LINK_PREFIX) ? trimmed : LINK_PREFIX + trimmed;

        String sql = "SELECT form_id, title, course_code, department, semester, description, form_link, status, created_at, updated_at " +
                     "FROM feedback_forms WHERE LOWER(form_link) = LOWER(?) OR LOWER(form_link) = LOWER(?)";
        try (Connection conn = DBConnection.getConnection()) {
            ensureFormLinkColumn(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, trimmed);
                ps.setString(2, normalizedLink);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs);
                    }
                }
            }
        }
        return null;
    }

    public List<FeedbackForm> search(String keyword) throws SQLException {
        String sql = "SELECT form_id, title, course_code, department, semester, description, form_link, status, created_at, updated_at " +
                     "FROM feedback_forms " +
                     "WHERE CAST(form_id AS CHAR) LIKE ? OR title LIKE ? OR course_code LIKE ? " +
                     "   OR department LIKE ? OR semester LIKE ? OR form_link LIKE ? OR status LIKE ? " +
                     "ORDER BY form_id DESC";
        String like = "%" + keyword.trim() + "%";
        List<FeedbackForm> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            ensureFormLinkColumn(conn);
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

    public boolean update(FeedbackForm form) throws SQLException {
        String updatedLink = buildFormLink(form.getFormId(), form.getCourseCode());
        form.setFormLink(updatedLink);
        String sql = "UPDATE feedback_forms " +
                     "SET title = ?, course_code = ?, department = ?, semester = ?, description = ?, form_link = ?, status = ? " +
                     "WHERE form_id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            ensureFormLinkColumn(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, form.getTitle());
                ps.setString(2, form.getCourseCode());
                ps.setString(3, form.getDepartment());
                ps.setString(4, form.getSemester());
                ps.setString(5, form.getDescription());
                ps.setString(6, updatedLink);
                ps.setString(7, form.getStatus());
                ps.setInt(8, form.getFormId());
                return ps.executeUpdate() > 0;
            }
        }
    }

    public boolean delete(int formId) throws SQLException {
        String sql = "DELETE FROM feedback_forms WHERE form_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, formId);
            return ps.executeUpdate() > 0;
        }
    }

    private FeedbackForm mapRow(ResultSet rs) throws SQLException {
        FeedbackForm form = new FeedbackForm();
        form.setFormId(rs.getInt("form_id"));
        form.setTitle(rs.getString("title"));
        form.setCourseCode(rs.getString("course_code"));
        form.setDepartment(rs.getString("department"));
        form.setSemester(rs.getString("semester"));
        form.setDescription(rs.getString("description"));
        form.setFormLink(rs.getString("form_link"));
        form.setStatus(rs.getString("status"));
        form.setCreatedAt(rs.getTimestamp("created_at"));
        form.setUpdatedAt(rs.getTimestamp("updated_at"));
        return form;
    }
}
