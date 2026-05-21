package com.canteengo.admin;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.canteengo.R;
import com.canteengo.db.OrderEntity;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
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
        FirebaseFirestore.getInstance().collection("orders")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        progressBar.setVisibility(View.GONE);
                        if (error != null || value == null || value.isEmpty()) {
                            Log.e("AdminOrders", "Listen failed or empty, loading local fallback.");
                            loadLocalFallback();
                            return;
                        }

                        List<OrderEntity> orders = new ArrayList<>();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            OrderEntity order = doc.toObject(OrderEntity.class);
                            if (order != null) {
                                orders.add(order);
                            }
                        }
                        updateOrdersUI(orders);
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
