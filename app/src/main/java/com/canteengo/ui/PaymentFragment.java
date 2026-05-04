package com.canteengo.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.canteengo.databinding.FragmentPaymentBinding;
import com.canteengo.db.AppDatabase;
import com.canteengo.db.OrderEntity;
import com.canteengo.model.OrderStatus;
import java.util.UUID;

public class PaymentFragment extends Fragment {

    private FragmentPaymentBinding binding;
    private double amount;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPaymentBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            amount = PaymentFragmentArgs.fromBundle(getArguments()).getAmount();
            binding.tvPaymentAmount.setText(String.format("₹%.2f", amount));
        }

        binding.btnPayNow.setOnClickListener(v -> {
            processDummyPayment();
        });
    }

    private void processDummyPayment() {
        Toast.makeText(getContext(), "Payment Successful!", Toast.LENGTH_SHORT).show();
        
        String orderId = UUID.randomUUID().toString();
        String token = String.valueOf((int) (Math.random() * 900) + 100);
        
        OrderEntity order = new OrderEntity(
                orderId,
                token,
                amount,
                OrderStatus.PLACED.name(),
                System.currentTimeMillis(),
                ""
        );

        AppDatabase db = AppDatabase.getDatabase(requireContext());
        
        // Use Firebase to save the order and clear the cart
        db.orderRef().child(orderId).setValue(order)
            .addOnSuccessListener(aVoid -> {
                db.cartRef().removeValue()
                    .addOnCompleteListener(task -> {
                        if (isAdded()) {
                            PaymentFragmentDirections.ActionPaymentToConfirmation action =
                                    PaymentFragmentDirections.actionPaymentToConfirmation(orderId);
                            Navigation.findNavController(requireView()).navigate(action);
                        }
                    });
            })
            .addOnFailureListener(e -> {
                if (isAdded()) {
                    Toast.makeText(getContext(), "Failed to place order", Toast.LENGTH_SHORT).show();
                }
            });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
