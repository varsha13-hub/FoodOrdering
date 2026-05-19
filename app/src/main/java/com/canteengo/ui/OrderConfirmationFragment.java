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
import com.canteengo.databinding.FragmentOrderConfirmationBinding;
import com.canteengo.viewmodel.OrderViewModel;

public class OrderConfirmationFragment extends Fragment {

    private FragmentOrderConfirmationBinding binding;
    private OrderViewModel orderViewModel;
    private String orderId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOrderConfirmationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        if (getArguments() != null) {
            orderId = OrderConfirmationFragmentArgs.fromBundle(getArguments()).getOrderId();
        }

        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);
        
        orderViewModel.getOrderById(orderId).observe(getViewLifecycleOwner(), order -> {
            if (order != null) {
                binding.tvTokenNumber.setText(order.tokenNumber);
            }
        });

        binding.btnTrackStatus.setOnClickListener(v -> {
            // Fix: Pass orderId as a required argument to the factory method.
            // In Safe Args, required arguments (without default values) must be provided
            // as parameters to the action's factory method.
            OrderConfirmationFragmentDirections.ActionConfirmationToStatus action =
                    OrderConfirmationFragmentDirections.actionConfirmationToStatus(orderId != null ? orderId : "");
            Navigation.findNavController(v).navigate(action);
        });

        binding.btnBackToMenu.setOnClickListener(v -> {
            Navigation.findNavController(v).popBackStack();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
