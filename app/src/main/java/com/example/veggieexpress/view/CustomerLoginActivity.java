package com.example.veggieexpress.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.veggieexpress.R;
import com.example.veggieexpress.viewmodel.UserViewModel;
import com.example.veggieexpress.utils.ThemeManager;

public class CustomerLoginActivity extends AppCompatActivity {
    private EditText etUsername, etPassword;
    private Button btnLogin, btnRegister, btnAdminLogin;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_login);

        // Apply seasonal theme
        ThemeManager.FestivalTheme currentTheme = ThemeManager.getCurrentTheme(this);
        findViewById(R.id.mainLayout).setBackgroundColor(currentTheme.getBackgroundColor());

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        btnAdminLogin = findViewById(R.id.btnAdminLogin);

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        btnLogin.setOnClickListener(v -> login());
        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(CustomerLoginActivity.this, CustomerRegisterActivity.class);
            startActivity(intent);
        });
        btnAdminLogin.setOnClickListener(v -> {
            Intent intent = new Intent(CustomerLoginActivity.this, AdminLoginActivity.class);
            startActivity(intent);
        });
    }

    private void login() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show();
            return;
        }
        
        userViewModel.getUserByUsername(username).observe(this, user -> {
            if (user != null && user.getPassword().equals(password) && !user.isAdmin()) {
                // Save session (SharedPreferences)
                getSharedPreferences("user_session", MODE_PRIVATE).edit()
                        .putInt("userId", user.getUserId())
                        .putString("username", user.getUsername())
                        .putBoolean("isAdmin", false)
                        .apply();
                
                Toast.makeText(this, "🎉 Welcome back, " + user.getUsername() + "!", Toast.LENGTH_SHORT).show();
                
                // Redirect to HomeActivity
                Intent intent = new Intent(CustomerLoginActivity.this, HomeActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "❌ Invalid credentials or admin account", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
