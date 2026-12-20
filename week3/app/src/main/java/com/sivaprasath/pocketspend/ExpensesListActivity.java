package com.sivaprasath.pocketspend;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.sivaprasath.pocketspend.adapter.ExpenseAdapter;
import com.sivaprasath.pocketspend.data.ExpenseStorage;
import com.sivaprasath.pocketspend.model.Expense;
import com.sivaprasath.pocketspend.util.FormatUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Screen 3 — Expenses List (ExpensesListActivity).
 * Displays all saved entries newest-first inside a RecyclerView with running total,
 * category filter chips, empty-state text, FAB add shortcut, and safe delete confirmation.
 */
public class ExpensesListActivity extends AppCompatActivity {

    private TextView tvItemCountBadge;
    private TextView tvListTotal;
    private TextView tvEmptyList;
    private RecyclerView rvExpenses;
    private ExpenseAdapter adapter;
    private BottomNavigationView bottomNav;
    private String activeFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expenses_list);
        applyEdgeToEdgeInsets();

        tvItemCountBadge = findViewById(R.id.tvItemCountBadge);
        tvListTotal = findViewById(R.id.tvListTotal);
        tvEmptyList = findViewById(R.id.tvEmptyList);
        rvExpenses = findViewById(R.id.rvExpenses);
        ChipGroup chipGroupFilter = findViewById(R.id.chipGroupFilter);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        bottomNav = findViewById(R.id.bottomNav);

        adapter = new ExpenseAdapter(true, this::confirmDelete);
        rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        rvExpenses.setAdapter(adapter);

        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip chip = group.findViewById(checkedIds.get(0));
                if (chip != null) {
                    activeFilter = chip.getText().toString();
                    refreshList();
                }
            }
        });

        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddExpenseActivity.class)));

        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNav.setSelectedItemId(R.id.nav_expenses);
        refreshList();
    }

    private void refreshList() {
        List<Expense> all = ExpenseStorage.loadExpenses(this);
        List<Expense> filtered = new ArrayList<>();
        double total = 0.0;

        for (Expense e : all) {
            boolean match;
            if ("All".equals(activeFilter)) {
                match = true;
            } else if ("Other".equals(activeFilter)) {
                match = "Other".equals(e.getCategory()) || "Shopping".equals(e.getCategory());
            } else {
                match = activeFilter.equals(e.getCategory());
            }
            if (match) {
                filtered.add(e);
                total += e.getAmount();
            }
        }

        String badgeText = (filtered.size() == 1) ? "1 item" : filtered.size() + " items";
        tvItemCountBadge.setText(badgeText);
        tvListTotal.setText("Total Spent: " + FormatUtils.formatCurrencyFull(total));

        if (filtered.isEmpty()) {
            rvExpenses.setVisibility(View.GONE);
            tvEmptyList.setVisibility(View.VISIBLE);
        } else {
            rvExpenses.setVisibility(View.VISIBLE);
            tvEmptyList.setVisibility(View.GONE);
            adapter.submitList(filtered);
        }
    }

    private void confirmDelete(Expense expense) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Expense?")
                .setMessage("Remove "" + expense.getDisplayTitle() + "" ("
                        + FormatUtils.formatCurrencyCompact(expense.getAmount()) + ")?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    ExpenseStorage.deleteExpenseById(this, expense.getId());
                    Toast.makeText(this, "Expense deleted", Toast.LENGTH_SHORT).show();
                    refreshList();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupBottomNav() {
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                openTab(MainActivity.class);
                return true;
            } else if (id == R.id.nav_expenses) {
                return true;
            } else if (id == R.id.nav_settings) {
                openTab(SettingsActivity.class);
                return true;
            } else if (id == R.id.nav_about) {
                openTab(AboutActivity.class);
                return true;
            }
            return false;
        });
    }

    private void openTab(Class<?> target) {
        Intent intent = new Intent(this, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivity(intent);
    }

    private void applyEdgeToEdgeInsets() {
        View topBar = findViewById(R.id.topBarList);
        View nav = findViewById(R.id.bottomNav);
        final int barTop = topBar.getPaddingTop();
        final int navBottom = nav.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootList), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            topBar.setPadding(topBar.getPaddingLeft(), barTop + bars.top, topBar.getPaddingRight(), topBar.getPaddingBottom());
            nav.setPadding(nav.getPaddingLeft(), nav.getPaddingTop(), nav.getPaddingRight(), navBottom + bars.bottom);
            return insets;
        });

        WindowInsetsControllerCompat controller = new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(true);
    }
}
