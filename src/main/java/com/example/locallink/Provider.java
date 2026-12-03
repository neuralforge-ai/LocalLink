package com.example.locallink;

/** Model: one service provider shown in the list. */
public class Provider {
    public int id;
    public String name, category, phone;
    public float rating;
    public boolean favourite;

    public Provider(int id, String name, String category, String phone, float rating, boolean favourite) {
        this.id = id; this.name = name; this.category = category;
        this.phone = phone; this.rating = rating; this.favourite = favourite;
    }
}
