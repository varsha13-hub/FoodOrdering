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

    public interface OnMenuInteractionListener {
        void onAddToCart(MenuItemEntity item);
        void onToggleFavorite(MenuItemEntity item);
    }

    private List<MenuItemEntity> items = new ArrayList<>();
    private List<MenuItemEntity> itemsFull = new ArrayList<>();
    private final OnMenuInteractionListener listener;

    public MenuAdapter(OnMenuInteractionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<MenuItemEntity> items) {
        this.items = new ArrayList<>(items);
        this.itemsFull = new ArrayList<>(items);
        notifyDataSetChanged();
    }

    private String currentCategory = "All";
    private String currentQuery = "";

    public void filterByCategory(String category) {
        this.currentCategory = category;
        applyFilters();
    }

    public void filterByQuery(String query) {
        this.currentQuery = query;
        applyFilters();
    }

    private void applyFilters() {
        items.clear();
        String text = currentQuery == null ? "" : currentQuery.toLowerCase().trim();
        for (MenuItemEntity item : itemsFull) {
            boolean matchesCategory = currentCategory.equals("All") || item.category.equalsIgnoreCase(currentCategory);
            boolean matchesSearch = text.isEmpty() || item.name.toLowerCase().contains(text) || item.category.toLowerCase().contains(text);
            if (matchesCategory && matchesSearch) {
                items.add(item);
            }
        }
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
            
            int fallbackImage = com.canteengo.R.drawable.img_snack;
            if (item.imageUrl != null && item.imageUrl.startsWith("img_")) {
                fallbackImage = binding.ivFoodImage.getContext().getResources().getIdentifier(item.imageUrl, "drawable", binding.ivFoodImage.getContext().getPackageName());
                if (fallbackImage == 0) fallbackImage = com.canteengo.R.drawable.img_snack;
            }

            if (item.imageUrl != null && item.imageUrl.startsWith("http")) {
                Glide.with(binding.ivFoodImage.getContext())
                        .load(item.imageUrl)
                        .centerCrop()
                        .placeholder(fallbackImage)
                        .into(binding.ivFoodImage);
            } else {
                binding.ivFoodImage.setImageResource(fallbackImage);
                binding.ivFoodImage.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
            }

            binding.btnAddToCart.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAddToCart(item);
                }
            });

            binding.btnFavorite.setIconResource(item.isFavorite ? 
                    android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);
            
            binding.btnFavorite.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onToggleFavorite(item);
                }
            });
        }
    }
}