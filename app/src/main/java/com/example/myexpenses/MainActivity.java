package com.example.myexpenses;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class MainActivity extends AppCompatActivity implements CategoryAdapter.Listener {

    private ExpenseDatabase db;
    private CategoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = ExpenseDatabase.getInstance(this);

        EditText etName = findViewById(R.id.etName);
        EditText etBudget = findViewById(R.id.etBudget);
        Button btnAdd = findViewById(R.id.btnAdd);
        RecyclerView rv = findViewById(R.id.recyclerView);

        adapter = new CategoryAdapter(this);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        db.categoryDao().getCategoriesWithTotal()
                .observe(this, list -> adapter.setItems(list));

        // الإضافي: مجموع كل المصاريف بشريط العنوان
        db.expenseDao().getTotalAll().observe(this, total -> {
            double value = total == null ? 0 : total;
            setTitle(getString(R.string.total_title, String.valueOf(value)));
        });

        btnAdd.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String budgetStr = etBudget.getText().toString().trim();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(budgetStr)) {
                Toast.makeText(this, "املأ الاسم والميزانية", Toast.LENGTH_SHORT).show();
                return;
            }

            double budget = Double.parseDouble(budgetStr);
            Category category = new Category(name, budget);

            ExpenseDatabase.databaseWriteExecutor.execute(() ->
                    db.categoryDao().insert(category));

            etName.setText("");
            etBudget.setText("");
        });
    }

    @Override
    public void onClick(CategoryTotal item) {
        Intent intent = new Intent(this, ExpensesActivity.class);
        intent.putExtra(ExpensesActivity.EXTRA_CATEGORY_ID, item.id);
        intent.putExtra(ExpensesActivity.EXTRA_CATEGORY_NAME, item.name);
        startActivity(intent);
    }

    @Override
    public void onLongClick(CategoryTotal item) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_title)
                .setMessage(getString(R.string.delete_category_message, item.name))
                .setPositiveButton(R.string.delete, (dialog, which) ->
                        ExpenseDatabase.databaseWriteExecutor.execute(() ->
                                db.categoryDao().deleteById(item.id)))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}