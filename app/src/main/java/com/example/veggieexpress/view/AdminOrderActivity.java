package com.example.veggieexpress.view;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.veggieexpress.R;
import com.example.veggieexpress.model.Order;
import com.example.veggieexpress.repository.OrderRepository;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.example.veggieexpress.viewmodel.OrderViewModel;
import java.util.List;

public class AdminOrderActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private AdminOrderAdapter orderAdapter;
    private OrderViewModel orderViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_order);

        recyclerView = findViewById(R.id.recyclerViewAdminOrders);
        orderAdapter = new AdminOrderAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(orderAdapter);

        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);
        orderViewModel.getAllOrders().observe(this, orders -> {
            orderAdapter.setOrders(orders);
        });

        orderAdapter.setOnStatusChangeListener((order, newStatus) -> {
            // Update in Firebase
            DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("orders");
            order.setStatus(newStatus);
            dbRef.child(String.valueOf(order.getOrderId())).setValue(order);
            // Update in Room
            OrderRepository.getInstance(this).insert(order);
            Toast.makeText(this, "Order status updated to: " + newStatus, Toast.LENGTH_SHORT).show();
        });
    }
}
