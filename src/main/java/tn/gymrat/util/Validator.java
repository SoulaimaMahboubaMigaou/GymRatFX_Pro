package tn.gymrat.util;

import tn.gymrat.exception.ValidationException;

public final class Validator {
    private Validator() {}

    public static void notBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " est obligatoire.");
        }
    }

    public static void maxLen(String value, int max, String fieldName) {
        if (value != null && value.length() > max) {
            throw new ValidationException(fieldName + " ne doit pas dépasser " + max + " caractères.");
        }
    }
}
