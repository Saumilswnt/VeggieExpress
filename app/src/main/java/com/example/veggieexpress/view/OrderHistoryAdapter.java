package com.example.veggieexpress.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.veggieexpress.R;
import com.example.veggieexpress.model.PurchaseHistoryEntity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.OrderHistoryViewHolder> {
    private List<PurchaseHistoryEntity> orderHistory = new ArrayList<>();

    public void setOrderHistory(List<PurchaseHistoryEntity> orderHistory) {
        this.orderHistory = orderHistory;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderHistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_history, parent, false);
        return new OrderHistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderHistoryViewHolder holder, int position) {
        PurchaseHistoryEntity history = orderHistory.get(position);
        holder.bind(history);
    }

    @Override
    public int getItemCount() {
        return orderHistory.size();
    }

    static class OrderHistoryViewHolder extends RecyclerView.ViewHolder {
        private TextView tvOrderId, tvDate, tvAmount, tvPaymentMode;

        public OrderHistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvPaymentMode = itemView.findViewById(R.id.tvPaymentMode);
        }

        public void bind(PurchaseHistoryEntity history) {
            tvOrderId.setText("Order ID: ORD" + history.getOrderId());
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault());
            tvDate.setText(dateFormat.format(new Date(history.getDate())));
            
            tvAmount.setText("₹" + String.format("%.2f", history.getTotalAmount()));
            tvPaymentMode.setText(history.getPaymentMode());
        }
    }
}