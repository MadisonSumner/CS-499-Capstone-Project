package edu.snhu.cs360_project_madison_sumner.Ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import edu.snhu.cs360_project_madison_sumner.Infrastructure.InventoryDbContext;
import edu.snhu.cs360_project_madison_sumner.Infrastructure.UserDbContext;
import edu.snhu.cs360_project_madison_sumner.R;

public class MainActivity extends AppCompatActivity {
    private Button m_loginButton, m_registerButton;
    private EditText m_usernameInput, m_passwordInput;
    private UserDbContext m_dbHelper;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        m_dbHelper = new UserDbContext(this);

        m_usernameInput = findViewById(R.id.usernameField);
        m_passwordInput = findViewById(R.id.passwordField);


        m_loginButton = findViewById(R.id.loginButton);
        m_loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AttemptToLogin();
            }
        });

        m_registerButton = findViewById(R.id.newUserButton);
        m_registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AttemptToRegisterAccount();
            }
        });
    }

    private void AttemptToRegisterAccount() {
        String username = m_usernameInput.getText().toString();
        String password = m_passwordInput.getText().toString();

        if(username.isEmpty() || password.isEmpty())
        {
            Toast.makeText(this, "Please Enter Username and Password Please", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = m_dbHelper.insertNewUser(username, password);
        if (success)
            Toast.makeText(this, "User registered!", Toast.LENGTH_SHORT).show();
        else
            Toast.makeText(this, "Error: Username may already exist.", Toast.LENGTH_SHORT).show();

    }

    public MainActivity AttemptToLogin()
    {
        String username = m_usernameInput.getText().toString();
        String password = m_passwordInput.getText().toString();

        if(username.isEmpty() || password.isEmpty())
        {
            Toast.makeText(this, "Please Enter Username and Password Please", Toast.LENGTH_SHORT).show();
            return this;
        }
        boolean success = m_dbHelper.HasUsernameAndPassword(username, password);
        if(success)
            LogUserIn();
        else
            Toast.makeText(this, "Username and password do not exist", Toast.LENGTH_SHORT).show();
        return this;
    }
    public MainActivity LogUserIn() {
        Intent intent;
        intent = new  Intent(this, Inventory.class);
        startActivity(intent);
        return this;
    }
}