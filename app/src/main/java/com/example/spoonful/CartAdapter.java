
package com.example.spoonful;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.VH> {

    private final List<CartItem> cartItems;

    public CartAdapter(List<CartItem> cartItems) {
        this.cartItems = cartItems;
    }

    static class VH extends RecyclerView.ViewHolder {

        ImageView img;
        TextView name, price, quantity, total;

        VH(View v) {
            super(v);

            img = v.findViewById(R.id.imgCartMeal);
            name = v.findViewById(R.id.tvCartName);
            price = v.findViewById(R.id.tvCartPrice);
            quantity = v.findViewById(R.id.tvCartQuantity);
            total = v.findViewById(R.id.tvCartTotal);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);

        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Button btnPlus = h.itemView.findViewById(R.id.btnCartPlus);
        Button btnMinus = h.itemView.findViewById(R.id.btnCartMinus);
        ImageButton btnDelete = h.itemView.findViewById(R.id.btnCartDelete);


        CartPersistant db = new CartPersistant(h.itemView.getContext());
        CartItem item = cartItems.get(position);
        btnPlus.setOnClickListener(v -> {
            int newQuantity = item.getQuantity() + 1;

            db.updateQuantity(item.getId(), newQuantity);

            cartItems.set(position, new CartItem(
                    item.getId(),
                    item.getName(),
                    item.getPrice(),
                    item.getImageName(),
                    newQuantity
            ));

            notifyItemChanged(position);
        });

        btnMinus.setOnClickListener(v -> {
            if (item.getQuantity() > 1) {

                int newQuantity = item.getQuantity() - 1;

                db.updateQuantity(item.getId(), newQuantity);

                cartItems.set(position, new CartItem(
                        item.getId(),
                        item.getName(),
                        item.getPrice(),
                        item.getImageName(),
                        newQuantity
                ));

                notifyItemChanged(position);
            }
        });

        btnDelete.setOnClickListener(v -> {
            db.removeFromCart(item.getId());

            cartItems.remove(position);

            notifyItemRemoved(position);
            notifyItemRangeChanged(position, cartItems.size());
        });
        h.name.setText(item.getName());
        h.price.setText(String.format("%.2f DT", item.getPrice()));
        h.quantity.setText(String.valueOf(item.getQuantity()));        h.total.setText(String.format("Total: %.2f DT",
                item.getTotalPrice()));

        int imageRes = h.itemView.getContext().getResources()
                .getIdentifier(item.getImageName(),
                        "drawable",
                        h.itemView.getContext().getPackageName());

        h.img.setImageResource(
                imageRes != 0 ? imageRes : R.drawable.ic_logo);
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }
}
