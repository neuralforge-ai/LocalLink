package com.example.locallink;

/**
 * Keys (names) used to send data between screens with Intent.putExtra()
 * and to read it back with getStringExtra(). Keeping them here avoids typing mistakes.
 */
public final class Extras {
    public static final String EMAIL = "extra_email";
    public static final String NAME = "extra_name";
    public static final String ROLE = "extra_role";

    private Extras() { } // private constructor: this class is only a holder of constants
}