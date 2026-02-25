package com.example.veggieexpress.view;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.veggieexpress.R;
import com.example.veggieexpress.model.Order;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.OrderViewHolder> {
    private List<Order> orders = new ArrayList<>();
    private OnStatusChangeListener statusChangeListener;

    public interface OnStatusChangeListener {
        void onStatusChange(Order order, String newStatus);
    }

    public void setOnStatusChangeListener(OnStatusChangeListener listener) {
        this.statusChangeListener = listener;
    }
    public void setOrders(List<Order> orders) {
        this.orders = orders;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.tvOrderId.setText("Order #" + order.getOrderId());
        holder.tvStatus.setText("Status: " + order.getStatus());
        holder.tvPaymentType.setText("Payment: " + order.getPaymentMode());
        holder.tvTimestamp.setText("Time: " + android.text.format.DateFormat.format("dd MMM yyyy HH:mm", order.getTimestamp()));
        String splitInfo = order.getSplitInfo();
        if (splitInfo != null && !splitInfo.isEmpty()) {
            try {
                JSONObject obj = new JSONObject(splitInfo);
                int numPeople = obj.getInt("numPeople");
                double share = obj.getDouble("share");
                holder.tvSplitInfo.setText("Split: " + numPeople + " x ₹" + String.format("%.2f", share));
            } catch (Exception e) {
                holder.tvSplitInfo.setText("");
            }
        } else {
            holder.tvSplitInfo.setText("");
        }
        holder.btnChangeStatus.setOnClickListener(v -> {
            String[] statuses = {"Placed", "Processing", "Delivered", "Cancelled"};
            new AlertDialog.Builder(holder.itemView.getContext())
                .setTitle("Change Order Status")
                .setItems(statuses, (dialog, which) -> {
                    if (statusChangeListener != null) statusChangeListener.onStatusChange(order, statuses[which]);
                })
                .show();
        });
    }

    @Override
    public int getItemCount() {
        return orders != null ? orders.size() : 0;
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvStatus, tvPaymentType, tvTimestamp, tvSplitInfo;
        Button btnChangeStatus;
        OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvAdminOrderId);
            tvStatus = itemView.findViewById(R.id.tvAdminOrderStatus);
            tvPaymentType = itemView.findViewById(R.id.tvAdminOrderPaymentType);
            tvTimestamp = itemView.findViewById(R.id.tvAdminOrderTimestamp);
            tvSplitInfo = itemView.findViewById(R.id.tvAdminOrderSplitInfo);
            btnChangeStatus = itemView.findViewById(R.id.btnChangeOrderStatus);
        }
    }
}
