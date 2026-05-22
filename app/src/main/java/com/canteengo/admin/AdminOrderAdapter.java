package com.canteengo.admin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.canteengo.R;
import com.canteengo.db.AppDatabase;
import com.canteengo.db.CartItemEntity;
import com.canteengo.db.OrderEntity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.OrderViewHolder> {

    private final Context context;
    private List<OrderEntity> orders;
    private final String[] statuses = {"Pending", "Accepted", "Preparing", "Ready", "Completed", "Cancelled"};

    public AdminOrderAdapter(Context context, List<OrderEntity> orders) {
        this.context = context;
        this.orders = orders;
    }

    public void setOrders(List<OrderEntity> orders) {
        this.orders = orders;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderEntity order = orders.get(position);
        if (order.orderId != null && order.orderId.length() >= 5) {
            holder.tvOrderId.setText("Order #" + order.orderId.substring(order.orderId.length() - 5).toUpperCase());
        } else {
            holder.tvOrderId.setText("Order #" + (order.orderId != null ? order.orderId : "UNKNOWN"));
        }
        holder.tvOrderTotal.setText(String.format(Locale.getDefault(), "₹%.2f", order.totalAmount));
        holder.tvCustomerName.setText("Username: " + (order.studentId != null ? order.studentId : "Unknown"));
        
        StringBuilder itemsBuilder = new StringBuilder("Items: ");
        if (order.items != null) {
            for (CartItemEntity item : order.items) {
                itemsBuilder.append(item.quantity).append("x ").append(item.name).append(", ");
            }
            if (itemsBuilder.length() > 7) {
                itemsBuilder.setLength(itemsBuilder.length() - 2);
            }
        }
        holder.tvOrderItems.setText(itemsBuilder.toString());
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault());
        holder.tvOrderTime.setText("Time: " + sdf.format(new Date(order.timestamp)));

        // Setup Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, statuses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        holder.spinnerStatus.setAdapter(adapter);

        // Set current status
        int statusPosition = 0;
        for (int i = 0; i < statuses.length; i++) {
            if (statuses[i].equalsIgnoreCase(order.status)) {
                statusPosition = i;
                break;
            }
        }
        holder.spinnerStatus.setSelection(statusPosition, false); // false to avoid triggering listener on setup

        holder.spinnerStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                String newStatus = statuses[pos];
                if (!newStatus.equalsIgnoreCase(order.status)) {
                    updateOrderStatus(order.orderId, newStatus);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateOrderStatus(String orderId, String newStatus) {
        // Also update locally to guarantee the state changes in real-time
        List<OrderEntity> localOrders = com.canteengo.repository.OrderRepository.getLocalOrders();
        OrderEntity updatedOrder = null;
        for (OrderEntity order : localOrders) {
            if (order.orderId.equals(orderId)) {
                order.status = newStatus;
                updatedOrder = order;
                break;
            }
        }
        
        if (updatedOrder == null) {
            for (OrderEntity order : orders) {
                if (order.orderId.equals(orderId)) {
                    order.status = newStatus;
                    updatedOrder = order;
                    break;
                }
            }
        }

        AppDatabase.getDatabase(context).orderRef().child(orderId).child("status").setValue(newStatus);

        if (updatedOrder != null) {
            com.canteengo.repository.OrderRepository.notifyLocalOrderUpdated(updatedOrder);
        }

        // Notify that data changed
        notifyDataSetChanged();

        // Show a local Toast and a real System Push Notification!
        Toast.makeText(context, "Status updated to " + newStatus, Toast.LENGTH_SHORT).show();
        
        String cleanOrderId = orderId.length() > 5 ? orderId.substring(orderId.length() - 5).toUpperCase() : orderId;
        com.canteengo.util.NotificationHelper.showOrderNotification(
            context,
            "Order Status Updated 🍔",
            "Your CanteenGo order #" + cleanOrderId + " is now: " + newStatus.toUpperCase(),
            orderId
        );
    }


    @Override
    public int getItemCount() {
        return orders == null ? 0 : orders.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvOrderTotal, tvCustomerName, tvOrderItems, tvOrderTime;
        Spinner spinnerStatus;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvOrderTotal = itemView.findViewById(R.id.tvOrderTotal);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvOrderItems = itemView.findViewById(R.id.tvOrderItems);
            tvOrderTime = itemView.findViewById(R.id.tvOrderTime);
            spinnerStatus = itemView.findViewById(R.id.spinnerStatus);
        }
    }
}
