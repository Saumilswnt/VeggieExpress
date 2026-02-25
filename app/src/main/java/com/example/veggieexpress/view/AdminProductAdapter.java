package com.example.veggieexpress.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.veggieexpress.R;
import com.example.veggieexpress.model.Product;
import com.example.veggieexpress.utils.ImageUtils;
import java.util.ArrayList;
import java.util.List;

public class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.ProductViewHolder> {
    private List<Product> products = new ArrayList<>();
    private OnEditListener editListener;
    private OnDeleteListener deleteListener;

    public interface OnEditListener {
        void onEdit(Product product);
    }
    public interface OnDeleteListener {
        void onDelete(Product product);
    }

    public void setOnEditListener(OnEditListener listener) {
        this.editListener = listener;
    }
    public void setOnDeleteListener(OnDeleteListener listener) {
        this.deleteListener = listener;
    }
    public void setProducts(List<Product> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);
        holder.tvName.setText(product.getName());
        holder.tvPrice.setText("₹" + product.getPrice());
        holder.tvCategory.setText("Category: " + product.getCategory());
        holder.tvStock.setText("Stock: " + product.getStock());
        /**
         * Admin product image load order:
         * 1. Try drawable resource matching normalized product name (lowercase, underscores only)
         * 2. Else use fallback placeholder
         */
        int imgResId = ImageUtils.getDrawableResId(holder.itemView.getContext(), product.getName());
        if (imgResId != 0) {
            holder.ivImage.setImageResource(imgResId);
        } else {
            holder.ivImage.setImageResource(R.drawable.ic_launcher_background);
        }
        holder.btnEdit.setOnClickListener(v -> {
            if (editListener != null) editListener.onEdit(product);
        });
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onDelete(product);
        });
    }

    @Override
    public int getItemCount() {
        return products != null ? products.size() : 0;
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvCategory, tvStock;
        ImageView ivImage;
        Button btnEdit, btnDelete;
        ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvAdminProductName);
            tvPrice = itemView.findViewById(R.id.tvAdminProductPrice);
            tvCategory = itemView.findViewById(R.id.tvAdminProductCategory);
            tvStock = itemView.findViewById(R.id.tvAdminProductStock);
            ivImage = itemView.findViewById(R.id.ivAdminProductImage);
            btnEdit = itemView.findViewById(R.id.btnEditProduct);
            btnDelete = itemView.findViewById(R.id.btnDeleteProduct);
        }
    }
}
