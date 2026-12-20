package com.sivaprasath.pocketspend.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.sivaprasath.pocketspend.model.Expense;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Offline local storage manager backed by Android SharedPreferences.
 * Serializes all Expense records as a JSON array under key "expenses_list".
 */
public final class ExpenseStorage {

    public static final String PREFS_NAME = "pocketspend_prefs";
    public static final String KEY_EXPENSES = "expenses_list";

    private ExpenseStorage() {
        // Utility class
    }

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** Loads all saved expenses sorted newest-first (date desc, then id desc). */
    public static List<Expense> loadExpenses(Context context) {
        List<Expense> expenses = new ArrayList<>();
        String rawJson = getPrefs(context).getString(KEY_EXPENSES, "[]");
        try {
            JSONArray array = new JSONArray(rawJson);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                expenses.add(Expense.fromJson(obj));
            }
        } catch (JSONException ignored) {
            // Return whatever parsed cleanly instead of crashing on malformed data.
        }
        sortNewestFirst(expenses);
        return expenses;
    }

    /** Writes the full list back to SharedPreferences as a JSON array string. */
    public static void saveExpenses(Context context, List<Expense> expenses) {
        JSONArray array = new JSONArray();
        for (Expense expense : expenses) {
            try {
                array.put(expense.toJson());
            } catch (JSONException ignored) {
                // Skip invalid entry
            }
        }
        getPrefs(context).edit().putString(KEY_EXPENSES, array.toString()).apply();
    }

    /** Appends a single new expense and persists immediately offline. */
    public static void addExpense(Context context, Expense expense) {
        List<Expense> expenses = loadExpenses(context);
        expenses.add(0, expense);
        saveExpenses(context, expenses);
    }

    /** Deletes the expense matching the given id and persists the updated list. */
    public static boolean deleteExpenseById(Context context, long id) {
        List<Expense> expenses = loadExpenses(context);
        boolean removed = false;
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getId() == id) {
                expenses.remove(i);
                removed = true;
                break;
            }
        }
        if (removed) {
            saveExpenses(context, expenses);
        }
        return removed;
    }

    /** Removes all saved expenses from SharedPreferences. */
    public static void clearAll(Context context) {
        getPrefs(context).edit().remove(KEY_EXPENSES).apply();
    }

    /** Optional helper in Settings to seed 5 realistic December 2026 demo entries (Total: ₹2,485.00). */
    public static void loadSampleData(Context context) {
        List<Expense> sample = new ArrayList<>();
        sample.add(new Expense(1766200005L, 120.0, "Food", "2026-12-20", "Campus lunch"));
        sample.add(new Expense(1766200004L, 45.0, "Travel", "2026-12-20", "Bus fare"));
        sample.add(new Expense(1766200003L, 180.0, "Study", "2026-12-19", "Notebook set"));
        sample.add(new Expense(1766200002L, 299.0, "Bills", "2026-12-18", "Mobile recharge"));
        sample.add(new Expense(1766200001L, 1841.0, "Food", "2026-12-15", "Hostel mess"));
        saveExpenses(context, sample);
    }

    private static void sortNewestFirst(List<Expense> expenses) {
        Collections.sort(expenses, new Comparator<Expense>() {
            @Override
            public int compare(Expense a, Expense b) {
                int dateCmp = b.getDate().compareTo(a.getDate());
                if (dateCmp != 0) {
                    return dateCmp;
                }
                return Long.compare(b.getId(), a.getId());
            }
        });
    }
}
