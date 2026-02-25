package com.example.veggieexpress.view;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.veggieexpress.R;
import com.example.veggieexpress.viewmodel.PurchaseHistoryViewModel;
import java.util.List;

public class OrderHistoryActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private OrderHistoryAdapter orderHistoryAdapter;
    private PurchaseHistoryViewModel purchaseHistoryViewModel;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        recyclerView = findViewById(R.id.recyclerViewOrderHistory);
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
        purchaseHistoryViewModel.getPurchaseHistoryByUsername(username).observe(this, orderHistory -> {
            orderHistoryAdapter.setOrderHistory(orderHistory);
        });
    }
}
