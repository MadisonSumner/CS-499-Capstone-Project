package edu.snhu.cs360_project_madison_sumner.Ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import edu.snhu.cs360_project_madison_sumner.Application.InventoryService;
import edu.snhu.cs360_project_madison_sumner.Domain.Category;
import edu.snhu.cs360_project_madison_sumner.Domain.CategoryFactory;
import edu.snhu.cs360_project_madison_sumner.Domain.DomainResult;
import edu.snhu.cs360_project_madison_sumner.Domain.InventoryItem;
import edu.snhu.cs360_project_madison_sumner.Domain.InventoryItemFactory;
import edu.snhu.cs360_project_madison_sumner.Infrastructure.InventoryRepository;
import edu.snhu.cs360_project_madison_sumner.R;

public class CategoryActivity extends AppCompatActivity {
    private LinearLayout m_categoryContainer;
    private Button m_addCategoryButton;
    private Button m_backButton;
    private InventoryService inventoryService; // reuse your existing service
    private List<Category> m_categories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        m_categoryContainer = findViewById(R.id.categoryListContainer);
        m_addCategoryButton = findViewById(R.id.addCategoryButton);
        m_backButton = findViewById(R.id.backButton);

        // Initialize service
        inventoryService = new InventoryService(new InventoryRepository(this));

        loadCategories();
        m_addCategoryButton.setOnClickListener(v -> {
            addCategory();
            loadCategories();
        });
        m_backButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, InventoryActivity.class);
            startActivity(intent);
        });
    }

    private void loadCategories() {
        m_categories = inventoryService.getAllCategories();
        refreshCategoryDisplay();
    }

    private void refreshCategoryDisplay() {
        m_categoryContainer.removeAllViews();

        for (Category category : m_categories) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(8, 8, 8, 8);

            TextView nameView = new TextView(this);
            nameView.setText(category.getName());
            nameView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2));

            Button editButton = new Button(this);
            editButton.setText("Edit");
            editButton.setOnClickListener(v -> showEditDialog(category));

//            Button deleteButton = new Button(this);
//            deleteButton.setText("Delete");
//            deleteButton.setOnClickListener(v -> {
//                inventoryService.deleteCategory(category.getId()); // you’d need to implement delete
//                loadCategories();
//            });

            row.addView(nameView);
            row.addView(editButton);
//            row.addView(deleteButton);

            m_categoryContainer.addView(row);
        }
    }

    private void addCategory() {
        // Could open AlertDialog to enter a new category name
        inventoryService.addCategory(
                CategoryFactory.create("New Category")
        );
    }

    private void showEditDialog(Category categoryToEdit) {
        // AlertDialog to edit the category name
        Category category = inventoryService.getCategory(categoryToEdit.getId());

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Category");

        // Create a layout for the dialog
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        // Input for name
        EditText nameInput = new EditText(this);
        nameInput.setHint("Category name");
        nameInput.setText(category.getName());
        layout.addView(nameInput);

        builder.setView(layout);

        // Buttons
        builder.setPositiveButton("Save", (dialog, which) -> {
            String newName = nameInput.getText().toString().trim();

            if (newName.isEmpty()) {
                Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // --- Domain validation & update ---
            DomainResult<Category> nameResult = category.setName(newName);

            if (!nameResult.isSuccess()) {
                Toast.makeText(this, nameResult.getErrorMessage(), Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, "Category Updated", Toast.LENGTH_SHORT).show();

            // --- Persist and refresh UI ---
            inventoryService.updateCategory(category);
            loadCategories();
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}
