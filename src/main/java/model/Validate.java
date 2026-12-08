package model;

import java.time.LocalDate;

/** Shared validation helpers for the model classes (same package only). */
final class Validate {
    private Validate() {}

    static int positive(String field, int value) {
        if (value <= 0) throw new IllegalArgumentException(field + " must be positive");
        return value;
    }

    /** For nullable foreign keys: null is allowed, otherwise must be positive. */
    static Integer positiveOrNull(String field, Integer value) {
        if (value != null && value <= 0) throw new IllegalArgumentException(field + " must be positive");
        return value;
    }

    /** NOT NULL text column with max length. */
    static String required(String field, String value, int max) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(field + " is required");
        if (value.length() > max) throw new IllegalArgumentException(field + " exceeds " + max + " characters");
        return value;
    }

    /** NULL-able text column with max length. */
    static String optional(String field, String value, int max) {
        if (value != null && value.length() > max) throw new IllegalArgumentException(field + " exceeds " + max + " characters");
        return value;
    }

    static <T> T notNull(String field, T value) {
        if (value == null) throw new IllegalArgumentException(field + " is required");
        return value;
    }

    /** Mirrors CHECK (date IS NULL OR date <= today). */
    static LocalDate notFuture(String field, LocalDate value) {
        if (value != null && value.isAfter(LocalDate.now())) throw new IllegalArgumentException(field + " cannot be in the future");
        return value;
    }
}
