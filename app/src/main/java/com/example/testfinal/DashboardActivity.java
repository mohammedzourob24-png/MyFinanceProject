package com.example.testfinal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvBalance, tvTotalIncome, tvTotalExpense;
    private RecyclerView rvRecentTransactions;
    private TransactionAdapter adapter;
    private TransactionDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        db = TransactionDatabase.getDatabase(this);

        initViews();
        setupFab();
        setupBottomNav();
        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void initViews() {
        tvBalance      = findViewById(R.id.tv_balance);
        tvTotalIncome  = findViewById(R.id.tv_total_income);
        tvTotalExpense = findViewById(R.id.tv_total_expense);
        rvRecentTransactions = findViewById(R.id.rv_recent_transactions);

        rvRecentTransactions.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionAdapter(this, new ArrayList<>(), transaction -> {
            Intent intent = new Intent(this, AddEditTransactionActivity.class);
            intent.putExtra("transaction_id", transaction.getId());
            startActivity(intent);
        });
        rvRecentTransactions.setAdapter(adapter);
    }

    private void setupFab() {
        FloatingActionButton fab = findViewById(R.id.fab_add);
        fab.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditTransactionActivity.class)));
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_dashboard);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_transactions) {
                startActivity(new Intent(this, TransactionListActivity.class));
            } else if (id == R.id.nav_reports) {
                startActivity(new Intent(this, ReportsActivity.class));
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
            }
            return true;
        });
    }

    private void loadData() {
        TransactionDatabase.databaseWriteExecutor.execute(() -> {
            double totalIncome  = db.transactionDao().getTotalAmountByType("Income");
            double totalExpense = db.transactionDao().getTotalAmountByType("Expense");
            double balance      = totalIncome - totalExpense;

            List<Transaction> all = db.transactionDao().getAllTransaction();
            List<Transaction> recent = all.size() > 5 ? all.subList(0, 5) : all;

            runOnUiThread(() -> {
                tvBalance.setText(String.format("$ %.2f", balance));
                tvTotalIncome.setText(String.format("$ %.2f", totalIncome));
                tvTotalExpense.setText(String.format("$ %.2f", totalExpense));
                adapter.updateData(recent);
            });
        });
    }
}