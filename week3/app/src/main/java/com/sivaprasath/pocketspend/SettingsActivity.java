package com.sivaprasath.pocketspend;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.sivaprasath.pocketspend.data.ExpenseStorage;

/**
 * Screen 4 — Settings (SettingsActivity).
 * Shows currency & storage count, v2 placeholders, demo seed helper,
 * and AlertDialog-guarded "Clear All Saved Expenses".
 */
public class SettingsActivity extends AppCompatActivity {

    private TextView tvStorageCount;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        applyEdgeToEdgeInsets();

        tvStorageCount = findViewById(R.id.tvStorageCount);
        bottomNav = findViewById(R.id.bottomNav);
        ImageButton btnBackSettings = findViewById(R.id.btnBackSettings);
        MaterialButton btnLoadSample = findViewById(R.id.btnLoadSample);
        MaterialButton btnClearAll = findViewById(R.id.btnClearAll);
        MaterialCardView cardAboutLink = findViewById(R.id.cardAboutLink);

        btnBackSettings.setOnClickListener(v -> openTab(MainActivity.class));
        findViewById(R.id.rowDarkMode).setOnClickListener(v -> showV2Toast("Dark Mode"));
        findViewById(R.id.rowBudgetCap).setOnClickListener(v -> showV2Toast("Monthly Budget Cap"));
        findViewById(R.id.rowExportCsv).setOnClickListener(v -> showV2Toast("CSV Export"));

        btnLoadSample.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Load Sample Data?")
                        .setMessage("Replaces current saved entries with 5 December 2026 demo expenses totaling ₹2,485.00.")
                        .setPositiveButton("Load", (d, w) -> {
                            ExpenseStorage.loadSampleData(this);
                            Toast.makeText(this, "Sample entries saved offline", Toast.LENGTH_SHORT).show();
                            refreshStorageCount();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());

        btnClearAll.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Clear All Expenses?")
                        .setMessage("This permanently removes all saved entries from this device.")
                        .setPositiveButton("Clear All", (d, w) -> {
                            ExpenseStorage.clearAll(this);
                            Toast.makeText(this, "All saved expenses cleared", Toast.LENGTH_SHORT).show();
                            refreshStorageCount();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());

        cardAboutLink.setOnClickListener(v -> openTab(AboutActivity.class));
        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNav.setSelectedItemId(R.id.nav_settings);
        refreshStorageCount();
    }

    private void refreshStorageCount() {
        int count = ExpenseStorage.loadExpenses(this).size();
        String label = (count == 1) ? "1 entry • Offline" : count + " entries • Offline";
        tvStorageCount.setText(label);
    }

    private void showV2Toast(String feature) {
        Toast.makeText(this, feature + " is planned for Version 2 (Week 4).", Toast.LENGTH_SHORT).show();
    }

    private void setupBottomNav() {
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                openTab(MainActivity.class);
                return true;
            } else if (id == R.id.nav_expenses) {
                openTab(ExpensesListActivity.class);
                return true;
            } else if (id == R.id.nav_settings) {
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
        View topBar = findViewById(R.id.topBarSettings);
        View nav = findViewById(R.id.bottomNav);
        final int barTop = topBar.getPaddingTop();
        final int navBottom = nav.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootSettings), (v, insets) -> {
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
