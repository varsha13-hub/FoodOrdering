package com.canteengo.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.canteengo.databinding.ItemCartBinding;
import com.canteengo.db.CartItemEntity;
import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    public interface OnQuantityChangeListener {
        void onIncrease(CartItemEntity item);
        void onDecrease(CartItemEntity item);
    }

    private List<CartItemEntity> items = new ArrayList<>();
    private final OnQuantityChangeListener listener;

    public CartAdapter(OnQuantityChangeListener listener) {
        this.listener = listener;
    }

    public void setItems(List<CartItemEntity> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCartBinding binding = ItemCartBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new CartViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class CartViewHolder extends RecyclerView.ViewHolder {
        private final ItemCartBinding binding;

        CartViewHolder(ItemCartBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(CartItemEntity item) {
            binding.tvCartName.setText(item.name);
            binding.tvCartPrice.setText(String.format("₹%.0f", item.price * item.quantity));
            binding.tvQuantity.setText(String.valueOf(item.quantity));
            int fallbackImage = com.canteengo.R.drawable.img_snack;
            if (item.imageUrl != null && item.imageUrl.startsWith("img_")) {
                fallbackImage = binding.ivCartItem.getContext().getResources().getIdentifier(item.imageUrl, "drawable", binding.ivCartItem.getContext().getPackageName());
                if (fallbackImage == 0) fallbackImage = com.canteengo.R.drawable.img_snack;
            }

            if (item.imageUrl != null && item.imageUrl.startsWith("http")) {
                Glide.with(binding.ivCartItem.getContext())
                        .load(item.imageUrl)
                        .centerCrop()
                        .placeholder(fallbackImage)
                        .into(binding.ivCartItem);
            } else {
                binding.ivCartItem.setImageResource(fallbackImage);
                binding.ivCartItem.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
            }

            binding.btnPlus.setOnClickListener(v -> {
                if (listener != null) listener.onIncrease(item);
            });

            binding.btnMinus.setOnClickListener(v -> {
                if (listener != null) listener.onDecrease(item);
            });
        }
    }
}