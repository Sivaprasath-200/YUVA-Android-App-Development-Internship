package com.sivaprasath.pocketspend;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.sivaprasath.pocketspend.data.ExpenseStorage;
import com.sivaprasath.pocketspend.model.Expense;
import com.sivaprasath.pocketspend.util.FormatUtils;

import java.util.Calendar;
import java.util.Locale;

/**
 * Screen 2 — Add Expense Form (AddExpenseActivity).
 * Validates numeric amount (> 0), reads category chip, DatePicker date, and optional note,
 * then writes the new Expense directly into SharedPreferences (JSON) offline.
 */
public class AddExpenseActivity extends AppCompatActivity {

    private EditText etAmount;
    private EditText etNote;
    private ChipGroup chipGroupCategory;
    private TextView tvSelectedDate;
    private String selectedIsoDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);
        applyEdgeToEdgeInsets();

        etAmount = findViewById(R.id.etAmount);
        etNote = findViewById(R.id.etNote);
        chipGroupCategory = findViewById(R.id.chipGroupCategory);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        LinearLayout rowDatePicker = findViewById(R.id.rowDatePicker);
        ImageButton btnBackAdd = findViewById(R.id.btnBackAdd);
        MaterialButton btnSaveExpense = findViewById(R.id.btnSaveExpense);
        MaterialButton btnCancelExpense = findViewById(R.id.btnCancelExpense);

        selectedIsoDate = FormatUtils.getTodayIso();
        tvSelectedDate.setText(FormatUtils.formatDisplayDate(selectedIsoDate));

        rowDatePicker.setOnClickListener(v -> showDatePicker());
        btnBackAdd.setOnClickListener(v -> finish());
        btnCancelExpense.setOnClickListener(v -> finish());
        btnSaveExpense.setOnClickListener(v -> saveExpense());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        String[] parts = selectedIsoDate.split("-");
        if (parts.length == 3) {
            try {
                cal.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
            } catch (NumberFormatException ignored) {
                // Keep today's date
            }
        }

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, monthOfYear, dayOfMonth) -> {
                    selectedIsoDate = String.format(Locale.US, "%04d-%02d-%02d", year, monthOfYear + 1, dayOfMonth);
                    tvSelectedDate.setText(FormatUtils.formatDisplayDate(selectedIsoDate));
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void saveExpense() {
        String amountRaw = etAmount.getText().toString().trim();
        if (amountRaw.isEmpty()) {
            etAmount.setError("Enter an amount");
            etAmount.requestFocus();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountRaw);
        } catch (NumberFormatException e) {
            etAmount.setError("Enter a valid number");
            etAmount.requestFocus();
            return;
        }

        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0.0) {
            etAmount.setError("Amount must be greater than 0");
            etAmount.requestFocus();
            return;
        }

        int checkedId = chipGroupCategory.getCheckedChipId();
        String category = "Food";
        if (checkedId != View.NO_ID) {
            Chip chip = chipGroupCategory.findViewById(checkedId);
            if (chip != null) {
                category = chip.getText().toString();
            }
        }

        String note = etNote.getText().toString().trim();
        Expense expense = new Expense(System.currentTimeMillis(), amount, category, selectedIsoDate, note);
        ExpenseStorage.addExpense(this, expense);

        Toast.makeText(this, "Expense saved offline (" + FormatUtils.formatCurrencyCompact(amount) + ")", Toast.LENGTH_SHORT).show();

        // Navigate directly to Expenses List to confirm entry
        Intent intent = new Intent(this, ExpensesListActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivity(intent);
        finish();
    }

    private void applyEdgeToEdgeInsets() {
        View topBar = findViewById(R.id.topBarAdd);
        View root = findViewById(R.id.rootAddExpense);
        final int barTop = topBar.getPaddingTop();
        final int rootBottom = root.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            topBar.setPadding(topBar.getPaddingLeft(), barTop + bars.top, topBar.getPaddingRight(), topBar.getPaddingBottom());
            root.setPadding(root.getPaddingLeft(), root.getPaddingTop(), root.getPaddingRight(), rootBottom + bars.bottom);
            return insets;
        });

        WindowInsetsControllerCompat controller = new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(true);
    }
}
