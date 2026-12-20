package com.example.locallink;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

/** Custom RecyclerView adapter. Item long-press = context menu, three-dots = popup menu. */
public class ProviderAdapter extends RecyclerView.Adapter<ProviderAdapter.VH> {
    private final Context ctx;
    private final List<Provider> data;
    private final DbHelper db;
    private final Runnable onChanged;

    public ProviderAdapter(Context ctx, List<Provider> data, DbHelper db, Runnable onChanged) {
        this.ctx = ctx; this.data = data; this.db = db; this.onChanged = onChanged;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, category, phone, rating;
        ImageButton more;
        VH(View v) {
            super(v);
            name = v.findViewById(R.id.tvName); category = v.findViewById(R.id.tvCategory);
            phone = v.findViewById(R.id.tvPhone); rating = v.findViewById(R.id.tvRating);
            more = v.findViewById(R.id.btnMore);
        }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(ctx).inflate(R.layout.item_provider, p, false));
    }

    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        Provider p = data.get(pos);
        h.name.setText((p.favourite ? "\u2665 " : "") + p.name);
        h.category.setText(p.category);
        h.phone.setText(p.phone);
        h.rating.setText("\u2605 " + p.rating);

        // Normal click
        h.itemView.setOnClickListener(v ->
                Toast.makeText(ctx, p.name + " - " + p.category, Toast.LENGTH_SHORT).show());

        // CONTEXT MENU (long press): item-specific actions Edit / Delete
        h.itemView.setOnCreateContextMenuListener((ContextMenu menu, View v, ContextMenu.ContextMenuInfo i) -> {
            menu.setHeaderTitle(p.name);
            menu.add("Edit").setOnMenuItemClickListener(m -> { showEditDialog(p); return true; });
            menu.add("Delete").setOnMenuItemClickListener(m -> {
                db.delete(p.id);
                com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        .collection("providers").document(String.valueOf(p.id)).delete();
                Toast.makeText(ctx, "Deleted " + p.name, Toast.LENGTH_SHORT).show();
                onChanged.run();
                return true;
            });
        });

        // POPUP MENU (three dots): Call / Favourite / Share
        h.more.setOnClickListener(v -> {
            PopupMenu pm = new PopupMenu(ctx, v);
            pm.inflate(R.menu.provider_popup);
            pm.getMenu().findItem(R.id.pop_fav).setTitle(p.favourite ? "Remove from favourites" : "Add to favourites");
            pm.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.pop_call) {
                    ctx.startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + p.phone)));
                } else if (id == R.id.pop_fav) {
                    db.setFavourite(p.id, !p.favourite);
                    onChanged.run();
                } else if (id == R.id.pop_share) {
                    Intent s = new Intent(Intent.ACTION_SEND).setType("text/plain");
                    s.putExtra(Intent.EXTRA_TEXT, p.name + " (" + p.category + ") - " + p.phone);
                    ctx.startActivity(Intent.createChooser(s, "Share provider"));
                }
                return true;
            });
            pm.show();
        });
    }

    private void showEditDialog(Provider p) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 24, 48, 0);
        EditText name = new EditText(ctx); name.setText(p.name); name.setHint("Name");
        EditText phone = new EditText(ctx); phone.setText(p.phone); phone.setHint("Phone");
        box.addView(name); box.addView(phone);
        new AlertDialog.Builder(ctx).setTitle("Edit provider").setView(box)
                .setPositiveButton("Save", (d, w) -> {
                    String n = name.getText().toString().trim(), ph = phone.getText().toString().trim();
                    if (n.isEmpty() || ph.isEmpty()) {
                        Toast.makeText(ctx, "Fields cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    db.update(p.id, n, ph);
                    onChanged.run();
                }).setNegativeButton("Cancel", null).show();
    }

    @Override public int getItemCount() { return data.size(); }
}
