package com.example.locallink;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

/** Lists only the providers of one service category. */
public class CategoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        String category = getIntent().getStringExtra("category");
        setTitle(category);

        ListView list = findViewById(R.id.list);
        TextView empty = findViewById(R.id.empty);

        List<Provider> providers = new DbHelper(this).getByCategory(category);
        List<String> rows = new ArrayList<>();
        for (Provider p : providers) {
            rows.add(p.name + "\n" + p.phone + "   ★ " + p.rating);
        }

        list.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, rows));
        list.setEmptyView(empty);
    }
}