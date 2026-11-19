
package com.example.spoonful.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spoonful.Model.Order;
import com.example.spoonful.R;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.VH> {

    private final List<Order> orders;

    public OrderAdapter(List<Order> orders) {
        this.orders = orders;
    }

    static class VH extends RecyclerView.ViewHolder {

        TextView number, date, total, status;

        VH(View v) {
            super(v);

            number = v.findViewById(R.id.tvOrderNumber);
            date = v.findViewById(R.id.tvOrderDate);
            total = v.findViewById(R.id.tvOrderTotal);
            status = v.findViewById(R.id.tvOrderStatus);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);

        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {

        Order order = orders.get(position);

        h.number.setText("Order #" + order.getId());
        h.date.setText(order.getDate());

        h.total.setText(String.format(
                java.util.Locale.getDefault(),
                "Total: %.2f DT",
                order.getTotalPrice()
        ));

        h.status.setText(order.getStatus());

        h.itemView.setOnClickListener(v -> {
            Toast.makeText(
                    v.getContext(),
                    "Order #" + order.getId(),
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }
}
