package com.canteengo.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.canteengo.databinding.FragmentFavoritesBinding;
import com.canteengo.db.CartItemEntity;
import com.canteengo.db.MenuItemEntity;
import com.canteengo.viewmodel.CartViewModel;
import com.canteengo.viewmodel.MenuViewModel;

public class FavoritesFragment extends Fragment {
    private FragmentFavoritesBinding binding;
    private MenuViewModel menuViewModel;
    private CartViewModel cartViewModel;
    private MenuAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFavoritesBinding.inflate(inflater, container, false);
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
                com.google.android.material.snackbar.Snackbar.make(view, item.name + " removed from favorites", com.google.android.material.snackbar.Snackbar.LENGTH_SHORT).show();
            }
        });

        binding.rvFavorites.setAdapter(adapter);

        menuViewModel.getFavoriteMenuItems().observe(getViewLifecycleOwner(), items -> {
            if (items != null && !items.isEmpty()) {
                adapter.setItems(items);
                binding.rvFavorites.setVisibility(View.VISIBLE);
                binding.tvEmptyFavorites.setVisibility(View.GONE);
            } else {
                binding.rvFavorites.setVisibility(View.GONE);
                binding.tvEmptyFavorites.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
