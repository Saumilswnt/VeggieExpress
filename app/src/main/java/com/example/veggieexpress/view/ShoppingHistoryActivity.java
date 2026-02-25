package com.example.veggieexpress.view;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.veggieexpress.R;
import com.example.veggieexpress.model.PurchaseHistoryEntity;
import com.example.veggieexpress.viewmodel.PurchaseHistoryViewModel;
import com.example.veggieexpress.utils.ThemeManager;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ShoppingHistoryActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private OrderHistoryAdapter orderHistoryAdapter;
    private BarChart barChart;
    private LineChart lineChart;
    private Button btnDaily, btnWeekly, btnMonthly, btnExportSummary;
    private TextView tvSummary;
    private PurchaseHistoryViewModel purchaseHistoryViewModel;
    private List<PurchaseHistoryEntity> purchaseHistory = new ArrayList<>();
    private String username;
    private String currentFilter = "Daily";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shopping_history);

        // Apply seasonal theme
        ThemeManager.FestivalTheme currentTheme = ThemeManager.getCurrentTheme(this);
        findViewById(R.id.mainLayout).setBackgroundColor(currentTheme.getBackgroundColor());

        recyclerView = findViewById(R.id.recyclerViewOrderHistory);
        barChart = findViewById(R.id.barChart);
        lineChart = findViewById(R.id.lineChart);
        btnDaily = findViewById(R.id.btnDaily);
        btnWeekly = findViewById(R.id.btnWeekly);
        btnMonthly = findViewById(R.id.btnMonthly);
        btnExportSummary = findViewById(R.id.btnExportSummary);
        tvSummary = findViewById(R.id.tvSummary);

        orderHistoryAdapter = new OrderHistoryAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(orderHistoryAdapter);

        purchaseHistoryViewModel = new ViewModelProvider(this).get(PurchaseHistoryViewModel.class);

        username = getSharedPreferences("user_session", MODE_PRIVATE).getString("username", "");
        if (username.isEmpty()) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupCharts();
        setupButtons();

        purchaseHistoryViewModel.getPurchaseHistoryByUsername(username).observe(this, history -> {
            purchaseHistory = history;
            orderHistoryAdapter.setOrderHistory(history);
            updateCharts();
            updateSummary();
        });
    }

    private void setupCharts() {
        // Setup Bar Chart
        barChart.getDescription().setText("Spending by " + currentFilter);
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

        // Setup Line Chart
        lineChart.getDescription().setText("Spending Trend");
        lineChart.getDescription().setTextColor(ThemeManager.getCurrentTheme(this).getPrimaryColor());
        lineChart.setDrawGridBackground(false);
        lineChart.setDrawBorders(false);

        XAxis xAxisLine = lineChart.getXAxis();
        xAxisLine.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxisLine.setDrawGridLines(false);
        xAxisLine.setGranularity(1f);

        YAxis leftAxisLine = lineChart.getAxisLeft();
        leftAxisLine.setDrawGridLines(true);
        leftAxisLine.setAxisMinimum(0f);

        YAxis rightAxisLine = lineChart.getAxisRight();
        rightAxisLine.setEnabled(false);
    }

    private void setupButtons() {
        btnDaily.setOnClickListener(v -> {
            currentFilter = "Daily";
            updateCharts();
            updateButtonStates();
        });

        btnWeekly.setOnClickListener(v -> {
            currentFilter = "Weekly";
            updateCharts();
            updateButtonStates();
        });

        btnMonthly.setOnClickListener(v -> {
            currentFilter = "Monthly";
            updateCharts();
            updateButtonStates();
        });

        btnExportSummary.setOnClickListener(v -> exportSummary());

        updateButtonStates();
    }

    private void updateButtonStates() {
        btnDaily.setBackgroundColor(currentFilter.equals("Daily") ? 
            ThemeManager.getCurrentTheme(this).getPrimaryColor() : 
            ThemeManager.getCurrentTheme(this).getLightAccentColor());
        btnWeekly.setBackgroundColor(currentFilter.equals("Weekly") ? 
            ThemeManager.getCurrentTheme(this).getPrimaryColor() : 
            ThemeManager.getCurrentTheme(this).getLightAccentColor());
        btnMonthly.setBackgroundColor(currentFilter.equals("Monthly") ? 
            ThemeManager.getCurrentTheme(this).getPrimaryColor() : 
            ThemeManager.getCurrentTheme(this).getLightAccentColor());
    }

    private void updateCharts() {
        updateBarChart();
        updateLineChart();
    }

    private void updateBarChart() {
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM", Locale.getDefault());

        for (int i = 6; i >= 0; i--) {
            calendar.setTime(new Date());
            if (currentFilter.equals("Daily")) {
                calendar.add(Calendar.DAY_OF_MONTH, -i);
            } else if (currentFilter.equals("Weekly")) {
                calendar.add(Calendar.WEEK_OF_YEAR, -i);
            } else {
                calendar.add(Calendar.MONTH, -i);
            }

            double total = getTotalForPeriod(calendar.getTimeInMillis());
            entries.add(new BarEntry(6 - i, (float) total));
            labels.add(dateFormat.format(calendar.getTime()));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Amount Spent");
        dataSet.setColor(ThemeManager.getCurrentTheme(this).getPrimaryColor());
        dataSet.setValueTextColor(ThemeManager.getCurrentTheme(this).getPrimaryColor());

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.8f);

        barChart.setData(barData);
        barChart.getXAxis().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;
                if (index >= 0 && index < labels.size()) {
                    return labels.get(index);
                }
                return "";
            }
        });

        barChart.invalidate();
    }

    private void updateLineChart() {
        List<Entry> entries = new ArrayList<>();

        Calendar calendar = Calendar.getInstance();
        for (int i = purchaseHistory.size() - 1; i >= 0; i--) {
            PurchaseHistoryEntity history = purchaseHistory.get(i);
            entries.add(new Entry(purchaseHistory.size() - 1 - i, (float) history.getTotalAmount()));
        }

        LineDataSet dataSet = new LineDataSet(entries, "Spending Trend");
        dataSet.setColor(ThemeManager.getCurrentTheme(this).getPrimaryColor());
        dataSet.setCircleColor(ThemeManager.getCurrentTheme(this).getPrimaryColor());
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setValueTextColor(ThemeManager.getCurrentTheme(this).getPrimaryColor());

        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);
        lineChart.invalidate();
    }

    private double getTotalForPeriod(long timestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        
        double total = 0;
        for (PurchaseHistoryEntity history : purchaseHistory) {
            Calendar historyCalendar = Calendar.getInstance();
            historyCalendar.setTimeInMillis(history.getDate());
            
            boolean matches = false;
            if (currentFilter.equals("Daily")) {
                matches = calendar.get(Calendar.DAY_OF_YEAR) == historyCalendar.get(Calendar.DAY_OF_YEAR) &&
                         calendar.get(Calendar.YEAR) == historyCalendar.get(Calendar.YEAR);
            } else if (currentFilter.equals("Weekly")) {
                matches = calendar.get(Calendar.WEEK_OF_YEAR) == historyCalendar.get(Calendar.WEEK_OF_YEAR) &&
                         calendar.get(Calendar.YEAR) == historyCalendar.get(Calendar.YEAR);
            } else {
                matches = calendar.get(Calendar.MONTH) == historyCalendar.get(Calendar.MONTH) &&
                         calendar.get(Calendar.YEAR) == historyCalendar.get(Calendar.YEAR);
            }
            
            if (matches) {
                total += history.getTotalAmount();
            }
        }
        return total;
    }

    private void updateSummary() {
        int totalOrders = purchaseHistory.size();
        double totalSpent = 0;
        for (PurchaseHistoryEntity history : purchaseHistory) {
            totalSpent += history.getTotalAmount();
        }
        double averageSpend = totalOrders > 0 ? totalSpent / totalOrders : 0;

        String summary = "📊 Shopping Summary\n" +
                        "Total Orders: " + totalOrders + "\n" +
                        "Total Spent: ₹" + String.format("%.2f", totalSpent) + "\n" +
                        "Average Spend: ₹" + String.format("%.2f", averageSpend) + "/order";
        
        tvSummary.setText(summary);
    }

    private void exportSummary() {
        int totalOrders = purchaseHistory.size();
        double totalSpent = 0;
        for (PurchaseHistoryEntity history : purchaseHistory) {
            totalSpent += history.getTotalAmount();
        }
        double averageSpend = totalOrders > 0 ? totalSpent / totalOrders : 0;

        String exportText = "🛍️ Grocery Hub - Shopping Summary\n" +
                           "Generated on: " + new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(new Date()) + "\n\n" +
                           "Total Orders: " + totalOrders + "\n" +
                           "Total Spent: ₹" + String.format("%.2f", totalSpent) + "\n" +
                           "Average Spend: ₹" + String.format("%.2f", averageSpend) + "/order\n\n" +
                           "Thank you for shopping with Grocery Hub! 🛍️";

        Toast.makeText(this, "📄 Summary exported to clipboard!", Toast.LENGTH_SHORT).show();
        
        // In a real app, you would copy to clipboard or save to file
        android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        android.content.ClipData clip = android.content.ClipData.newPlainText("Shopping Summary", exportText);
        clipboard.setPrimaryClip(clip);
    }
}
