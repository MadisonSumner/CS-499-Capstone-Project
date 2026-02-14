package edu.snhu.cs360_project_madison_sumner.Ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

import edu.snhu.cs360_project_madison_sumner.Application.InventoryService;
import edu.snhu.cs360_project_madison_sumner.Domain.Category;
import edu.snhu.cs360_project_madison_sumner.Domain.DomainResult;
import edu.snhu.cs360_project_madison_sumner.Domain.InventoryItem;
import edu.snhu.cs360_project_madison_sumner.Domain.InventoryItemFactory;
import edu.snhu.cs360_project_madison_sumner.Infrastructure.InventoryRepository;
import edu.snhu.cs360_project_madison_sumner.Infrastructure.SmsHandler;
import edu.snhu.cs360_project_madison_sumner.R;

public class InventoryActivity extends AppCompatActivity {
    private LinearLayout m_itemContainer;
    private Button m_addButton;
    private Button m_shoppingListButton;
    private Button m_viewCategoryButton;
    private Spinner m_categoryFilterSpinner;

    public List<InventoryItem> m_inventoryList;
    private InventoryRepository inventoryRepository;
    private InventoryService inventoryService;

    private SmsHandler smsHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_inventory);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        //make database
        inventoryRepository = new InventoryRepository(this);
        inventoryService = new InventoryService(inventoryRepository);

        //Get all field within the layout
        m_itemContainer = findViewById(R.id.itemContainer);
        m_addButton = findViewById(R.id.addButton);
        m_viewCategoryButton = findViewById(R.id.viewCategoryButton);
        m_shoppingListButton = findViewById(R.id.shoppingListButton);
        m_categoryFilterSpinner = findViewById(R.id.categoryFilterSpinner);

        LoadCategorySpinner();
        loadInventory();

        // set objects
        smsHandler = new SmsHandler(this);

        // Prompt for SMS permission immediately after login
        smsHandler.checkSmsPermissions();

        //Setting the button listeners
        SetListenerOnCategorySpinner();
        m_shoppingListButton.setOnClickListener(v -> showShoppingListDialog());
        m_viewCategoryButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, CategoryActivity.class);
            startActivity(intent);
        });
        m_addButton.setOnClickListener(v -> {
            addItem();
            loadInventory();
        });
    }

    private void LoadCategorySpinner(){
        List<Category> categories = inventoryRepository.getAllCategories();
        List<String> categoryNames = new ArrayList<>();
        categoryNames.add("All"); // option to show all items
        for (Category c : categories) {
            categoryNames.add(c.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categoryNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        m_categoryFilterSpinner.setAdapter(adapter);
    }

    private void SetListenerOnCategorySpinner(){
        m_categoryFilterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = parent.getItemAtPosition(position).toString();
                if (selected.equals("All")) {
                    m_inventoryList = inventoryService.getAllItems();
                } else {
                    m_inventoryList = inventoryService.getItemsByCategory(id);
                }
                refreshInventoryDisplay();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
    //database call
    private void loadInventory(){
        m_inventoryList = inventoryService.getAllItems();
        refreshInventoryDisplay();
    }
    //database call
    private void addItem(){
        inventoryService.addItem(
                InventoryItemFactory.create("New Item", 1)
        );
    }

    private void refreshInventoryDisplay() {
        m_itemContainer.removeAllViews();

        for (int i = 0; i < m_inventoryList.size(); i++) {
            InventoryItem item = m_inventoryList.get(i);

            // Create horizontal layout for each item
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(8, 8, 8, 8);

            // Name
            TextView nameView = new TextView(this);
            nameView.setText(item.getName());
            nameView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2));

            // Quantity
            TextView qtyView = new TextView(this);
            qtyView.setText("Qty: " + item.getQuantity());
            qtyView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

            // Created At
            TextView createdAtView = new TextView(this);
            createdAtView.setText("Created: " + item.getFormattedCreatedAt());
            createdAtView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

            // Edit button
            Button editButton = new Button(this);
            editButton.setText("Edit");
            editButton.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));

            InventoryItem currentItem = item;
            editButton.setOnClickListener(v -> showEditDialog(currentItem.getId()));
            // Delete button
            Button deleteButton = new Button(this);
            deleteButton.setText("Delete");
            deleteButton.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            deleteButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    deleteItem(currentItem.getId());
                    loadInventory();
                }
            });

            row.addView(nameView);
            row.addView(qtyView);
            row.addView(createdAtView);
            row.addView(editButton);
            row.addView(deleteButton);

            m_itemContainer.addView(row);
        }
    }
    //database call
    private void deleteItem(int id){
        inventoryRepository.deleteItem(id);
    }
    private void showEditDialog(int index) {
        InventoryItem item = inventoryRepository.getItemById(index);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Item");

        // Create a layout for the dialog
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        // Input for name
        EditText nameInput = new EditText(this);
        nameInput.setHint("Item name");
        nameInput.setText(item.getName());
        layout.addView(nameInput);

        // Input for quantity
        EditText qtyInput = new EditText(this);
        qtyInput.setHint("Quantity");
        qtyInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        qtyInput.setText(String.valueOf(item.getQuantity()));
        layout.addView(qtyInput);

        // Input for threshold
        EditText thresholdInput = new EditText(this);
        thresholdInput.setHint("Low stock threshold");
        thresholdInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        thresholdInput.setText(String.valueOf(item.getLowStockThreshold()));
        layout.addView(thresholdInput);

        // --- Category Dropdown (Spinner) ---
        Spinner categorySpinner = new Spinner(this);
        List<Category> categories = inventoryRepository.getAllCategories(); // get all categories
        List<String> categoryNames = new ArrayList<>();
        int selectedIndex = 0;
        for (int i = 0; i < categories.size(); i++) {
            Category c = categories.get(i);
            categoryNames.add(c.getName());
            if (c.getId() == item.getCategory().getId()) {
                selectedIndex = i; // preselect current category
            }
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categoryNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);
        categorySpinner.setSelection(selectedIndex);
        layout.addView(categorySpinner);

        builder.setView(layout);

        // Buttons
        builder.setPositiveButton("Save", (dialog, which) -> {
            String newName = nameInput.getText().toString().trim();
            String qtyStr = qtyInput.getText().toString().trim();
            String thresholdStr = thresholdInput.getText().toString().trim();
            int selectedCategoryIndex = categorySpinner.getSelectedItemPosition();
            Category selectedCategory = categories.get(selectedCategoryIndex);

            if (newName.isEmpty() || qtyStr.isEmpty() || thresholdStr.isEmpty()) {
                Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int newQty;
            int newThreshold;
            try {
                newQty = Integer.parseInt(qtyStr);
                newThreshold = Integer.parseInt(thresholdStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Quantity and Threshold must be a number", Toast.LENGTH_SHORT).show();
                return;
            }

            // --- Domain validation & update ---
            DomainResult<InventoryItem> nameResult = item.setName(newName);
            DomainResult<InventoryItem> qtyResult = item.setQuantity(newQty);
            DomainResult<InventoryItem> thresholdResult = item.setThreshold(newThreshold);
            item.setCategory(selectedCategory); // update category

            if (!nameResult.isSuccess()) {
                Toast.makeText(this, nameResult.getErrorMessage(), Toast.LENGTH_SHORT).show();
                return;
            }

            if (!qtyResult.isSuccess()) {
                Toast.makeText(this, qtyResult.getErrorMessage(), Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, "Item Updated", Toast.LENGTH_SHORT).show();

            // --- Persist and refresh UI ---
            inventoryService.updateItem(item);
            loadInventory();
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }



    private void showShoppingListDialog() {
        List<InventoryItem> shoppingList = inventoryService.getShoppingList();

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Shopping List");

        if (shoppingList.isEmpty()) {
            builder.setMessage("No items need restocking");
        } else {
            StringBuilder message = new StringBuilder();

            for (InventoryItem item : shoppingList) {
                message.append("• ")
                        .append(item.getName())
                        .append(" (Qty: ")
                        .append(item.getQuantity())
                        .append(", Threshold: ")
                        .append(item.getLowStockThreshold())
                        .append(")\n");
            }

            builder.setMessage(message.toString());
        }

        builder.setPositiveButton("Close", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

}

