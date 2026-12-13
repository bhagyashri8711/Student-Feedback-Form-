package com.feedback.util;

import java.util.regex.Pattern;

/**
 * Input validation helpers for forms, questions, student submissions, and responses.
 */
public final class ValidationUtil {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern COURSE_CODE_PATTERN =
            Pattern.compile("^[A-Za-z0-9-]{2,30}$");
    private static final Pattern STUDENT_NAME_PATTERN =
            Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,119}$");
    private static final Pattern STUDENT_ID_ALLOWED =
            Pattern.compile("^[A-Za-z0-9-]{2,40}$");
    private static final Pattern HAS_ALPHANUM = Pattern.compile(".*[A-Za-z0-9].*");
    private static final Pattern HAS_DIGIT = Pattern.compile(".*[0-9].*");

    private ValidationUtil() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static String requireNonEmpty(String value, String fieldName, int maxLength) {
        if (isBlank(value)) {
            throw new IllegalArgumentException(fieldName + " is required and cannot be empty.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new IllegalArgumentException(
                    fieldName + " must not exceed " + maxLength + " characters.");
        }
        return trimmed;
    }

    public static String validateStudentName(String value) {
        String name = requireNonEmpty(value, "Student Name", 120);
        if (HAS_DIGIT.matcher(name).matches() || !STUDENT_NAME_PATTERN.matcher(name).matches()) {
            throw new IllegalArgumentException(
                    "Student Name must contain only letters and spaces (numbers like '1234' are not allowed).");
        }
        return name;
    }

    public static String validateStudentId(String value) {
        String id = requireNonEmpty(value, "Student ID", 40).toUpperCase();
        if (!STUDENT_ID_ALLOWED.matcher(id).matches() || !HAS_ALPHANUM.matcher(id).matches()) {
            throw new IllegalArgumentException(
                    "Student ID can contain only letters, numbers, or hyphens (2-40 characters, e.g., 1234, ABCD, or 2JR24CS023).");
        }
        return id;
    }

    public static String validateCourseCode(String value) {
        String code = requireNonEmpty(value, "Course Code", 30);
        if (!COURSE_CODE_PATTERN.matcher(code).matches()) {
            throw new IllegalArgumentException(
                    "Course Code must contain only letters, numbers, or hyphens (2-30 characters).");
        }
        return code.toUpperCase();
    }

    public static String validateOptionalEmail(String value) {
        if (isBlank(value)) {
            return "";
        }
        String trimmed = value.trim();
        if (trimmed.length() > 120 || !EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Please enter a valid Student Email address (e.g., student@college.edu).");
        }
        return trimmed;
    }

    public static int parsePositiveInt(String value, String fieldName, int min, int max) {
        if (isBlank(value)) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        try {
            int parsed = Integer.parseInt(value.trim());
            if (parsed < min || parsed > max) {
                throw new IllegalArgumentException(
                        fieldName + " must be between " + min + " and " + max + ".");
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a valid whole number.");
        }
    }
}
