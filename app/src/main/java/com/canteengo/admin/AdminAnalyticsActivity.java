package com.canteengo.admin;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.canteengo.R;
import com.canteengo.db.AppDatabase;
import com.canteengo.db.OrderEntity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.Locale;

public class AdminAnalyticsActivity extends AppCompatActivity {

    private TextView tvTotalRevenue, tvTotalOrders, tvPendingOrders, tvCompletedOrders, tvCancelledOrders;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_analytics);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        tvTotalRevenue = findViewById(R.id.tvTotalRevenue);
        tvTotalOrders = findViewById(R.id.tvTotalOrders);
        tvPendingOrders = findViewById(R.id.tvPendingOrders);
        tvCompletedOrders = findViewById(R.id.tvCompletedOrders);
        tvCancelledOrders = findViewById(R.id.tvCancelledOrders);
        progressBar = findViewById(R.id.progressBar);

        fetchAnalytics();
    }

    private void fetchAnalytics() {
        progressBar.setVisibility(View.VISIBLE);
        AppDatabase.getDatabase(this).orderRef()
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        progressBar.setVisibility(View.GONE);
                        double totalRevenue = 0;
                        int totalOrders = 0;
                        int pendingOrders = 0;
                        int completedOrders = 0;
                        int cancelledOrders = 0;

                        if (snapshot.exists()) {
                            for (DataSnapshot doc : snapshot.getChildren()) {
                                OrderEntity order = doc.getValue(OrderEntity.class);
                                if (order != null) {
                                    totalOrders++;
                                    if ("Completed".equalsIgnoreCase(order.status)) {
                                        completedOrders++;
                                        totalRevenue += order.totalAmount;
                                    } else if ("Cancelled".equalsIgnoreCase(order.status)) {
                                        cancelledOrders++;
                                    } else {
                                        pendingOrders++;
                                    }
                                }
                            }
                        }

                        tvTotalOrders.setText(String.valueOf(totalOrders));
                        tvPendingOrders.setText(String.valueOf(pendingOrders));
                        tvCompletedOrders.setText(String.valueOf(completedOrders));
                        tvCancelledOrders.setText(String.valueOf(cancelledOrders));
                        tvTotalRevenue.setText(String.format(Locale.getDefault(), "₹%.2f", totalRevenue));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressBar.setVisibility(View.GONE);
                        Log.e("AdminAnalytics", "Failed to fetch analytics", error.toException());
                    }
                });
    }
}
