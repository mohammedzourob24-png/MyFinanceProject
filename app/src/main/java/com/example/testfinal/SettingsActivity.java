package com.example.testfinal;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class SettingsActivity extends AppCompatActivity {

    private TextView tvCurrency, tvWeekStart;
    private Switch switchDarkMode, switchNotifications;
    private LinearLayout layoutCurrency, layoutWeekStart, layoutDeleteAll;
    private TransactionDatabase db;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        db    = TransactionDatabase.getDatabase(this);
        prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);

        initViews();
        loadSettings();
        setupClickListeners();
        setupBottomNav();
    }

    private void initViews() {
        tvCurrency          = findViewById(R.id.tv_currency_value);
        tvWeekStart         = findViewById(R.id.tv_week_start_value);
        switchDarkMode      = findViewById(R.id.switch_dark_mode);
        switchNotifications = findViewById(R.id.switch_notifications);
        layoutCurrency      = findViewById(R.id.layout_currency);
        layoutWeekStart     = findViewById(R.id.layout_week_start);
        layoutDeleteAll     = findViewById(R.id.layout_delete_all);
    }
    private void loadSettings() {
        tvCurrency.setText(prefs.getString("currency", "US Dollar ($)"));
        tvWeekStart.setText(prefs.getString("week_start", "Sunday"));
        switchDarkMode.setChecked(prefs.getBoolean("dark_mode", true));
        switchNotifications.setChecked(prefs.getBoolean("notifications", true));
    }
    private void setupClickListeners() {

        layoutCurrency.setOnClickListener(v -> {
            String[] currencies = {
                    "US Dollar ($)",
                    "Euro (€)",
                    "Saudi Riyal (﷼)",
                    "British Pound (£)",
                    "Kuwaiti Dinar"
            };
            new AlertDialog.Builder(this)
                    .setTitle("Select Currency")
                    .setItems(currencies, (dialog, which) -> {
                        tvCurrency.setText(currencies[which]);
                        prefs.edit().putString("currency", currencies[which]).apply();
                    })
                    .show();
        });

        layoutWeekStart.setOnClickListener(v -> {
            String[] days = {"Sunday", "Monday", "Saturday"};
            new AlertDialog.Builder(this)
                    .setTitle("First Day of Week")
                    .setItems(days, (dialog, which) -> {
                        tvWeekStart.setText(days[which]);
                        prefs.edit().putString("week_start", days[which]).apply();
                    })
                    .show();
        });

        switchDarkMode.setOnCheckedChangeListener((btn, isChecked) ->
                prefs.edit().putBoolean("dark_mode", isChecked).apply());

        switchNotifications.setOnCheckedChangeListener((btn, isChecked) ->
                prefs.edit().putBoolean("notifications", isChecked).apply());

        layoutDeleteAll.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("⚠️ Confirm Delete")
                        .setMessage("Are you sure? This action cannot be undone.")
                        .setPositiveButton("Delete All", (dialog, which) -> deleteAllData())
                        .setNegativeButton("Cancel", null)
                        .show());
    }
    private void deleteAllData() {
        TransactionDatabase.databaseWriteExecutor.execute(() -> {
            for (Transaction t : db.transactionDao().getAllTransaction()) {
                db.transactionDao().deleteTransaction(t);
            }
            runOnUiThread(() ->
                    Toast.makeText(this,
                            "✅ All data deleted",
                            Toast.LENGTH_SHORT).show());
        });
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_settings);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                startActivity(new Intent(this, DashboardActivity.class));
            } else if (id == R.id.nav_transactions) {
                startActivity(new Intent(this, TransactionListActivity.class));
            } else if (id == R.id.nav_reports) {
                startActivity(new Intent(this, ReportsActivity.class));
            }
            return true;
        });
    }
}
