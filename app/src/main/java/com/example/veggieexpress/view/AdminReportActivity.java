package com.example.veggieexpress.view;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.veggieexpress.R;
import com.example.veggieexpress.model.Order;
import com.example.veggieexpress.viewmodel.OrderViewModel;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminReportActivity extends AppCompatActivity {
    private TextView tvTotalOrders, tvTotalSales, tvStatusBreakdown, tvPaymentBreakdown;
    private OrderViewModel orderViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_report);

        tvTotalOrders = findViewById(R.id.tvTotalOrders);
        tvTotalSales = findViewById(R.id.tvTotalSales);
        tvStatusBreakdown = findViewById(R.id.tvStatusBreakdown);
        tvPaymentBreakdown = findViewById(R.id.tvPaymentBreakdown);

        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);
        orderViewModel.getAllOrders().observe(this, this::showStats);
    }

    private void showStats(List<Order> orders) {
        int totalOrders = orders.size();
        double totalSales = 0;
        Map<String, Integer> statusMap = new HashMap<>();
        Map<String, Integer> paymentMap = new HashMap<>();
        for (Order o : orders) {
            totalSales += o.getTotalAmount();
            statusMap.put(o.getStatus(), statusMap.getOrDefault(o.getStatus(), 0) + 1);
            paymentMap.put(o.getPaymentMode(), paymentMap.getOrDefault(o.getPaymentMode(), 0) + 1);
        }
        tvTotalOrders.setText("Total Orders: " + totalOrders);
        tvTotalSales.setText("Total Sales: ₹" + String.format("%.2f", totalSales));
        StringBuilder statusStr = new StringBuilder();
        for (String status : statusMap.keySet()) {
            statusStr.append(status).append(": ").append(statusMap.get(status)).append("\n");
        }
        tvStatusBreakdown.setText("Order Statuses:\n" + statusStr.toString());
        StringBuilder paymentStr = new StringBuilder();
        for (String pay : paymentMap.keySet()) {
            paymentStr.append(pay).append(": ").append(paymentMap.get(pay)).append("\n");
        }
        tvPaymentBreakdown.setText("Payment Methods:\n" + paymentStr.toString());
    }
}
