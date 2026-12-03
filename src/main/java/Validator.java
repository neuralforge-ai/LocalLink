package com.example.locallink;

import android.util.Patterns;

/**
 * Helper class with the input-validation rules.
 * Every form (Login, Register, Forgot, Reset) uses these methods.
 */
public final class Validator {

    private Validator() { }

    // true if the text is null, empty, or only spaces
    public static boolean isEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }

    // true if the text looks like an email address (uses Android's built-in pattern)
    public static boolean isValidEmail(String email) {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    // true if the password has at least 6 characters
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }
}