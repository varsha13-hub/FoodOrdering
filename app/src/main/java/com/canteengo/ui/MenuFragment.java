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

        adapter = new MenuAdapter(item -> {
            CartItemEntity cartItem = new CartItemEntity(item.id, item.name, item.price, 1, item.imageUrl);
            cartViewModel.addToCart(cartItem);
            Toast.makeText(getContext(), item.name + " added to cart", Toast.LENGTH_SHORT).show();
        });

        binding.rvMenu.setAdapter(adapter);

        menuViewModel.getAllMenuItems().observe(getViewLifecycleOwner(), items -> {
            if (items != null) {
                adapter.setItems(items);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}