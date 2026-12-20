package com.sivaprasath.pocketspend.model;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Immutable model representing a single daily expense saved in PocketSpend.
 */
public class Expense {
    private final long id;
    private final double amount;
    private final String category;
    private final String date; // ISO format: yyyy-MM-dd
    private final String note;

    public Expense(long id, double amount, String category, String date, String note) {
        this.id = id;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.note = (note == null) ? "" : note.trim();
    }

    public long getId() {
        return id;
    }

    public double getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getDate() {
        return date;
    }

    public String getNote() {
        return note;
    }

    /** Returns the user note if provided, otherwise falls back to the category name. */
    public String getDisplayTitle() {
        return note.isEmpty() ? category : note;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", id);
        obj.put("amount", amount);
        obj.put("category", category);
        obj.put("date", date);
        obj.put("note", note);
        return obj;
    }

    public static Expense fromJson(JSONObject obj) throws JSONException {
        long id = obj.getLong("id");
        double amount = obj.getDouble("amount");
        String category = obj.optString("category", "Other");
        String date = obj.optString("date", "2026-12-20");
        String note = obj.optString("note", "");
        return new Expense(id, amount, category, date, note);
    }
}
