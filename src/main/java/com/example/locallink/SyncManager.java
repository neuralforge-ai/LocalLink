package com.example.locallink;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.widget.Toast;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.HashMap;
import java.util.Map;

/** Syncs the local SQLite providers with Firebase Cloud Firestore. */
public class SyncManager {

    private final Context ctx;
    private final DbHelper db;
    private final FirebaseFirestore fs = FirebaseFirestore.getInstance();

    public SyncManager(Context c) {
        ctx = c;
        db = new DbHelper(c);
    }

    private boolean online() {
        ConnectivityManager cm =
                (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo n = cm.getActiveNetworkInfo();
        return n != null && n.isConnected();
    }

    /** Uploads all local providers, then downloads the cloud copy. */
    public void sync(Runnable onDone) {
        if (!online()) {
            Toast.makeText(ctx, "Offline - showing saved data", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(ctx, "Syncing...", Toast.LENGTH_SHORT).show();

        WriteBatch batch = fs.batch();
        for (Provider p : db.getAllProviders()) {
            Map<String, Object> m = new HashMap<>();
            m.put("name", p.name);
            m.put("category", p.category);
            m.put("phone", p.phone);
            m.put("rating", p.rating);
            m.put("favourite", p.favourite);
            batch.set(fs.collection("providers").document(String.valueOf(p.id)), m);
        }
        batch.commit()
                .addOnSuccessListener(v -> pull(onDone))
                .addOnFailureListener(e -> Toast.makeText(ctx,
                        "Sync failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void pull(Runnable onDone) {
        fs.collection("providers").get()
                .addOnSuccessListener(snap -> {
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        Double r = d.getDouble("rating");
                        db.upsert(new Provider(
                                Integer.parseInt(d.getId()),
                                d.getString("name"),
                                d.getString("category"),
                                d.getString("phone"),
                                r == null ? 0f : r.floatValue(),
                                Boolean.TRUE.equals(d.getBoolean("favourite"))));
                    }
                    ctx.getSharedPreferences("app_prefs", Context.MODE_PRIVATE).edit()
                            .putLong("last_sync", System.currentTimeMillis()).apply();
                    Toast.makeText(ctx, "Synced with cloud", Toast.LENGTH_SHORT).show();
                    if (onDone != null) onDone.run();
                })
                .addOnFailureListener(e -> Toast.makeText(ctx,
                        "Download failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}