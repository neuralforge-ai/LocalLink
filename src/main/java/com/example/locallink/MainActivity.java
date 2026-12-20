package com.example.locallink;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.Executors;

/** Hub screen: Navigation Drawer + Options Menu + Tabs (All / Favourites). */
public class MainActivity extends AppCompatActivity {
    private DrawerLayout drawer;
    private ViewPager2 pager;
    private ProviderListFragment allFrag, favFrag;
    private DbHelper db;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        db = new DbHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // NAVIGATION DRAWER
        drawer = findViewById(R.id.drawerLayout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawer, toolbar,
                R.string.drawer_open, R.string.drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();
        NavigationView nav = findViewById(R.id.navView);
        nav.setNavigationItemSelectedListener(this::onDrawerItem);

        // TABS
        allFrag = ProviderListFragment.newInstance(false);
        favFrag = ProviderListFragment.newInstance(true);
        pager = findViewById(R.id.viewPager);
        pager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull @Override public Fragment createFragment(int p) { return p == 0 ? allFrag : favFrag; }
            @Override public int getItemCount() { return 2; }
        });
        new TabLayoutMediator((TabLayout) findViewById(R.id.tabLayout), pager,
                (tab, pos) -> tab.setText(pos == 0 ? "All Providers" : "Favourites")).attach();
    }

    public void refreshAll() { allFrag.refresh(); favFrag.refresh(); }

    // ---------- OPTIONS MENU ----------
    @Override public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_options, menu);
        SearchView sv = (SearchView) menu.findItem(R.id.opt_search).getActionView();
        sv.setQueryHint("Search name or service");
        sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String q) { return false; }
            @Override public boolean onQueryTextChange(String q) {
                allFrag.setQuery(q); favFrag.setQuery(q); return true;
            }
        });
        return true;
    }

    @Override public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.opt_add) { showAddDialog(); return true; }
        if (id == R.id.opt_refresh) { refreshAll(); Toast.makeText(this, "List refreshed", Toast.LENGTH_SHORT).show(); return true; }
        if (id == R.id.opt_reset) { db.resetData(); refreshAll(); Toast.makeText(this, "Sample data restored", Toast.LENGTH_SHORT).show(); return true; }
        if (id == R.id.opt_about) {
            new AlertDialog.Builder(this).setTitle("LocalLink")
                    .setMessage("Nearby Services Finder\nAssignment 3 prototype").setPositiveButton("OK", null).show();
            return true;
        }
        else if (id == R.id.action_fetch_web) {
            fetchFromWeb();
            return true;
        }
        else if (id == R.id.action_sync) {
            new SyncManager(this).sync(() -> recreate());
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAddDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 24, 48, 0);
        EditText n = new EditText(this); n.setHint("Name");
        EditText c = new EditText(this); c.setHint("Service (e.g. Plumber)");
        EditText p = new EditText(this); p.setHint("Phone");
        box.addView(n); box.addView(c); box.addView(p);
        new AlertDialog.Builder(this).setTitle("Add provider").setView(box)
                .setPositiveButton("Add", (d, w) -> {
                    String a = n.getText().toString().trim(), b = c.getText().toString().trim(), e = p.getText().toString().trim();
                    if (a.isEmpty() || b.isEmpty() || e.isEmpty()) {
                        Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show(); return;
                    }
                    db.add(a, b, e); refreshAll();
                }).setNegativeButton("Cancel", null).show();
    }

    // ---------- DRAWER ----------
    private boolean onDrawerItem(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_providers) pager.setCurrentItem(0);
        else if (id == R.id.nav_favourites) pager.setCurrentItem(1);
        else if (id == R.id.nav_categories) startActivity(new Intent(this, HomeActivity.class));
        else if (id == R.id.nav_profile) {
            UserStore store = new UserStore(this);
            String email = store.getSessionEmail();
            Intent i = new Intent(this, ProfileActivity.class);
            i.putExtra(Extras.NAME, store.getName(email));
            i.putExtra(Extras.EMAIL, email);
            i.putExtra(Extras.ROLE, store.getRole(email));
            startActivity(i);
        }
        else if (id == R.id.nav_browser) {
            startActivity(new Intent(this, WebViewActivity.class));
        }
        else if (id == R.id.nav_logout) {
            new UserStore(this).logout();
            Toast.makeText(this, R.string.toast_logged_out, Toast.LENGTH_SHORT).show();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        }
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override public void onBackPressed() {
        if (drawer.isDrawerOpen(GravityCompat.START)) drawer.closeDrawer(GravityCompat.START);
        else super.onBackPressed();
    }
    private void fetchFromWeb() {
        Toast.makeText(this, "Fetching...", Toast.LENGTH_SHORT).show();
        final String[] cats = {"Electrician", "Plumber", "Mechanic", "Tailor", "Home Tutor"};
        Handler ui = new Handler(Looper.getMainLooper());
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection)
                        new URL("https://jsonplaceholder.typicode.com/users").openConnection();
                c.setConnectTimeout(8000);
                c.setReadTimeout(8000);
                BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();

                JSONArray arr = new JSONArray(sb.toString());
                DbHelper db = new DbHelper(this);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    db.upsert(new Provider(1000 + o.getInt("id"), o.getString("name"),
                            cats[i % cats.length], o.getString("phone"), 4.0f, false));
                }
                ui.post(() -> {
                    Toast.makeText(this, "Loaded " + arr.length() + " providers from web", Toast.LENGTH_SHORT).show();
                    recreate();
                });
            } catch (Exception e) {
                ui.post(() -> Toast.makeText(this, "Network error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }
}
