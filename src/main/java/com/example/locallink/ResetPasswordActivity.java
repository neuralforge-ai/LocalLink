package com.example.locallink;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * SCREEN 5: Reset Password. New password + confirm password, with validation.
 */
public class ResetPasswordActivity extends AppCompatActivity {

    private EditText etNew;
    private EditText etConfirm;
    private String email;
    private UserStore store;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        store = new UserStore(this);

        // Read the email sent by ForgotPasswordActivity (putExtra / getStringExtra)
        email = getIntent().getStringExtra(Extras.EMAIL);
        if (email == null) {
            email = UserStore.DEMO_EMAIL; // safe fallback
        }

        // Fill the subtitle: "Choose a new password for <email>"
        TextView tvSubtitle = findViewById(R.id.tvResetSubtitle);
        tvSubtitle.setText(getString(R.string.reset_subtitle, email));

        etNew = findViewById(R.id.etNewPassword);
        etConfirm = findViewById(R.id.etConfirmPassword);
        Button btnReset = findViewById(R.id.btnResetPassword);

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptReset();
            }
        });
    }

    private void attemptReset() {
        String password = etNew.getText().toString();
        String confirm = etConfirm.getText().toString();

        // ---- Validation ----
        if (Validator.isEmpty(password)) {
            etNew.setError(getString(R.string.error_password_required));
            etNew.requestFocus();
            return;
        }
        if (!Validator.isValidPassword(password)) {
            etNew.setError(getString(R.string.error_password_short));
            etNew.requestFocus();
            return;
        }
        if (Validator.isEmpty(confirm)) {
            etConfirm.setError(getString(R.string.error_confirm_required));
            etConfirm.requestFocus();
            return;
        }
        if (!password.equals(confirm)) {
            etConfirm.setError(getString(R.string.error_password_mismatch));
            etConfirm.requestFocus();
            return;
        }

        // Save the new password and go back to Login
        store.updatePassword(email, password);
        Toast.makeText(this, R.string.toast_password_updated, Toast.LENGTH_SHORT).show();
        openLoginFresh();
    }

    // Called by android:onClick="goToLogin" in activity_reset_password.xml
    public void goToLogin(View view) {
        openLoginFresh();
    }

    // Opens Login and clears all earlier screens from the back stack
    private void openLoginFresh() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.putExtra(Extras.EMAIL, email);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}