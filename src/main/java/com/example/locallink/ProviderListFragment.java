package com.example.locallink;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

/** One tab page. favouritesOnly=false -> "All Providers", true -> "Favourites". */
public class ProviderListFragment extends Fragment {
    private static final String ARG_FAV = "fav";
    private boolean favOnly;
    private String query = "";
    private DbHelper db;
    private final List<Provider> items = new ArrayList<>();
    private ProviderAdapter adapter;
    private TextView empty;

    public static ProviderListFragment newInstance(boolean favOnly) {
        ProviderListFragment f = new ProviderListFragment();
        Bundle b = new Bundle(); b.putBoolean(ARG_FAV, favOnly); f.setArguments(b);
        return f;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle s) {
        View v = inf.inflate(R.layout.fragment_provider_list, c, false);
        favOnly = getArguments() != null && getArguments().getBoolean(ARG_FAV);
        db = new DbHelper(requireContext());
        empty = v.findViewById(R.id.tvEmpty);
        RecyclerView rv = v.findViewById(R.id.rvProviders);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ProviderAdapter(requireContext(), items, db, () -> {
            // data changed: refresh both tabs so Favourites stays in sync
            if (getActivity() instanceof MainActivity) ((MainActivity) getActivity()).refreshAll();
        });
        rv.setAdapter(adapter);
        return v;
    }

    @Override public void onResume() { super.onResume(); refresh(); }

    public void setQuery(String q) { query = q; refresh(); }

    public void refresh() {
        if (db == null || adapter == null) return;
        items.clear();
        items.addAll(db.getProviders(query, favOnly));
        adapter.notifyDataSetChanged();
        empty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        empty.setText(favOnly ? "No favourites yet.\nUse the \u22EE menu on a provider to add one." : "No providers found.");
    }
}
