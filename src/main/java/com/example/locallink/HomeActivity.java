package com.example.locallink;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * SCREEN 6: Home. Shows the service categories as cards in a GridLayout.
 */
public class HomeActivity extends AppCompatActivity {

    private static final String TAG = "HomeActivity"; // tag used in Logcat messages

    private String email;
    private String name;
    private String role;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        Log.d(TAG, "onCreate");

        // Who is logged in?
        UserStore store = new UserStore(this);
        email = store.getSessionEmail();
        if (email == null) {
            // Nobody logged in: send back to Login
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        name = store.getName(email);
        role = store.getRole(email);

        // Show "Hello, <name>"
        TextView tvGreeting = findViewById(R.id.tvGreeting);
        tvGreeting.setText(getString(R.string.greeting, name));
    }

    // Called by android:onClick="onCategoryClick" on every category card
    public void onCategoryClick(View view) {
        ViewGroup card = (ViewGroup) view;
        TextView label = (TextView) card.getChildAt(1);
        String category = label.getText().toString();

        if (category.equalsIgnoreCase("Favourites")) {
            startActivity(new Intent(this, MainActivity.class));   // favourites tab lives there
            return;
        }
        Intent i = new Intent(this, CategoryActivity.class);
        i.putExtra("category", category);
        startActivity(i);
    }
    // Called by android:onClick="openProfile" on the profile button
    public void openProfile(View view) {
        // EXPLICIT INTENT + putExtra: send user data to the Profile screen
        Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
        intent.putExtra(Extras.NAME, name);
        intent.putExtra(Extras.EMAIL, email);
        intent.putExtra(Extras.ROLE, role);
        startActivity(intent);
    }

    // ---- Activity lifecycle callbacks: each one writes a message to Logcat ----
    @Override protected void onStart()   { super.onStart();   Log.d(TAG, "onStart"); }   // screen becoming visible
    @Override protected void onResume()  { super.onResume();  Log.d(TAG, "onResume"); }  // screen active, user can interact
    @Override protected void onPause()   { super.onPause();   Log.d(TAG, "onPause"); }   // another screen is coming in front
    @Override protected void onStop()    { super.onStop();    Log.d(TAG, "onStop"); }    // screen no longer visible
    @Override protected void onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy"); } // screen removed from memory
}