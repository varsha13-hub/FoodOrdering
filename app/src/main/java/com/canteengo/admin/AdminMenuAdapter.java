package com.canteengo.admin;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.canteengo.R;
import com.canteengo.db.MenuItemEntity;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class AdminMenuAdapter extends RecyclerView.Adapter<AdminMenuAdapter.MenuViewHolder> {

    private final Context context;
    private List<MenuItemEntity> menuItems;

    public AdminMenuAdapter(Context context, List<MenuItemEntity> menuItems) {
        this.context = context;
        this.menuItems = menuItems;
    }

    public void setMenuItems(List<MenuItemEntity> menuItems) {
        this.menuItems = menuItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_menu, parent, false);
        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        MenuItemEntity item = menuItems.get(position);
        holder.tvItemName.setText(item.name);
        holder.tvItemPrice.setText("₹" + item.price);
        holder.tvItemCategory.setText(item.category);
        holder.switchAvailable.setChecked(item.isAvailable);

        int fallbackImage = R.drawable.img_snack;
        if (item.imageUrl != null && item.imageUrl.startsWith("img_")) {
            fallbackImage = context.getResources().getIdentifier(item.imageUrl, "drawable", context.getPackageName());
            if (fallbackImage == 0) fallbackImage = R.drawable.img_snack;
        }

        if (item.imageUrl != null && item.imageUrl.startsWith("http")) {
            Glide.with(context).load(item.imageUrl).placeholder(fallbackImage).into(holder.ivItemImage);
        } else {
            holder.ivItemImage.setImageResource(fallbackImage);
        }

        holder.switchAvailable.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (item.isAvailable != isChecked) {
                FirebaseFirestore.getInstance().collection("menu").document(item.id)
                        .update("isAvailable", isChecked)
                        .addOnSuccessListener(aVoid -> Toast.makeText(context, "Availability updated", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> Toast.makeText(context, "Update failed", Toast.LENGTH_SHORT).show());
            }
        });

        holder.ivEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, AddEditMenuItemActivity.class);
            intent.putExtra("ITEM_ID", item.id);
            context.startActivity(intent);
        });

        holder.ivDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Item")
                    .setMessage("Are you sure you want to delete this item?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        FirebaseFirestore.getInstance().collection("menu").document(item.id)
                                .delete()
                                .addOnSuccessListener(aVoid -> Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show());
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return menuItems == null ? 0 : menuItems.size();
    }

    static class MenuViewHolder extends RecyclerView.ViewHolder {
        ImageView ivItemImage, ivEdit, ivDelete;
        TextView tvItemName, tvItemPrice, tvItemCategory;
        Switch switchAvailable;

        public MenuViewHolder(@NonNull View itemView) {
            super(itemView);
            ivItemImage = itemView.findViewById(R.id.ivItemImage);
            ivEdit = itemView.findViewById(R.id.ivEdit);
            ivDelete = itemView.findViewById(R.id.ivDelete);
            tvItemName = itemView.findViewById(R.id.tvItemName);
            tvItemPrice = itemView.findViewById(R.id.tvItemPrice);
            tvItemCategory = itemView.findViewById(R.id.tvItemCategory);
            switchAvailable = itemView.findViewById(R.id.switchAvailable);
        }
    }
}
