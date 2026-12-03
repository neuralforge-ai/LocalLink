package com.example.locallink;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * SCREEN 2: Login. Email + password with validation.
 * Demo account: test@locallink.com / 123456
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etPassword;
    private UserStore store;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        store = new UserStore(this);

        // findViewById connects a view in the XML to a Java variable using its id
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        CheckBox cbShowPassword = findViewById(R.id.cbShowPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        // If we came from Register, the email was sent with putExtra: pre-fill it
        String prefill = getIntent().getStringExtra(Extras.EMAIL);
        if (prefill != null) {
            etEmail.setText(prefill);
        }

        // Show / hide the password when the checkbox changes
        cbShowPassword.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton button, boolean checked) {
                etPassword.setTransformationMethod(checked
                        ? HideReturnsTransformationMethod.getInstance()   // show letters
                        : PasswordTransformationMethod.getInstance());    // show dots
                etPassword.setSelection(etPassword.getText().length());   // keep cursor at the end
            }
        });

        // Login button click (listener written in Java)
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });
    }

    // Validates the inputs, then checks the credentials
    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        // ---- Validation: each check shows an error on the field and stops ----
        if (Validator.isEmpty(email)) {
            etEmail.setError(getString(R.string.error_email_required));
            etEmail.requestFocus();
            return;
        }
        if (!Validator.isValidEmail(email)) {
            etEmail.setError(getString(R.string.error_email_invalid));
            etEmail.requestFocus();
            return;
        }
        if (Validator.isEmpty(password)) {
            etPassword.setError(getString(R.string.error_password_required));
            etPassword.requestFocus();
            return;
        }
        if (!Validator.isValidPassword(password)) {
            etPassword.setError(getString(R.string.error_password_short));
            etPassword.requestFocus();
            return;
        }

        // ---- Check credentials (simulated, no server) ----
        if (store.checkLogin(email, password)) {
            store.setSession(email); // remember who is logged in

            // EXPLICIT INTENT to open the Home screen
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish(); // close Login so Back does not return here
        } else {
            Toast.makeText(this, R.string.error_invalid_credentials, Toast.LENGTH_SHORT).show();
        }
    }

    // Called by android:onClick="goToRegister" in activity_login.xml
    public void goToRegister(View view) {
        startActivity(new Intent(this, RegisterActivity.class));
    }

    // Called by android:onClick="goToForgot" in activity_login.xml
    public void goToForgot(View view) {
        startActivity(new Intent(this, ForgotPasswordActivity.class));
    }
}