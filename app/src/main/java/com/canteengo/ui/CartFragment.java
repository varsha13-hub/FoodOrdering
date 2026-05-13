package com.canteengo.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.canteengo.databinding.FragmentCartBinding;
import com.canteengo.db.CartItemEntity;
import com.canteengo.viewmodel.CartViewModel;
import java.util.List;

public class CartFragment extends Fragment {

    private FragmentCartBinding binding;
    private CartViewModel cartViewModel;
    private CartAdapter adapter;
    private double totalAmount = 0.0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCartBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);

        adapter = new CartAdapter(new CartAdapter.OnQuantityChangeListener() {
            @Override
            public void onIncrease(CartItemEntity item) {
                item.quantity++;
                cartViewModel.updateCartItem(item);
            }

            @Override
            public void onDecrease(CartItemEntity item) {
                if (item.quantity > 1) {
                    item.quantity--;
                    cartViewModel.updateCartItem(item);
                } else {
                    cartViewModel.removeFromCart(item);
                }
            }
        });

        binding.rvCart.setAdapter(adapter);

        cartViewModel.getCartItems().observe(getViewLifecycleOwner(), items -> {
            adapter.setItems(items);
            calculateTotal(items);
            binding.btnPlaceOrder.setEnabled(items != null && !items.isEmpty());
        });

        binding.btnPlaceOrder.setOnClickListener(v -> {
            CartFragmentDirections.ActionCartToPayment action = 
                    CartFragmentDirections.actionCartToPayment((float) totalAmount);
            Navigation.findNavController(v).navigate(action);
        });
    }

    private void calculateTotal(List<CartItemEntity> items) {
        totalAmount = 0;
        if (items != null) {
            for (CartItemEntity item : items) {
                totalAmount += item.price * item.quantity;
            }
        }
        binding.tvTotalPrice.setText(String.format("₹%.0f", totalAmount));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}