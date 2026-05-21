package com.canteengo.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.canteengo.ProfileActivity;
import com.canteengo.databinding.FragmentMenuBinding;
import com.canteengo.db.CartItemEntity;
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
        // Initializes View Binding
        binding = FragmentMenuBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Initialize ViewModels
        menuViewModel = new ViewModelProvider(this).get(MenuViewModel.class);
        cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);

        // 2. Profile Button Logic
        // This opens the ProfileActivity where the Logout button lives
        binding.btnProfileHeader.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), ProfileActivity.class);
                // If you want to keep passing the Student ID:
                String studentId = getActivity().getIntent().getStringExtra("STUDENT_ID");
                intent.putExtra("STUDENT_ID", studentId);
                startActivity(intent);
            }
        });

        // 3. Setup RecyclerView Adapter
        adapter = new MenuAdapter(new MenuAdapter.OnMenuInteractionListener() {
            @Override
            public void onAddToCart(com.canteengo.db.MenuItemEntity item) {
                CartItemEntity cartItem = new CartItemEntity(item.id, item.name, item.price, 1, item.imageUrl);
                cartViewModel.addToCart(cartItem);
                Toast.makeText(getContext(), item.name + " added to cart", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onToggleFavorite(com.canteengo.db.MenuItemEntity item) {
                menuViewModel.toggleFavorite(item);
                String msg = item.isFavorite ? "Removed from favorites" : "Added to favorites ❤️";
                Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });

        binding.rvMenu.setAdapter(adapter);

        // 4. Observe Menu Data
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