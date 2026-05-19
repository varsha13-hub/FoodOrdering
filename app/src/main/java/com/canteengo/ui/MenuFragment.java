package com.canteengo.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.canteengo.databinding.FragmentMenuBinding;
import com.canteengo.db.CartItemEntity;
import com.canteengo.db.MenuItemEntity;
import com.canteengo.viewmodel.CartViewModel;
import com.canteengo.viewmodel.MenuViewModel;

public class MenuFragment extends Fragment {

    private FragmentMenuBinding binding;
    private MenuViewModel menuViewModel;
    private CartViewModel cartViewModel;
    private MenuAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMenuBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        menuViewModel = new ViewModelProvider(this).get(MenuViewModel.class);
        cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);

        adapter = new MenuAdapter(new MenuAdapter.OnMenuInteractionListener() {
            @Override
            public void onAddToCart(MenuItemEntity item) {
                cartViewModel.addToCart(new CartItemEntity(item.id, item.name, item.price, 1, item.imageResId));
                com.google.android.material.snackbar.Snackbar.make(view, item.name + " added to cart 🛒", com.google.android.material.snackbar.Snackbar.LENGTH_SHORT).show();
            }

            @Override
            public void onToggleFavorite(MenuItemEntity item) {
                menuViewModel.toggleFavorite(item);
                String msg = item.isFavorite ? " removed from favorites" : " added to favorites ❤️";
                com.google.android.material.snackbar.Snackbar.make(binding.getRoot(), item.name + msg, com.google.android.material.snackbar.Snackbar.LENGTH_SHORT).show();
            }
        });

        binding.rvMenu.setAdapter(adapter);

        menuViewModel.getAllMenuItems().observe(getViewLifecycleOwner(), items -> {
            if (items != null) {
                adapter.setItems(items);
            }
        });

        binding.searchView.setOnQueryTextListener(new androidx.appcompat.widget.SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.filterByQuery(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filterByQuery(newText);
                return false;
            }
        });

        binding.chipGroupCategory.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int id = checkedIds.get(0);
                String category = "All";
                if (id == com.canteengo.R.id.chipBeverages) category = "Beverages";
                else if (id == com.canteengo.R.id.chipFastFood) category = "Fast Food";
                else if (id == com.canteengo.R.id.chipNorthIndian) category = "North Indian";
                else if (id == com.canteengo.R.id.chipSouthIndian) category = "South Indian";
                else if (id == com.canteengo.R.id.chipSnacks) category = "Snacks";
                adapter.filterByCategory(category);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}