package com.example.veggieexpress.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.veggieexpress.R;
import com.example.veggieexpress.utils.ThemeManager;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import java.util.ArrayList;
import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {
    private Button btnManageProducts, btnManageCategories, btnManageOrders, btnManageFeedback, btnViewReports;
    private BarChart barChartOrders, barChartRevenue;
    private PieChart pieChartCategories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Apply seasonal theme
        ThemeManager.FestivalTheme currentTheme = ThemeManager.getCurrentTheme(this);
        findViewById(R.id.mainLayout).setBackgroundColor(currentTheme.getBackgroundColor());

        boolean isAdmin = getSharedPreferences("user_session", MODE_PRIVATE).getBoolean("isAdmin", false);
        if (!isAdmin) {
            Toast.makeText(this, "Access denied: Admins only", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnManageProducts = findViewById(R.id.btnManageProducts);
        btnManageCategories = findViewById(R.id.btnManageCategories);
        btnManageOrders = findViewById(R.id.btnManageOrders);
        btnManageFeedback = findViewById(R.id.btnManageFeedback);
        btnViewReports = findViewById(R.id.btnViewReports);
        
        barChartOrders = findViewById(R.id.barChartOrders);
        barChartRevenue = findViewById(R.id.barChartRevenue);
        pieChartCategories = findViewById(R.id.pieChartCategories);

        btnManageProducts.setOnClickListener(v -> startActivity(new Intent(this, AdminProductActivity.class)));
        btnManageCategories.setOnClickListener(v -> startActivity(new Intent(this, AdminCategoryActivity.class)));
        btnManageOrders.setOnClickListener(v -> startActivity(new Intent(this, AdminOrderActivity.class)));
        btnManageFeedback.setOnClickListener(v -> startActivity(new Intent(this, AdminFeedbackActivity.class)));
        btnViewReports.setOnClickListener(v -> startActivity(new Intent(this, AdminReportActivity.class)));

        setupCharts();
        loadAnalyticsData();
    }

    private void setupCharts() {
        ThemeManager.FestivalTheme currentTheme = ThemeManager.getCurrentTheme(this);
        
        // Setup Orders Chart
        setupBarChart(barChartOrders, "Daily Orders", currentTheme);
        
        // Setup Revenue Chart
        setupBarChart(barChartRevenue, "Daily Revenue", currentTheme);
        
        // Setup Categories Pie Chart
        setupPieChart(pieChartCategories, currentTheme);
    }

    private void setupBarChart(BarChart chart, String title, ThemeManager.FestivalTheme theme) {
        chart.getDescription().setText(title);
        chart.getDescription().setTextColor(theme.getPrimaryColor());
        chart.setDrawGridBackground(false);
        chart.setDrawBarShadow(false);
        chart.setDrawValueAboveBar(true);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);

        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setDrawGridLines(true);
        leftAxis.setAxisMinimum(0f);

        YAxis rightAxis = chart.getAxisRight();
        rightAxis.setEnabled(false);
    }

    private void setupPieChart(PieChart chart, ThemeManager.FestivalTheme theme) {
        chart.getDescription().setText("Product Categories");
        chart.getDescription().setTextColor(theme.getPrimaryColor());
        chart.setDrawHoleEnabled(true);
        chart.setHoleColor(theme.getBackgroundColor());
        chart.setTransparentCircleColor(theme.getBackgroundColor());
        chart.setTransparentCircleAlpha(110);
        chart.setHoleRadius(58f);
        chart.setTransparentCircleRadius(61f);
        chart.setDrawCenterText(true);
        chart.setCenterText("Categories");
        chart.setCenterTextColor(theme.getPrimaryColor());
    }

    private void loadAnalyticsData() {
        // Sample data for demo - in real app, load from database
        loadOrdersData();
        loadRevenueData();
        loadCategoriesData();
    }

    private void loadOrdersData() {
        List<BarEntry> entries = new ArrayList<>();
        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        
        for (int i = 0; i < 7; i++) {
            entries.add(new BarEntry(i, (float) (Math.random() * 20 + 5)));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Orders");
        dataSet.setColor(ThemeManager.getCurrentTheme(this).getPrimaryColor());
        dataSet.setValueTextColor(ThemeManager.getCurrentTheme(this).getPrimaryColor());

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.8f);

        barChartOrders.setData(barData);
        barChartOrders.getXAxis().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;
                if (index >= 0 && index < days.length) {
                    return days[index];
                }
                return "";
            }
        });

        barChartOrders.invalidate();
    }

    private void loadRevenueData() {
        List<BarEntry> entries = new ArrayList<>();
        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        
        for (int i = 0; i < 7; i++) {
            entries.add(new BarEntry(i, (float) (Math.random() * 5000 + 1000)));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Revenue (₹)");
        dataSet.setColor(ThemeManager.getCurrentTheme(this).getAccentColor());
        dataSet.setValueTextColor(ThemeManager.getCurrentTheme(this).getPrimaryColor());

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.8f);

        barChartRevenue.setData(barData);
        barChartRevenue.getXAxis().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;
                if (index >= 0 && index < days.length) {
                    return days[index];
                }
                return "";
            }
        });

        barChartRevenue.invalidate();
    }

    private void loadCategoriesData() {
        List<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(25f, "Grains"));
        entries.add(new PieEntry(20f, "Vegetables"));
        entries.add(new PieEntry(15f, "Fruits"));
        entries.add(new PieEntry(15f, "Dairy"));
        entries.add(new PieEntry(10f, "Spices"));
        entries.add(new PieEntry(15f, "Others"));

        PieDataSet dataSet = new PieDataSet(entries, "Categories");
        dataSet.setColors(new int[]{
            ThemeManager.getCurrentTheme(this).getPrimaryColor(),
            ThemeManager.getCurrentTheme(this).getAccentColor(),
            ThemeManager.getCurrentTheme(this).getLightAccentColor(),
            0xFF4CAF50, 0xFF8BC34A, 0xFFCDDC39
        });

        PieData pieData = new PieData(dataSet);
        pieData.setValueTextColor(ThemeManager.getCurrentTheme(this).getPrimaryColor());

        pieChartCategories.setData(pieData);
        pieChartCategories.invalidate();
    }
}
