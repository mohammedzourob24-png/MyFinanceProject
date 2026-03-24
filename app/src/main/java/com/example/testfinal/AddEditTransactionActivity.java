package com.example.testfinal;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.util.Calendar;

public class AddEditTransactionActivity extends AppCompatActivity {

    private EditText etAmount, etNote;
    private TextView tvDate, tvTitle;
    private RadioGroup rgType;
    private RadioButton rbIncome, rbExpense;
    private ChipGroup chipGroupCategory;
    private MaterialButton btnSave;
    private ImageButton btnBack;

    private TransactionDatabase db;
    private Transaction existingTransaction = null;
    private String selectedDate = "";
    private String selectedCategory = "";

    private final String[] categories = {
            "🛒 Food", "🚌 Transport", "🏠 Housing", "⚡ Bills",
            "🏥 Health", "🎓 Education", "🎮 Entertainment", "💼 Salary",
            "📈 Investment", "💰 Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_transaction);

        db = TransactionDatabase.getDatabase(this);

        initViews();
        buildCategoryChips();
        setupDatePicker();
        setTodayDate();
        checkEditMode();
        setupSaveButton();
    }
    private void initViews() {
        tvTitle           = findViewById(R.id.tv_title);
        etAmount          = findViewById(R.id.et_amount);
        etNote            = findViewById(R.id.et_note);
        tvDate            = findViewById(R.id.tv_date);
        rgType            = findViewById(R.id.rg_type);
        rbIncome          = findViewById(R.id.rb_income);
        rbExpense         = findViewById(R.id.rb_expense);
        chipGroupCategory = findViewById(R.id.chip_group_category);
        btnSave           = findViewById(R.id.btn_save);
        btnBack           = findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> finish());
    }
    private void buildCategoryChips() {
        chipGroupCategory.removeAllViews();
        for (String cat : categories) {
            Chip chip = new Chip(this);
            chip.setText(cat);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.surface_3_color);
            chip.setTextColor(getResources().getColor(R.color.green_600, null));
            chip.setCheckedIconVisible(false);
            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {

                    selectedCategory = cat.replaceAll("[^\\p{L}\\p{N} ]", "").trim();
                    chip.setChipBackgroundColor(
                            android.content.res.ColorStateList.valueOf(
                                    getResources().getColor(R.color.green_500, null)));
                    chip.setTextColor(
                            getResources().getColor(R.color.bg_dark, null));
                } else {
                    chip.setChipBackgroundColor(
                            android.content.res.ColorStateList.valueOf(
                                    getResources().getColor(R.color.surface_3, null)));
                    chip.setTextColor(
                            getResources().getColor(R.color.green_600, null));
                }
            });
            chipGroupCategory.addView(chip);
        }
    }
    private void setupDatePicker() {
        tvDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this,
                    (view, year, month, day) -> {
                        selectedDate = year + "-"
                                + String.format("%02d", month + 1) + "-"
                                + String.format("%02d", day);
                        tvDate.setText(selectedDate);
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)).show();
        });
    }
    private void setTodayDate() {
        Calendar cal = Calendar.getInstance();
        selectedDate = cal.get(Calendar.YEAR) + "-"
                + String.format("%02d", cal.get(Calendar.MONTH) + 1) + "-"
                + String.format("%02d", cal.get(Calendar.DAY_OF_MONTH));
        tvDate.setText(selectedDate);
    }

    private void checkEditMode() {
        int txnId = getIntent().getIntExtra("transaction_id", -1);
        if (txnId != -1) {
            tvTitle.setText("Edit Transaction");
            btnSave.setText("✓ Save Changes");
            TransactionDatabase.databaseWriteExecutor.execute(() -> {
                existingTransaction = db.transactionDao().getAllTransaction()
                        .stream()
                        .filter(t -> t.getId() == txnId)
                        .findFirst().orElse(null);
                if (existingTransaction != null) {
                    runOnUiThread(() -> fillForm(existingTransaction));
                }
            });
        }
    }
    private void fillForm(Transaction t) {
        etAmount.setText(String.valueOf(t.getAmount()));
        etNote.setText(t.getNote());
        tvDate.setText(t.getDate());
        selectedDate = t.getDate();

        if ("Income".equals(t.getType())) rbIncome.setChecked(true);
        else rbExpense.setChecked(true);

        for (int i = 0; i < chipGroupCategory.getChildCount(); i++) {
            Chip chip = (Chip) chipGroupCategory.getChildAt(i);
            String chipCat = chip.getText().toString()
                    .replaceAll("[^\\p{L}\\p{N} ]", "").trim();
            if (chipCat.equals(t.getCategory())) {
                chip.setChecked(true);
                selectedCategory = t.getCategory();
                break;
            }
        }
    }
    private void setupSaveButton() {
        btnSave.setOnClickListener(v -> {
            if (!validateInputs()) return;

            double amount = Double.parseDouble(etAmount.getText().toString().trim());
            String note   = etNote.getText().toString().trim();
            String type   = rbIncome.isChecked() ? "Income" : "Expense";

            TransactionDatabase.databaseWriteExecutor.execute(() -> {
                if (existingTransaction != null) {
                    existingTransaction.setAmount(amount);
                    existingTransaction.setType(type);
                    existingTransaction.setCategory(selectedCategory);
                    existingTransaction.setDate(selectedDate);
                    existingTransaction.setNote(note);
                    db.transactionDao().updateTransaction(existingTransaction);
                } else {
                    Transaction newTxn = new Transaction(
                            amount, type, selectedCategory, selectedDate, note);
                    db.transactionDao().insertTransaction(newTxn);
                }
                runOnUiThread(() -> {
                    Toast.makeText(this, "✅ Saved successfully", Toast.LENGTH_SHORT).show();
                    finish();
                });
            });
        });
    }

    private boolean validateInputs() {
        String amountStr = etAmount.getText().toString().trim();
        if (amountStr.isEmpty()) {
            etAmount.setError("Please enter amount");
            return false;
        }
        if (Double.parseDouble(amountStr) <= 0) {
            etAmount.setError("Amount must be greater than zero");
            return false;
        }
        if (selectedCategory.isEmpty()) {
            Toast.makeText(this, "⚠️ Please select a category", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "⚠️ Please select a date", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }
}
