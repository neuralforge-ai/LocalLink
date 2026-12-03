package com.example.locallink;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

/**
 * SCREEN 1: Splash.
 * Shows the logo and name for 2.5 seconds, then opens Login
 * (or Home if the user is already logged in).
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 2500; // 2.5 seconds

    // Handler lets us run code after a delay
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash); // load the Splash layout

        // Run this code after 2.5 seconds
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                UserStore store = new UserStore(SplashActivity.this);

                // If someone is logged in go to Home, otherwise go to Login
                Class<?> next = (store.getSessionEmail() != null)
                        ? MainActivity.class
                        : LoginActivity.class;

                // EXPLICIT INTENT: names the exact Activity to open
                startActivity(new Intent(SplashActivity.this, next));
                finish(); // close Splash so Back does not return to it
            }
        }, SPLASH_DELAY_MS);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cancel the timer if the screen is closed early (prevents problems)
        handler.removeCallbacksAndMessages(null);
    }
}