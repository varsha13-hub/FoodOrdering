package com.canteengo.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.canteengo.databinding.FragmentOrderStatusBinding;
import com.canteengo.model.OrderStatus;
import com.canteengo.viewmodel.OrderViewModel;

public class OrderStatusFragment extends Fragment {

    private FragmentOrderStatusBinding binding;
    private OrderViewModel orderViewModel;
    private String orderId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOrderStatusBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            orderId = OrderStatusFragmentArgs.fromBundle(getArguments()).getOrderId();
            binding.tvOrderId.setText("Order #" + orderId.substring(0, 8));
        }

        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);
        
        orderViewModel.getOrderById(orderId).observe(getViewLifecycleOwner(), order -> {
            if (order != null) {
                updateUI(order.status);
            }
        });

        binding.btnBack.setOnClickListener(v -> {
            // Navigate to Menu
            androidx.navigation.Navigation.findNavController(v).navigate(com.canteengo.R.id.navigation_menu);
        });

        binding.btnRefresh.setOnClickListener(v -> {
            // In a real app, this would fetch from API. 
            // Here we just refresh the UI from DB.
        });
    }

    private void updateUI(String status) {
        int activeColor = getResources().getColor(android.R.color.holo_green_dark, null);
        int inactiveColor = getResources().getColor(android.R.color.darker_gray, null);

        // Reset all
        binding.ivStepPlaced.setColorFilter(inactiveColor);
        binding.ivStepPreparing.setColorFilter(inactiveColor);
        binding.ivStepReady.setColorFilter(inactiveColor);

        if (status.equals(OrderStatus.PLACED.name())) {
            binding.ivStepPlaced.setColorFilter(activeColor);
        } else if (status.equals(OrderStatus.PREPARING.name())) {
            binding.ivStepPlaced.setColorFilter(activeColor);
            binding.ivStepPreparing.setColorFilter(activeColor);
        } else if (status.equals(OrderStatus.READY.name()) || status.equals(OrderStatus.COMPLETED.name())) {
            binding.ivStepPlaced.setColorFilter(activeColor);
            binding.ivStepPreparing.setColorFilter(activeColor);
            binding.ivStepReady.setColorFilter(activeColor);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}