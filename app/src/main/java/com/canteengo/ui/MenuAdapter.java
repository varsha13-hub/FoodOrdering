package com.canteengo.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.canteengo.databinding.ItemMenuBinding;
import com.canteengo.db.MenuItemEntity;
import java.util.ArrayList;
import java.util.List;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.MenuViewHolder> {

    public interface OnAddToCartClickListener {
        void onAddToCart(MenuItemEntity item);
    }

    private List<MenuItemEntity> items = new ArrayList<>();
    private final OnAddToCartClickListener listener;

    public MenuAdapter(OnAddToCartClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<MenuItemEntity> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMenuBinding binding = ItemMenuBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new MenuViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class MenuViewHolder extends RecyclerView.ViewHolder {
        private final ItemMenuBinding binding;

        MenuViewHolder(ItemMenuBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(MenuItemEntity item) {
            binding.tvFoodName.setText(item.name);
            binding.tvPrice.setText(String.format("₹%.0f", item.price));
            binding.tvCategory.setText(item.category);
            binding.tvCounter.setText("Counter " + item.counterNumber);
            
            Glide.with(binding.ivFoodImage.getContext())
                    .load(item.imageUrl)
                    .centerCrop()
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(binding.ivFoodImage);

            binding.btnAddToCart.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAddToCart(item);
                }
            });
        }
    }
}