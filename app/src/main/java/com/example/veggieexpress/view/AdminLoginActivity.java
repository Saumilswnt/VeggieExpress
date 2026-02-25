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

public class AdminLoginActivity extends AppCompatActivity {
    private EditText etUsername, etPassword;
    private Button btnLogin, btnRegister, btnCustomerLogin;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        // Apply seasonal theme
        ThemeManager.FestivalTheme currentTheme = ThemeManager.getCurrentTheme(this);
        findViewById(R.id.mainLayout).setBackgroundColor(currentTheme.getBackgroundColor());

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        btnCustomerLogin = findViewById(R.id.btnCustomerLogin);

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        btnLogin.setOnClickListener(v -> login());
        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(AdminLoginActivity.this, AdminRegisterActivity.class);
            startActivity(intent);
        });
        btnCustomerLogin.setOnClickListener(v -> {
            Intent intent = new Intent(AdminLoginActivity.this, CustomerLoginActivity.class);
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
            if (user != null && user.getPassword().equals(password) && user.isAdmin()) {
                // Save session (SharedPreferences)
                getSharedPreferences("user_session", MODE_PRIVATE).edit()
                        .putInt("userId", user.getUserId())
                        .putString("username", user.getUsername())
                        .putBoolean("isAdmin", true)
                        .apply();
                
                Toast.makeText(this, "🔧 Admin access granted!", Toast.LENGTH_SHORT).show();
                
                // Redirect to AdminDashboardActivity
                Intent intent = new Intent(AdminLoginActivity.this, AdminDashboardActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "❌ Invalid admin credentials", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
