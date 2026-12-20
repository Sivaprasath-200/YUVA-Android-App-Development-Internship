package com.sivaprasath.pocketspend;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.sivaprasath.pocketspend.adapter.ExpenseAdapter;
import com.sivaprasath.pocketspend.data.ExpenseStorage;
import com.sivaprasath.pocketspend.model.Expense;
import com.sivaprasath.pocketspend.util.FormatUtils;

import java.util.List;

/**
 * Screen 1 — Home Dashboard (MainActivity).
 * Displays total spent across saved offline entries, category summary pills,
 * the 2 most recent expenses, and quick navigation to Add Expense & Expenses List.
 */
public class MainActivity extends AppCompatActivity {

    private TextView tvTotalSpent;
    private TextView tvEntryCount;
    private TextView tvFoodTotal;
    private TextView tvBillsTotal;
    private TextView tvOtherTotal;
    private TextView tvHomeEmpty;
    private RecyclerView rvRecentExpenses;
    private ExpenseAdapter recentAdapter;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        applyEdgeToEdgeInsets();

        tvTotalSpent = findViewById(R.id.tvTotalSpent);
        tvEntryCount = findViewById(R.id.tvEntryCount);
        tvFoodTotal = findViewById(R.id.tvFoodTotal);
        tvBillsTotal = findViewById(R.id.tvBillsTotal);
        tvOtherTotal = findViewById(R.id.tvOtherTotal);
        tvHomeEmpty = findViewById(R.id.tvHomeEmpty);
        rvRecentExpenses = findViewById(R.id.rvRecentExpenses);
        TextView tvViewAll = findViewById(R.id.tvViewAll);
        MaterialButton btnAddExpense = findViewById(R.id.btnAddExpense);
        bottomNav = findViewById(R.id.bottomNav);

        recentAdapter = new ExpenseAdapter(false, null);
        rvRecentExpenses.setLayoutManager(new LinearLayoutManager(this));
        rvRecentExpenses.setAdapter(recentAdapter);

        btnAddExpense.setOnClickListener(v ->
                startActivity(new Intent(this, AddExpenseActivity.class)));

        tvViewAll.setOnClickListener(v -> openTab(ExpensesListActivity.class));

        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNav.setSelectedItemId(R.id.nav_home);
        refreshDashboard();
    }

    private void refreshDashboard() {
        List<Expense> all = ExpenseStorage.loadExpenses(this);

        double total = 0.0;
        double foodTotal = 0.0;
        double billsTotal = 0.0;
        double otherTotal = 0.0;

        for (Expense e : all) {
            total += e.getAmount();
            if ("Food".equals(e.getCategory())) {
                foodTotal += e.getAmount();
            } else if ("Bills".equals(e.getCategory())) {
                billsTotal += e.getAmount();
            } else {
                otherTotal += e.getAmount();
            }
        }

        tvTotalSpent.setText(FormatUtils.formatCurrencyFull(total));
        String entryLabel = (all.size() == 1)
                ? "1 entry saved locally on device"
                : all.size() + " entries saved locally on device";
        tvEntryCount.setText(entryLabel);
        tvFoodTotal.setText(FormatUtils.formatCurrencyCompact(foodTotal));
        tvBillsTotal.setText(FormatUtils.formatCurrencyCompact(billsTotal));
        tvOtherTotal.setText(FormatUtils.formatCurrencyCompact(otherTotal));

        if (all.isEmpty()) {
            rvRecentExpenses.setVisibility(View.GONE);
            tvHomeEmpty.setVisibility(View.VISIBLE);
        } else {
            rvRecentExpenses.setVisibility(View.VISIBLE);
            tvHomeEmpty.setVisibility(View.GONE);
            int limit = Math.min(2, all.size());
            recentAdapter.submitList(all.subList(0, limit));
        }
    }

    private void setupBottomNav() {
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_expenses) {
                openTab(ExpensesListActivity.class);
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
        View hero = findViewById(R.id.heroHeader);
        View nav = findViewById(R.id.bottomNav);
        final int heroTop = hero.getPaddingTop();
        final int navBottom = nav.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootMain), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            hero.setPadding(hero.getPaddingLeft(), heroTop + bars.top, hero.getPaddingRight(), hero.getPaddingBottom());
            nav.setPadding(nav.getPaddingLeft(), nav.getPaddingTop(), nav.getPaddingRight(), navBottom + bars.bottom);
            return insets;
        });

        WindowInsetsControllerCompat controller = new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(true);
    }
}
