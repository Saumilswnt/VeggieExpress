package com.example.veggieexpress.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.veggieexpress.R;
import com.example.veggieexpress.model.Feedback;
import com.example.veggieexpress.viewmodel.FeedbackViewModel;
import com.example.veggieexpress.viewmodel.UserViewModel;
import com.example.veggieexpress.utils.ThemeManager;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import java.util.ArrayList;
import java.util.List;

public class SettingsActivity extends AppCompatActivity {
    private TextView tvUsername, tvAddress;
    private Button btnLogout, btnRateUs, btnFeedback, btnAboutUs;
    private BarChart barChart;
    private UserViewModel userViewModel;
    private FeedbackViewModel feedbackViewModel;
    private String username;
    private boolean isAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Apply seasonal theme
        ThemeManager.FestivalTheme currentTheme = ThemeManager.getCurrentTheme(this);
        findViewById(R.id.mainLayout).setBackgroundColor(currentTheme.getBackgroundColor());

        tvUsername = findViewById(R.id.tvUsername);
        tvAddress = findViewById(R.id.tvAddress);
        btnLogout = findViewById(R.id.btnLogout);
        btnRateUs = findViewById(R.id.btnRateUs);
        btnFeedback = findViewById(R.id.btnFeedback);
        btnAboutUs = findViewById(R.id.btnAboutUs);
        barChart = findViewById(R.id.barChart);

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        feedbackViewModel = new ViewModelProvider(this).get(FeedbackViewModel.class);

        username = getSharedPreferences("user_session", MODE_PRIVATE).getString("username", "");
        isAdmin = getSharedPreferences("user_session", MODE_PRIVATE).getBoolean("isAdmin", false);

        if (username.isEmpty()) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupButtons();
        loadUserInfo();
        
        if (isAdmin) {
            setupAdminChart();
        } else {
            barChart.setVisibility(View.GONE);
        }
    }

    private void setupButtons() {
        btnLogout.setOnClickListener(v -> logout());
        btnRateUs.setOnClickListener(v -> showRatingDialog());
        btnFeedback.setOnClickListener(v -> showFeedbackDialog());
        btnAboutUs.setOnClickListener(v -> showAboutUsDialog());
    }

    private void loadUserInfo() {
        userViewModel.getUserByUsername(username).observe(this, user -> {
            if (user != null) {
                tvUsername.setText("👤 " + user.getUsername());
                tvAddress.setText("📍 " + user.getAddress());
            }
        });
    }

    private void logout() {
        new AlertDialog.Builder(this)
            .setTitle("🚪 Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes", (dialog, which) -> {
                getSharedPreferences("user_session", MODE_PRIVATE).edit().clear().apply();
                Toast.makeText(this, "👋 Logged out successfully!", Toast.LENGTH_SHORT).show();
                
                Intent intent = new Intent(SettingsActivity.this, CustomerLoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            })
            .setNegativeButton("No", null)
            .show();
    }

    private void showRatingDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_rating, null);
        RatingBar ratingBar = dialogView.findViewById(R.id.ratingBar);
        EditText etMessage = dialogView.findViewById(R.id.etMessage);

        new AlertDialog.Builder(this)
            .setTitle("⭐ Rate Us")
            .setView(dialogView)
            .setPositiveButton("Submit", (dialog, which) -> {
                float rating = ratingBar.getRating();
                String message = etMessage.getText().toString().trim();
                
                if (rating > 0) {
                    Feedback feedback = new Feedback();
                    feedback.setUsername(username);
                    feedback.setRating(rating);
                    feedback.setMessage(message.isEmpty() ? "No message" : message);
                    feedback.setDate(System.currentTimeMillis());
                    
                    feedbackViewModel.insert(feedback);
                    Toast.makeText(this, "⭐ Thank you for your feedback!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Please select a rating", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showFeedbackDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_feedback, null);
        EditText etFeedback = dialogView.findViewById(R.id.etFeedback);

        new AlertDialog.Builder(this)
            .setTitle("💬 Send Feedback")
            .setView(dialogView)
            .setPositiveButton("Send", (dialog, which) -> {
                String feedback = etFeedback.getText().toString().trim();
                
                if (!feedback.isEmpty()) {
                    Feedback feedbackEntity = new Feedback();
                    feedbackEntity.setUsername(username);
                    feedbackEntity.setRating(0); // No rating for general feedback
                    feedbackEntity.setMessage(feedback);
                    feedbackEntity.setDate(System.currentTimeMillis());
                    
                    feedbackViewModel.insert(feedbackEntity);
                    Toast.makeText(this, "💬 Feedback sent successfully!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Please enter your feedback", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showAboutUsDialog() {
        String aboutText = "🛍️ Grocery Hub\n\n" +
                          "Founder: Arnav, Dhriti & Dhairya\n" +
                          "Co-Founder: Saumil\n" +
                          "Executives: Saumyaa\n" +
                          "Backend Developer: Dhairya \n\n" +
                          "Built with: Java + Room + MVVM\n\n" +
                          "Thank you for using Grocery Hub! 🛍️";

        new AlertDialog.Builder(this)
            .setTitle("ℹ️ About Us")
            .setMessage(aboutText)
            .setPositiveButton("OK", null)
            .show();
    }

    private void setupAdminChart() {
        barChart.getDescription().setText("Daily Customer Count");
        barChart.getDescription().setTextColor(ThemeManager.getCurrentTheme(this).getPrimaryColor());
        barChart.setDrawGridBackground(false);
        barChart.setDrawBarShadow(false);
        barChart.setDrawValueAboveBar(true);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);

        YAxis leftAxis = barChart.getAxisLeft();
        leftAxis.setDrawGridLines(true);
        leftAxis.setAxisMinimum(0f);

        YAxis rightAxis = barChart.getAxisRight();
        rightAxis.setEnabled(false);

        // Sample data for demo
        List<BarEntry> entries = new ArrayList<>();
        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        
        for (int i = 0; i < 7; i++) {
            entries.add(new BarEntry(i, (float) (Math.random() * 50 + 10)));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Customers");
        dataSet.setColor(ThemeManager.getCurrentTheme(this).getPrimaryColor());
        dataSet.setValueTextColor(ThemeManager.getCurrentTheme(this).getPrimaryColor());

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.8f);

        barChart.setData(barData);
        barChart.getXAxis().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;
                if (index >= 0 && index < days.length) {
                    return days[index];
                }
                return "";
            }
        });

        barChart.invalidate();
    }
}
