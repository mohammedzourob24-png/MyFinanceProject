package com.example.testfinal;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TransactionListActivity extends AppCompatActivity {

    private RecyclerView rvTransactions;
    private TransactionAdapter adapter;
    private EditText etSearch;
    private ChipGroup chipGroup;
    private TextView tvEmpty;
    private TransactionDatabase db;

    private List<Transaction> allTransactions = new ArrayList<>();
    private String activeFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_list);

        db = TransactionDatabase.getDatabase(this);

        initViews();
        setupSearch();
        setupFilters();
        setupFab();
        setupBottomNav();
        loadTransactions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTransactions();
    }

    private void initViews() {
        rvTransactions = findViewById(R.id.rv_transactions);
        etSearch       = findViewById(R.id.et_search);
        chipGroup      = findViewById(R.id.chip_group_filter);
        tvEmpty        = findViewById(R.id.tv_empty);

        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionAdapter(this, new ArrayList<>(), transaction -> {
            Intent intent = new Intent(this, AddEditTransactionActivity.class);
            intent.putExtra("transaction_id", transaction.getId());
            startActivity(intent);
        });
        rvTransactions.setAdapter(adapter);
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                applyFilters(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }
    private void setupFilters() {
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip chip = findViewById(checkedIds.get(0));
                if (chip != null) {
                    activeFilter = chip.getText().toString();
                    applyFilters(etSearch.getText().toString());
                }
            }
        });
    }
    private void loadTransactions() {
        TransactionDatabase.databaseWriteExecutor.execute(() -> {
            allTransactions = db.transactionDao().getAllTransaction();
            runOnUiThread(() -> applyFilters(etSearch.getText().toString()));
        });
    }

    private void applyFilters(String query) {
        List<Transaction> filtered = new ArrayList<>(allTransactions);

        if ("Income".equals(activeFilter)) {
            filtered = filtered.stream()
                    .filter(t -> "Income".equals(t.getType()))
                    .collect(Collectors.toList());
        } else if ("Expense".equals(activeFilter)) {
            filtered = filtered.stream()
                    .filter(t -> "Expense".equals(t.getType()))
                    .collect(Collectors.toList());
        }

        if (query != null && !query.trim().isEmpty()) {
            String q = query.toLowerCase().trim();
            filtered = filtered.stream()
                    .filter(t -> t.getCategory().toLowerCase().contains(q)
                            || (t.getNote() != null && t.getNote().toLowerCase().contains(q)))
                    .collect(Collectors.toList());
        }

        if (filtered.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvTransactions.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvTransactions.setVisibility(View.VISIBLE);
        }

        adapter.updateData(filtered);
    }

    private void setupFab() {
        FloatingActionButton fab = findViewById(R.id.fab_add);
        fab.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditTransactionActivity.class)));
    }
    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_transactions);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                startActivity(new Intent(this, DashboardActivity.class));
            } else if (id == R.id.nav_reports) {
                startActivity(new Intent(this, ReportsActivity.class));
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
            }
            return true;
        });
    }
}
