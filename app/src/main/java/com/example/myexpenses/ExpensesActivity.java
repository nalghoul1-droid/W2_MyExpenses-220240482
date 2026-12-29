package com.example.myexpenses;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ExpensesActivity extends AppCompatActivity implements ExpenseAdapter.Listener {

    public static final String EXTRA_CATEGORY_ID = "category_id";
    public static final String EXTRA_CATEGORY_NAME = "category_name";

    private ExpenseDatabase db;
    private ExpenseAdapter adapter;
    private int categoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expenses);

        db = ExpenseDatabase.getInstance(this);

        categoryId = getIntent().getIntExtra(EXTRA_CATEGORY_ID, -1);
        String categoryName = getIntent().getStringExtra(EXTRA_CATEGORY_NAME);
        setTitle(categoryName);

        EditText etTitle = findViewById(R.id.etTitle);
        EditText etAmount = findViewById(R.id.etAmount);
        Button btnAdd = findViewById(R.id.btnAddExpense);
        RecyclerView rv = findViewById(R.id.recyclerExpenses);

        adapter = new ExpenseAdapter(this);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        db.expenseDao().getByCategory(categoryId)
                .observe(this, list -> adapter.setItems(list));

        btnAdd.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();

            if (TextUtils.isEmpty(title) || TextUtils.isEmpty(amountStr)) {
                Toast.makeText(this, "املأ الوصف والمبلغ", Toast.LENGTH_SHORT).show();
                return;
            }

            double amount = Double.parseDouble(amountStr);
            Expense expense = new Expense(categoryId, title, amount);

            ExpenseDatabase.databaseWriteExecutor.execute(() ->
                    db.expenseDao().insert(expense));

            etTitle.setText("");
            etAmount.setText("");
        });
    }

    @Override
    public void onLongClick(Expense expense) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_title)
                .setMessage(getString(R.string.delete_expense_message, expense.title))
                .setPositiveButton(R.string.delete, (dialog, which) ->
                        ExpenseDatabase.databaseWriteExecutor.execute(() ->
                                db.expenseDao().delete(expense)))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}