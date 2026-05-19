package com.canteengo.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.canteengo.R;
import com.canteengo.util.CouponManager;
import java.util.List;

public class CouponAdapter extends RecyclerView.Adapter<CouponAdapter.ViewHolder> {

    public interface OnCouponClickListener {
        void onApply(CouponManager.Coupon coupon);
    }

    private final List<CouponManager.Coupon> coupons;
    private final OnCouponClickListener listener;

    public CouponAdapter(List<CouponManager.Coupon> coupons, OnCouponClickListener listener) {
        this.coupons  = coupons;
        this.listener = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_coupon, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CouponManager.Coupon coupon = coupons.get(position);

        holder.tvCode.setText(coupon.code);
        holder.tvDesc.setText(coupon.description);

        if (coupon.minOrder > 0) {
            holder.tvMinOrder.setVisibility(View.VISIBLE);
            holder.tvMinOrder.setText(
                    String.format("Min. order: ₹%.0f", coupon.minOrder));
        } else {
            holder.tvMinOrder.setVisibility(View.GONE);
        }

        holder.btnApply.setOnClickListener(v -> listener.onApply(coupon));
    }

    @Override
    public int getItemCount() { return coupons.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCode, tvDesc, tvMinOrder;
        Button   btnApply;

        ViewHolder(View v) {
            super(v);
            tvCode    = v.findViewById(R.id.tvCouponCode);
            tvDesc    = v.findViewById(R.id.tvCouponDesc);
            tvMinOrder = v.findViewById(R.id.tvMinOrder);
            btnApply  = v.findViewById(R.id.btnApplyThis);
        }
    }
}