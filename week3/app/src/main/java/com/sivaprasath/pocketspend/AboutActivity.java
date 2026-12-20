package com.sivaprasath.pocketspend;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

/**
 * Screen 5 — About (AboutActivity).
 * Displays PocketSpend v1 details, platform stack, local storage summary, and quick links.
 */
public class AboutActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        applyEdgeToEdgeInsets();

        bottomNav = findViewById(R.id.bottomNav);
        ImageButton btnBackAbout = findViewById(R.id.btnBackAbout);
        MaterialButton btnViewExpenses = findViewById(R.id.btnViewExpenses);
        MaterialButton btnBackHome = findViewById(R.id.btnBackHome);

        btnBackAbout.setOnClickListener(v -> openTab(MainActivity.class));
        btnViewExpenses.setOnClickListener(v -> openTab(ExpensesListActivity.class));
        btnBackHome.setOnClickListener(v -> openTab(MainActivity.class));

        setupBottomNav();
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNav.setSelectedItemId(R.id.nav_about);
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
                openTab(SettingsActivity.class);
                return true;
            } else if (id == R.id.nav_about) {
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
        View topBar = findViewById(R.id.topBarAbout);
        View nav = findViewById(R.id.bottomNav);
        final int barTop = topBar.getPaddingTop();
        final int navBottom = nav.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootAbout), (v, insets) -> {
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
