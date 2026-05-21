package com.canteengo.ui;
import java.util.List;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.canteengo.R;
import com.canteengo.databinding.FragmentPaymentBinding;
import com.canteengo.db.AppDatabase;
import com.canteengo.db.OrderEntity;
import com.canteengo.db.CartItemEntity;
import com.canteengo.model.OrderStatus;
import java.util.UUID;
import java.util.ArrayList;
import com.canteengo.util.CouponManager;
import com.canteengo.util.NotificationHelper;
import com.canteengo.util.SessionManager;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

public class PaymentFragment extends Fragment {

    private FragmentPaymentBinding binding;
    private double originalAmount;
    private double finalAmount;
    private CouponManager.Coupon appliedCoupon = null;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPaymentBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Set up amount first
        if (getArguments() != null) {
            originalAmount = PaymentFragmentArgs.fromBundle(getArguments()).getAmount();
            finalAmount    = originalAmount;
            updateAmountDisplay();
        }

        // 2. Set up coupons list IMMEDIATELY — before any button listeners
        binding.rvCoupons.setLayoutManager(
                new androidx.recyclerview.widget.LinearLayoutManager(requireContext()));
        binding.rvCoupons.setAdapter(new CouponAdapter(
                CouponManager.getAllCoupons(),
                selected -> {
                    binding.etCouponCode.setText(selected.code);
                    applyCoupon();
                }
        ));

        // 3. Button listeners last
        binding.btnApplyCoupon.setOnClickListener(v -> applyCoupon());
        binding.btnPayNow.setOnClickListener(v -> processDummyPayment());
    }

    private void applyCoupon() {
        String code = "";
        if (binding.etCouponCode.getText() != null)
            code = binding.etCouponCode.getText().toString().trim();

        if (code.isEmpty()) {
            binding.tvCouponStatus.setVisibility(View.VISIBLE);
            binding.tvCouponStatus.setText("Please enter a coupon code");
            binding.tvCouponStatus.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.soft_red));
            return;
        }

        CouponManager.Coupon coupon = CouponManager.validate(code);

        if (coupon == null) {
            // Invalid coupon
            appliedCoupon = null;
            finalAmount   = originalAmount;
            binding.tvCouponStatus.setVisibility(View.VISIBLE);
            binding.tvCouponStatus.setText("Invalid coupon code");
            binding.tvCouponStatus.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.soft_red));
            binding.rowDiscount.setVisibility(View.GONE);
            updateAmountDisplay();
            // Set up available coupons list
            List<CouponManager.Coupon> allCoupons = CouponManager.getAllCoupons();
            android.util.Log.d("COUPONS", "Count: " + allCoupons.size());

            androidx.recyclerview.widget.LinearLayoutManager llm =
                    new androidx.recyclerview.widget.LinearLayoutManager(requireContext());
            binding.rvCoupons.setLayoutManager(llm);

            CouponAdapter couponAdapter = new CouponAdapter(
                    allCoupons,
                    selected -> {
                        binding.etCouponCode.setText(selected.code);
                        applyCoupon();
                    }
            );
            binding.rvCoupons.setAdapter(couponAdapter);
            binding.rvCoupons.setLayoutManager(
                    new androidx.recyclerview.widget.LinearLayoutManager(requireContext()));
            binding.rvCoupons.setAdapter(new CouponAdapter(
                    CouponManager.getAllCoupons(),
                    selected -> {
                        binding.etCouponCode.setText(selected.code);
                        applyCoupon();
                    }
            ));
            return;
        }

        if (originalAmount < coupon.minOrder) {
            // Minimum order not met
            appliedCoupon = null;
            finalAmount   = originalAmount;
            binding.tvCouponStatus.setVisibility(View.VISIBLE);
            binding.tvCouponStatus.setText(
                    String.format("Minimum order ₹%.0f required for this coupon", coupon.minOrder));
            binding.tvCouponStatus.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.soft_red));
            binding.rowDiscount.setVisibility(View.GONE);
            updateAmountDisplay();
            return;
        }

        // ✅ Valid coupon!
        appliedCoupon     = coupon;
        double discount   = CouponManager.getDiscount(coupon, originalAmount);
        finalAmount       = originalAmount - discount;
        if (finalAmount < 0) finalAmount = 0;

        binding.tvCouponStatus.setVisibility(View.VISIBLE);
        binding.tvCouponStatus.setText("✓ " + coupon.description);
        binding.tvCouponStatus.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.teal_700));

        binding.rowDiscount.setVisibility(View.VISIBLE);
        binding.tvDiscountAmount.setText(String.format("-₹%.0f", discount));
        updateAmountDisplay();
        Toast.makeText(getContext(), "Coupon applied!", Toast.LENGTH_SHORT).show();
    }

    private void updateAmountDisplay() {
        binding.tvPaymentAmount.setText(String.format("₹%.0f", finalAmount));
    }

    private void processDummyPayment() {
        com.google.android.material.snackbar.Snackbar.make(binding.getRoot(), "Order placed successfully 🎉", com.google.android.material.snackbar.Snackbar.LENGTH_SHORT).show();
        
        String orderId = UUID.randomUUID().toString();
        String token = String.valueOf((int) (Math.random() * 900) + 100);
        
        String[] statuses = {"Pending", "Accepted", "Preparing", "Ready"};
        String dynamicStatus = statuses[(int)(Math.random() * 4)];
        
        AppDatabase db = AppDatabase.getDatabase(requireContext());
        SessionManager sessionManager = new SessionManager(requireContext());
        String studentId = sessionManager.getStudentId();
        
        // Fetch cart items
        db.cartRef(studentId).get().addOnSuccessListener(queryDocumentSnapshots -> {
            List<CartItemEntity> items = new ArrayList<>();
            for (DocumentSnapshot ds : queryDocumentSnapshots.getDocuments()) {
                CartItemEntity item = ds.toObject(CartItemEntity.class);
                if (item != null) items.add(item);
            }
            
            OrderEntity order = new OrderEntity(
                    orderId,
                    token,
                    finalAmount,
                    dynamicStatus,
                    System.currentTimeMillis(),
                    studentId,
                    items
            );
            
            db.orderRef().document(orderId).set(order)
                .addOnSuccessListener(aVoid -> {
                    NotificationHelper.showOrderNotification(
                            requireContext(), 
                            "Order Placed!", 
                            "Your order #" + orderId.substring(0, 8) + " has been received.", 
                            orderId
                    );
                    
                    // Clear cart
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        doc.getReference().delete();
                    }
                    
                    if (isAdded()) {
                        PaymentFragmentDirections.ActionPaymentToConfirmation action =
                                PaymentFragmentDirections.actionPaymentToConfirmation(orderId);
                        Navigation.findNavController(requireView()).navigate(action);
                    }
                })
                .addOnFailureListener(e -> {
                    if (isAdded()) {
                        Toast.makeText(getContext(), "Failed to place order", Toast.LENGTH_SHORT).show();
                    }
                });
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}