package com.example.spoonful.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spoonful.Model.PantryItem;
import com.example.spoonful.R;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class PantryAdapter extends RecyclerView.Adapter<PantryAdapter.PantryViewHolder> {

    public interface OnEditClickListener {
        void onEdit(PantryItem item);
    }

    public interface OnDeleteClickListener {
        void onDelete(PantryItem item);
    }

    private final ArrayList<PantryItem> pantryItems;
    private final OnEditClickListener editListener;
    private final OnDeleteClickListener deleteListener;

    public PantryAdapter(
            ArrayList<PantryItem> pantryItems,
            OnEditClickListener editListener,
            OnDeleteClickListener deleteListener) {

        this.pantryItems = pantryItems;
        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public PantryViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pantry, parent, false);

        return new PantryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull PantryViewHolder holder, int position) {

        PantryItem item = pantryItems.get(position);

        holder.tvName.setText(item.getIngredientName());
        holder.tvQuantity.setText(
                item.getQuantity() + " " + item.getUnit()
        );

        holder.btnEdit.setOnClickListener(v ->
                editListener.onEdit(item)
        );

        holder.btnDelete.setOnClickListener(v ->
                deleteListener.onDelete(item)
        );
    }

    @Override
    public int getItemCount() {
        return pantryItems.size();
    }

    static class PantryViewHolder extends RecyclerView.ViewHolder {

        TextView tvName;
        TextView tvQuantity;
        MaterialButton btnEdit;
        MaterialButton btnDelete;

        public PantryViewHolder(@NonNull View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tvPantryName);
            tvQuantity = itemView.findViewById(R.id.tvPantryQuantity);
            btnEdit = itemView.findViewById(R.id.btnEditPantry);
            btnDelete = itemView.findViewById(R.id.btnDeletePantry);
        }
    }
}
