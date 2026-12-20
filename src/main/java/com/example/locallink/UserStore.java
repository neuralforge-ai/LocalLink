package com.example.locallink;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Simulated "backend". There is no real server.
 * Registered users and the login session are saved in SharedPreferences
 * (a small key-value file stored on the phone). One demo account is hardcoded.
 */
public class UserStore {

    // Hardcoded demo account (works without registering)
    public static final String DEMO_EMAIL = "test@locallink.com";
    public static final String DEMO_PASSWORD = "123456";

    // The two account types chosen on the Register screen
    public static final String ROLE_CUSTOMER = "customer";
    public static final String ROLE_PROVIDER = "provider";

    private static final String PREFS = "locallink_prefs";   // name of the preferences file
    private static final String KEY_SESSION = "session_email"; // who is logged in right now

    private final Context context;
    private final SharedPreferences prefs;

    public UserStore(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = this.context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // Builds a unique key per user, for example "password_ali@mail.com"
    private String key(String field, String email) {
        return field + "_" + email.trim().toLowerCase();
    }

    private boolean isDemo(String email) {
        return DEMO_EMAIL.equalsIgnoreCase(email.trim());
    }

    // ---------- ACCOUNTS ----------

    // Does an account with this email exist? (demo account or a registered one)
    public boolean exists(String email) {
        return isDemo(email) || prefs.contains(key("password", email));
    }

    // Saves a new account. Returns false if the email is already used.
    public boolean register(String name, String email, String password, String role) {
        if (exists(email)) {
            return false;
        }
        prefs.edit()
                .putString(key("name", email), name)
                .putString(key("password", email), password)
                .putString(key("role", email), role)
                .apply(); // apply() saves in the background
        return true;
    }

    // Checks email + password. The demo account uses the hardcoded password
    // until it is changed through Reset Password.
    public boolean checkLogin(String email, String password) {
        if (!exists(email)) {
            return false;
        }
        String defaultPassword = isDemo(email) ? DEMO_PASSWORD : null;
        String saved = prefs.getString(key("password", email), defaultPassword);
        return password.equals(saved);
    }

    // Used by Reset Password to save the new password
    public void updatePassword(String email, String newPassword) {
        prefs.edit().putString(key("password", email), newPassword).apply();
    }

    public String getName(String email) {
        String fallback = isDemo(email) ? context.getString(R.string.demo_name) : email;
        return prefs.getString(key("name", email), fallback);
    }

    public String getRole(String email) {
        return prefs.getString(key("role", email), ROLE_CUSTOMER);
    }

    // ---------- SESSION (who is logged in) ----------

    public void setSession(String email) {
        prefs.edit().putString(KEY_SESSION, email.trim().toLowerCase()).apply();
    }

    // Returns the logged-in email, or null if nobody is logged in
    public String getSessionEmail() {
        return prefs.getString(KEY_SESSION, null);
    }

    public void logout() {
        prefs.edit().remove(KEY_SESSION).apply();
    }
}