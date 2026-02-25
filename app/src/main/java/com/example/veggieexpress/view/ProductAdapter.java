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
import com.example.veggieexpress.model.Product;
import com.example.veggieexpress.repository.ImageRepository;
import com.example.veggieexpress.utils.ImageUtils;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
    private List<Product> products;
    private OnAddToCartListener addToCartListener;

    public interface OnAddToCartListener {
        void onAddToCart(Product product);
    }

    public ProductAdapter(List<Product> products) {
        this.products = products;
    }

    public void setOnAddToCartListener(OnAddToCartListener listener) {
        this.addToCartListener = listener;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    /**
     * Product image load order:
     * 1. Try to find a drawable resource in /drawable whose name is a normalized (lowercase, underscores only) version of the product name.
     * 2. If not found, look up image using ImageRepository logic (e.g. a URL or database mapping).
     * 3. If nothing is found, use the ic_launcher_background placeholder.
     */
    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);
        holder.tvName.setText(product.getName());
        holder.tvPrice.setText("₹" + String.format("%.2f", product.getPrice()) + "/" + product.getUnit());
        holder.tvCategory.setText(product.getCategory());
        
        // NEW IMAGE HANDLING BLOCK
        int imgResId = ImageUtils.getDrawableResId(holder.itemView.getContext(), product.getName());
        if (imgResId != 0) {
            holder.ivImage.setImageResource(imgResId);
        } else {
            String imageUrl = ImageRepository.getInstance().getImageUrl(holder.itemView.getContext(), product);
            if (imageUrl != null && !imageUrl.isEmpty()) {
                Glide.with(holder.itemView.getContext())
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(holder.ivImage);
            } else {
                holder.ivImage.setImageResource(R.drawable.ic_launcher_background);
            }
        }
        
        holder.btnAddToCart.setOnClickListener(v -> {
            if (addToCartListener != null) {
                addToCartListener.onAddToCart(product);
            }
        });
    }

    @Override
    public int getItemCount() {
        return products != null ? products.size() : 0;
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvCategory;
        ImageView ivImage;
        Button btnAddToCart;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvProductName);
            tvPrice = itemView.findViewById(R.id.tvProductPrice);
            tvCategory = itemView.findViewById(R.id.tvProductCategory);
            ivImage = itemView.findViewById(R.id.ivProductImage);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}