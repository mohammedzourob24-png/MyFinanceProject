package com.example.testfinal;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.List;

public class ReportsActivity extends AppCompatActivity {

    private PieChart pieChart;
    private BarChart barChart;
    private TextView tvSummaryBalance, tvSummaryIncome, tvSummaryExpense;
    private TransactionDatabase db;

    private final int[] CHART_COLORS = {
            Color.parseColor("#22c55e"),
            Color.parseColor("#f87171"),
            Color.parseColor("#fbbf24"),
            Color.parseColor("#60a5fa"),
            Color.parseColor("#a78bfa"),
            Color.parseColor("#34d399"),
            Color.parseColor("#fb923c"),
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        db = TransactionDatabase.getDatabase(this);

        initViews();
        setupTabs();
        setupBottomNav();
        loadData();
    }

    private void initViews() {
        pieChart         = findViewById(R.id.pie_chart);
        barChart         = findViewById(R.id.bar_chart);
        tvSummaryBalance = findViewById(R.id.tv_summary_balance);
        tvSummaryIncome  = findViewById(R.id.tv_summary_income);
        tvSummaryExpense = findViewById(R.id.tv_summary_expense);

        setupPieChartStyle();
        setupBarChartStyle();
    }

    private void setupPieChartStyle() {
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.parseColor("#0f1a12"));
        pieChart.setHoleRadius(50f);
        pieChart.setTransparentCircleRadius(55f);
        pieChart.setDrawCenterText(true);
        pieChart.setCenterText("Expenses");
        pieChart.setCenterTextColor(Color.parseColor("#86efac"));
        pieChart.setCenterTextSize(12f);
        pieChart.setRotationEnabled(true);
        pieChart.setEntryLabelColor(Color.WHITE);
        pieChart.setEntryLabelTextSize(10f);
        pieChart.setNoDataText("No expenses yet");
        pieChart.setNoDataTextColor(Color.parseColor("#15803d"));

        Legend legend = pieChart.getLegend();
        legend.setTextColor(Color.parseColor("#86efac"));
        legend.setTextSize(10f);
        legend.setForm(Legend.LegendForm.CIRCLE);
    }

    private void setupBarChartStyle() {
        barChart.getDescription().setEnabled(false);
        barChart.setDrawGridBackground(false);
        barChart.setDrawBarShadow(false);
        barChart.getXAxis().setTextColor(Color.parseColor("#86efac"));
        barChart.getAxisLeft().setTextColor(Color.parseColor("#86efac"));
        barChart.getAxisRight().setEnabled(false);
        barChart.getLegend().setTextColor(Color.parseColor("#86efac"));
        barChart.setBackgroundColor(Color.TRANSPARENT);
        barChart.getXAxis().setGridColor(Color.parseColor("#243328"));
        barChart.getAxisLeft().setGridColor(Color.parseColor("#243328"));
        barChart.animateY(800);
    }

    private void loadData() {
        TransactionDatabase.databaseWriteExecutor.execute(() -> {
            double totalIncome  = db.transactionDao().getTotalAmountByType("Income");
            double totalExpense = db.transactionDao().getTotalAmountByType("Expense");
            double balance      = totalIncome - totalExpense;

            List<CategorySummary> summaries =
                    db.transactionDao().getExpenseSummaryByCategory();

            runOnUiThread(() -> {
                tvSummaryBalance.setText(String.format("$ %.0f", balance));
                tvSummaryIncome.setText(String.format("$ %.0f", totalIncome));
                tvSummaryExpense.setText(String.format("$ %.0f", totalExpense));
                loadPieChart(summaries);
                loadBarChart(totalIncome, totalExpense);
            });
        });
    }

    private void loadPieChart(List<CategorySummary> summaries) {
        if (summaries == null || summaries.isEmpty()) {
            pieChart.clear();
            return;
        }

        List<PieEntry> entries = new ArrayList<>();
        for (CategorySummary cs : summaries) {
            entries.add(new PieEntry((float) cs.totalAmount, cs.category));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(CHART_COLORS);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(10f);
        dataSet.setSliceSpace(3f);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.format("%.1f%%", value);
            }
        });

        pieChart.setData(new PieData(dataSet));
        pieChart.animateY(1000);
        pieChart.invalidate();
    }

    private void loadBarChart(double income, double expense) {
        List<BarEntry> incomeEntries  = new ArrayList<>();
        List<BarEntry> expenseEntries = new ArrayList<>();

        float[] mockIncome  = {3000, 3500, 4000, 4500, (float) income};
        float[] mockExpense = {1200, 1500, 1300, 1600, (float) expense};

        for (int i = 0; i < mockIncome.length; i++) {
            incomeEntries.add(new BarEntry(i, mockIncome[i]));
            expenseEntries.add(new BarEntry(i, mockExpense[i]));
        }

        BarDataSet incomeSet = new BarDataSet(incomeEntries, "Income");
        incomeSet.setColor(Color.parseColor("#22c55e"));
        incomeSet.setValueTextColor(Color.parseColor("#86efac"));

        BarDataSet expenseSet = new BarDataSet(expenseEntries, "Expenses");
        expenseSet.setColor(Color.parseColor("#f87171"));
        expenseSet.setValueTextColor(Color.parseColor("#fca5a5"));

        BarData barData = new BarData(incomeSet, expenseSet);
        barData.setBarWidth(0.35f);
        barData.groupBars(0f, 0.2f, 0.02f);

        barChart.setData(barData);

        final String[] months = {"Nov", "Dec", "Jan", "Feb", "Current"};
        barChart.getXAxis().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int idx = (int) value;
                return idx >= 0 && idx < months.length ? months[idx] : "";
            }
        });

        barChart.invalidate();
    }

    private void setupTabs() {
        TabLayout tabLayout = findViewById(R.id.tab_layout);
        tabLayout.addTab(tabLayout.newTab().setText("Overview"));
        tabLayout.addTab(tabLayout.newTab().setText("Expenses"));
        tabLayout.addTab(tabLayout.newTab().setText("Income"));
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_reports);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                startActivity(new Intent(this, DashboardActivity.class));
            } else if (id == R.id.nav_transactions) {
                startActivity(new Intent(this, TransactionListActivity.class));
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
            }
            return true;
        });
    }
}