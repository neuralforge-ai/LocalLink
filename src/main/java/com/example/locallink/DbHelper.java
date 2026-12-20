package com.example.locallink;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

/** Data source: internal SQLite database, seeded with sample providers on first run. */
public class DbHelper extends SQLiteOpenHelper {
    private static final String DB = "locallink.db";
    private static final String T = "providers";

    public DbHelper(Context c) { super(c, DB, null, 1); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T + " (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, " +
                "category TEXT, phone TEXT, rating REAL, fav INTEGER DEFAULT 0)");
        String[][] seed = {
                {"Ali Raza", "Electrician", "03001234567", "4.6"},
                {"Usman Electric Works", "Electrician", "03111234567", "4.2"},
                {"Bilal Ahmed", "Plumber", "03211234567", "4.5"},
                {"Waseem Plumbing", "Plumber", "03331234567", "4.0"},
                {"Hamid Auto Garage", "Mechanic", "03451234567", "4.7"},
                {"Zahid Motors", "Mechanic", "03011239999", "3.9"},
                {"Noor Tailors", "Tailor", "03021234567", "4.8"},
                {"Style Stitch", "Tailor", "03121234567", "4.3"},
                {"Sir Kamran (Maths)", "Home Tutor", "03221234567", "4.9"},
                {"Miss Sana (English)", "Home Tutor", "03341234567", "4.4"}
        };
        for (String[] s : seed) {
            ContentValues v = new ContentValues();
            v.put("name", s[0]); v.put("category", s[1]);
            v.put("phone", s[2]); v.put("rating", Float.parseFloat(s[3]));
            db.insert(T, null, v);
        }
    }

    @Override public void onUpgrade(SQLiteDatabase db, int o, int n) {
        db.execSQL("DROP TABLE IF EXISTS " + T); onCreate(db);
    }

    public List<Provider> getProviders(String query, boolean favOnly) {
        List<Provider> list = new ArrayList<>();
        String where = "(name LIKE ? OR category LIKE ?)" + (favOnly ? " AND fav = 1" : "");
        String q = "%" + (query == null ? "" : query) + "%";
        Cursor c = getReadableDatabase().query(T, null, where, new String[]{q, q}, null, null, "name ASC");
        while (c.moveToNext())
            list.add(new Provider(c.getInt(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getFloat(4), c.getInt(5) == 1));
        c.close();
        return list;
    }

    public void setFavourite(int id, boolean fav) {
        ContentValues v = new ContentValues(); v.put("fav", fav ? 1 : 0);
        getWritableDatabase().update(T, v, "id=?", new String[]{String.valueOf(id)});
    }

    public void update(int id, String name, String phone) {
        ContentValues v = new ContentValues(); v.put("name", name); v.put("phone", phone);
        getWritableDatabase().update(T, v, "id=?", new String[]{String.valueOf(id)});
    }

    public void delete(int id) {
        getWritableDatabase().delete(T, "id=?", new String[]{String.valueOf(id)});
    }

    public void add(String name, String category, String phone) {
        ContentValues v = new ContentValues();
        v.put("name", name); v.put("category", category); v.put("phone", phone); v.put("rating", 4.0f);
        getWritableDatabase().insert(T, null, v);
    }

    public void resetData() { onUpgrade(getWritableDatabase(), 1, 1); }

    public void upsert(Provider p) {
        ContentValues v = new ContentValues();
        v.put("id", p.id);
        v.put("name", p.name);
        v.put("category", p.category);
        v.put("phone", p.phone);
        v.put("rating", p.rating);
        v.put("fav", p.favourite ? 1 : 0);
        getWritableDatabase().insertWithOnConflict(T, null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public List<Provider> getByCategory(String category) {
        List<Provider> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, name, category, phone, rating, fav FROM " + T
                        + " WHERE category = ? ORDER BY name",
                new String[]{category});
        while (c.moveToNext()) {
            list.add(new Provider(c.getInt(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getFloat(4), c.getInt(5) == 1));
        }
        c.close();
        return list;
    }

    public List<Provider> getAllProviders() {
        List<Provider> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, name, category, phone, rating, fav FROM " + T + " ORDER BY name", null);
        while (c.moveToNext()) {
            list.add(new Provider(c.getInt(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getFloat(4), c.getInt(5) == 1));
        }
        c.close();
        return list;
    }

}
