package com.canteengo.admin;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.canteengo.R;
import com.canteengo.db.AppDatabase;
import com.canteengo.db.OrderEntity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AdminOrdersActivity extends AppCompatActivity {

    private RecyclerView rvAdminOrders;
    private AdminOrderAdapter adapter;
    private TextView tvEmptyState;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_orders);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        rvAdminOrders = findViewById(R.id.rvAdminOrders);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        progressBar = findViewById(R.id.progressBar);

        rvAdminOrders.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminOrderAdapter(this, new ArrayList<>());
        rvAdminOrders.setAdapter(adapter);

        fetchOrders();
    }

    private void fetchOrders() {
        Query query = AppDatabase.getDatabase(this).orderRef().orderByChild("timestamp");
        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                progressBar.setVisibility(View.GONE);
                if (!snapshot.exists()) {
                    Log.e("AdminOrders", "Listen failed or empty, loading local fallback.");
                    loadLocalFallback();
                    return;
                }

                List<OrderEntity> orders = new ArrayList<>();
                for (DataSnapshot doc : snapshot.getChildren()) {
                    OrderEntity order = doc.getValue(OrderEntity.class);
                    if (order != null) {
                        orders.add(order);
                    }
                }
                Collections.reverse(orders); // DESCENDING
                updateOrdersUI(orders);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Log.e("AdminOrders", "Database error: " + error.getMessage());
                loadLocalFallback();
            }
        });
    }

    private void loadLocalFallback() {
        List<OrderEntity> orders = com.canteengo.repository.OrderRepository.getLocalOrders();
        updateOrdersUI(orders);
    }

    private void updateOrdersUI(List<OrderEntity> orders) {
        if (orders.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvAdminOrders.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvAdminOrders.setVisibility(View.VISIBLE);
            adapter.setOrders(orders);
        }
    }

}
