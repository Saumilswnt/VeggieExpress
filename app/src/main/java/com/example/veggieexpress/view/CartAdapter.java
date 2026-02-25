package com.example.veggieexpress.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.veggieexpress.R;
import com.example.veggieexpress.model.CartEntity;
import com.example.veggieexpress.model.Product;
import com.example.veggieexpress.repository.ImageRepository;
import com.example.veggieexpress.utils.ImageUtils;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    private List<CartEntity> cartItems;
    private List<Product> products;
    private OnRemoveItemListener removeItemListener;
    private OnQuantityChangeListener quantityChangeListener;

    public interface OnRemoveItemListener {
        void onRemoveItem(CartEntity cartItem);
    }

    public interface OnQuantityChangeListener {
        void onQuantityChanged(CartEntity cartItem, int newQuantity);
    }

    public CartAdapter(List<CartEntity> cartItems, OnRemoveItemListener removeListener, OnQuantityChangeListener quantityListener) {
        this.cartItems = cartItems;
        this.removeItemListener = removeListener;
        this.quantityChangeListener = quantityListener;
    }

    public void setCartItems(List<CartEntity> cartItems) {
        this.cartItems = cartItems;
        notifyDataSetChanged();
    }

    public void setProducts(List<Product> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    /**
     * Cart item image search order:
     * 1. Try drawable resource matching normalized product name (lowercase, underscores only).
     * 2. Then use ImageRepository (e.g. for URLs or other mappings).
     * 3. Fallback to default placeholder.
     */
    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartEntity cartItem = cartItems.get(position);
        Product product = findProductById(cartItem.getProductId());
        
        if (product != null) {
            holder.tvProductName.setText(product.getName());
            holder.tvProductPrice.setText("₹" + String.format("%.2f", product.getPrice()));
            holder.tvQuantity.setText(String.valueOf(cartItem.getQuantity()));
            holder.tvTotal.setText("₹" + String.format("%.2f", product.getPrice() * cartItem.getQuantity()));
            
            // NEW IMAGE HANDLING BLOCK
            int imgResId = ImageUtils.getDrawableResId(holder.itemView.getContext(), product.getName());
            if (imgResId != 0) {
                holder.ivProductImage.setImageResource(imgResId);
            } else {
                String imageUrl = ImageRepository.getInstance().getImageUrl(holder.itemView.getContext(), product);
                if (imageUrl != null && !imageUrl.isEmpty()) {
                    Glide.with(holder.itemView.getContext())
                        .load(imageUrl)
                        .placeholder(R.drawable.ic_launcher_background)
                        .error(R.drawable.ic_launcher_background)
                        .into(holder.ivProductImage);
                } else {
                    holder.ivProductImage.setImageResource(R.drawable.ic_launcher_background);
                }
            }
        }

        holder.btnIncrease.setOnClickListener(v -> {
            int newQuantity = cartItem.getQuantity() + 1;
            if (quantityChangeListener != null) {
                quantityChangeListener.onQuantityChanged(cartItem, newQuantity);
            }
        });

        holder.btnDecrease.setOnClickListener(v -> {
            int newQuantity = cartItem.getQuantity() - 1;
            if (quantityChangeListener != null) {
                quantityChangeListener.onQuantityChanged(cartItem, newQuantity);
            }
        });

        holder.btnRemove.setOnClickListener(v -> {
            if (removeItemListener != null) {
                removeItemListener.onRemoveItem(cartItem);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartItems != null ? cartItems.size() : 0;
    }

    private Product findProductById(int productId) {
        if (products != null) {
            for (Product product : products) {
                if (product.getProductId() == productId) {
                    return product;
                }
            }
        }
        return null;
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvProductPrice, tvQuantity, tvTotal;
        ImageView ivProductImage;
        Button btnIncrease, btnDecrease, btnRemove;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvTotal = itemView.findViewById(R.id.tvTotal);
            ivProductImage = itemView.findViewById(R.id.ivProductImage);
            btnIncrease = itemView.findViewById(R.id.btnIncrease);
            btnDecrease = itemView.findViewById(R.id.btnDecrease);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }
}