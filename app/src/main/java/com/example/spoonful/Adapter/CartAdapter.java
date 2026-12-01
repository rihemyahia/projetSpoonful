package com.example.spoonful.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spoonful.CartActivity;
import com.example.spoonful.Model.CartItem;
import com.example.spoonful.R;
import com.example.spoonful.persistance.CartPersistant;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CartAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public static class DisplayItem {
        public static final int TYPE_HEADER = 0;
        public static final int TYPE_INGREDIENT = 1;
        public static final int TYPE_MEAL = 2;

        public final int type;
        public final String headerTitle;
        public final String headerImage;
        public final CartItem cartItem;

        public DisplayItem(int type, String headerTitle, String headerImage, CartItem cartItem) {
            this.type = type;
            this.headerTitle = headerTitle;
            this.headerImage = headerImage;
            this.cartItem = cartItem;
        }
    }

    private final List<Integer> selectedItems = new ArrayList<>();
    private final List<CartItem> rawCartItems;
    private final List<DisplayItem> displayItems = new ArrayList<>();
    private String userEmail = "";

    public CartAdapter(List<CartItem> cartItems) {
        this.rawCartItems = cartItems;
        buildDisplayItems();
        for (CartItem item : rawCartItems) {
            selectedItems.add(item.getId());
        }
    }

    public CartAdapter(List<CartItem> cartItems, String email) {
        this.rawCartItems = cartItems;
        this.userEmail = email;
        buildDisplayItems();
        for (CartItem item : rawCartItems) {
            selectedItems.add(item.getId());
        }
    }

    private void buildDisplayItems() {
        displayItems.clear();

        // 1. Regular meals
        for (CartItem item : rawCartItems) {
            if (!item.isIngredient()) {
                displayItems.add(new DisplayItem(DisplayItem.TYPE_MEAL, null, null, item));
            }
        }

        // 2. Group recipe ingredients by mealName
        Map<String, List<CartItem>> ingredientGroups = new LinkedHashMap<>();
        Map<String, String> groupImages = new LinkedHashMap<>();

        for (CartItem item : rawCartItems) {
            if (item.isIngredient()) {
                String groupName = item.getMealName();
                if (!ingredientGroups.containsKey(groupName)) {
                    ingredientGroups.put(groupName, new ArrayList<>());
                    groupImages.put(groupName, item.getImageName());
                }
                List<CartItem> list = ingredientGroups.get(groupName);
                if (list != null) {
                    list.add(item);
                }
            }
        }

        // Add recipe headers and grouped ingredients
        for (Map.Entry<String, List<CartItem>> entry : ingredientGroups.entrySet()) {
            String groupName = entry.getKey();
            String imageName = groupImages.get(groupName);

            displayItems.add(new DisplayItem(DisplayItem.TYPE_HEADER, groupName, imageName, null));

            List<CartItem> itemsInGroup = entry.getValue();
            if (itemsInGroup != null) {
                for (CartItem ingItem : itemsInGroup) {
                    displayItems.add(new DisplayItem(DisplayItem.TYPE_INGREDIENT, groupName, imageName, ingItem));
                }
            }
        }
    }

    public List<CartItem> getSelectedItems() {
        List<CartItem> selected = new ArrayList<>();
        for (CartItem item : rawCartItems) {
            if (selectedItems.contains(item.getId())) {
                selected.add(item);
            }
        }
        return selected;
    }

    @Override
    public int getItemViewType(int position) {
        return displayItems.get(position).type;
    }

    // READY-MADE MEAL VIEW HOLDER
    static class MealVH extends RecyclerView.ViewHolder {

        CheckBox cbSelectMeal;
        ImageView img;
        TextView name, price, quantity, total;
        Button btnPlus, btnMinus;
        ImageButton btnDelete;

        MealVH(View v) {
            super(v);

            cbSelectMeal = v.findViewById(R.id.cbSelectMeal);
            img = v.findViewById(R.id.imgCartMeal);
            name = v.findViewById(R.id.tvCartName);
            price = v.findViewById(R.id.tvCartPrice);
            quantity = v.findViewById(R.id.tvCartQuantity);
            total = v.findViewById(R.id.tvCartTotal);
            btnPlus = v.findViewById(R.id.btnCartPlus);
            btnMinus = v.findViewById(R.id.btnCartMinus);
            btnDelete = v.findViewById(R.id.btnCartDelete);
        }
    }

    // RECIPE HEADER VIEW HOLDER
    static class HeaderVH extends RecyclerView.ViewHolder {

        ImageView imgGroupLogo;
        TextView tvGroupTitle;
        ImageButton btnDeleteGroup;

        HeaderVH(View v) {
            super(v);

            imgGroupLogo = v.findViewById(R.id.imgGroupLogo);
            tvGroupTitle = v.findViewById(R.id.tvGroupTitle);
            btnDeleteGroup = v.findViewById(R.id.btnDeleteGroup);
        }
    }

    // INGREDIENT VIEW HOLDER
    static class IngredientVH extends RecyclerView.ViewHolder {

        CheckBox cbSelectIngredient;
        TextView tvIngredientName, tvIngredientQty, tvIngredientPrice, tvIngredientQuantity;
        Button btnIngredientPlus, btnIngredientMinus;
        ImageButton btnDeleteIngredient;

        IngredientVH(View v) {
            super(v);

            cbSelectIngredient = v.findViewById(R.id.cbSelectIngredient);
            tvIngredientName = v.findViewById(R.id.tvIngredientName);
            tvIngredientQty = v.findViewById(R.id.tvIngredientQty);
            tvIngredientPrice = v.findViewById(R.id.tvIngredientPrice);
            tvIngredientQuantity = v.findViewById(R.id.tvIngredientQuantity);
            btnIngredientPlus = v.findViewById(R.id.btnIngredientPlus);
            btnIngredientMinus = v.findViewById(R.id.btnIngredientMinus);
            btnDeleteIngredient = v.findViewById(R.id.btnDeleteIngredient);
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        LayoutInflater inflater = LayoutInflater.from(parent.getContext());

        // HEADER
        if (viewType == DisplayItem.TYPE_HEADER) {

            View v = inflater.inflate(
                    R.layout.item_cart_header,
                    parent,
                    false
            );

            return new HeaderVH(v);

        }

        // INGREDIENT
        else if (viewType == DisplayItem.TYPE_INGREDIENT) {

            View v = inflater.inflate(
                    R.layout.item_cart_ingredient,
                    parent,
                    false
            );

            return new IngredientVH(v);

        }

        // READY-MADE MEAL
        else {

            View v = inflater.inflate(
                    R.layout.item_cart,
                    parent,
                    false
            );

            return new MealVH(v);
        }
    }

    @Override
    public void onBindViewHolder(
            @NonNull RecyclerView.ViewHolder holder, int position) {

        DisplayItem displayItem = displayItems.get(position);

        CartPersistant db = new CartPersistant(
                holder.itemView.getContext()
        );

        // =====================================
        // RECIPE HEADER
        // =====================================

        if (holder instanceof HeaderVH) {

            HeaderVH h = (HeaderVH) holder;

            h.tvGroupTitle.setText(displayItem.headerTitle);

            if (displayItem.headerImage != null
                    && !displayItem.headerImage.isEmpty()) {

                int resId = h.itemView.getContext()
                        .getResources()
                        .getIdentifier(
                                displayItem.headerImage,
                                "drawable",
                                h.itemView.getContext().getPackageName()
                        );

                if (resId != 0) {
                    h.imgGroupLogo.setImageResource(resId);
                } else {
                    h.imgGroupLogo.setImageResource(R.drawable.ic_book);
                }

            } else {
                h.imgGroupLogo.setImageResource(R.drawable.ic_book);
            }

            h.btnDeleteGroup.setOnClickListener(v -> {

                String groupName = displayItem.headerTitle;

                if (userEmail != null && !userEmail.isEmpty()) {
                    db.removeRecipeGroupFromCart(userEmail, groupName);
                }

                rawCartItems.removeIf(item ->
                        item != null
                                && item.isIngredient()
                                && groupName.equals(item.getMealName())
                );

                selectedItems.removeIf(id -> {
                    for (CartItem item : rawCartItems) {
                        if (item.getId() == id) {
                            return false;
                        }
                    }
                    return true;
                });

                buildDisplayItems();
                notifyDataSetChanged();

                if (holder.itemView.getContext() instanceof CartActivity) {
                    ((CartActivity) holder.itemView.getContext())
                            .updateCheckoutTotal();
                }
            });

        }

        // =====================================
        // INGREDIENT
        // =====================================

        else if (holder instanceof IngredientVH) {

            IngredientVH h = (IngredientVH) holder;

            CartItem item = displayItem.cartItem;

            if (item == null) {
                return;
            }

            h.tvIngredientName.setText(item.getName());

            h.tvIngredientQty.setText(
                    item.getFormattedQuantityText()
            );

            if (h.tvIngredientQuantity != null) {
                h.tvIngredientQuantity.setText(String.valueOf(item.getQuantity()));
            }

            if (h.tvIngredientPrice != null) {

                h.tvIngredientPrice.setText(
                        String.format(
                                Locale.getDefault(),
                                "%.2f DT",
                                item.getTotalPrice()
                        )
                );
            }

            if (h.btnIngredientPlus != null) {
                h.btnIngredientPlus.setOnClickListener(v -> {
                    int newQuantity = item.getQuantity() + 1;
                    db.updateQuantity(item.getId(), newQuantity);
                    int rawIdx = rawCartItems.indexOf(item);
                    if (rawIdx != -1) {
                        rawCartItems.set(rawIdx, new CartItem(
                                item.getId(), item.getMealId(), item.getMealName(),
                                item.getIngredientName(), item.getIngredientQty(), item.getUnit(),
                                item.getPrice(), item.getImageName(), newQuantity, true
                        ));
                    }
                    buildDisplayItems();
                    notifyDataSetChanged();
                    if (holder.itemView.getContext() instanceof CartActivity) {
                        ((CartActivity) holder.itemView.getContext()).updateCheckoutTotal();
                    }
                });
            }

            if (h.btnIngredientMinus != null) {
                h.btnIngredientMinus.setOnClickListener(v -> {
                    if (item.getQuantity() > 1) {
                        int newQuantity = item.getQuantity() - 1;
                        db.updateQuantity(item.getId(), newQuantity);
                        int rawIdx = rawCartItems.indexOf(item);
                        if (rawIdx != -1) {
                            rawCartItems.set(rawIdx, new CartItem(
                                    item.getId(), item.getMealId(), item.getMealName(),
                                    item.getIngredientName(), item.getIngredientQty(), item.getUnit(),
                                    item.getPrice(), item.getImageName(), newQuantity, true
                            ));
                        }
                        buildDisplayItems();
                        notifyDataSetChanged();
                        if (holder.itemView.getContext() instanceof CartActivity) {
                            ((CartActivity) holder.itemView.getContext()).updateCheckoutTotal();
                        }
                    }
                });
            }

            h.cbSelectIngredient.setOnCheckedChangeListener(null);

            h.cbSelectIngredient.setChecked(
                    selectedItems.contains(item.getId())
            );

            h.cbSelectIngredient.setOnCheckedChangeListener(
                    (buttonView, isChecked) -> {

                        if (isChecked) {

                            if (!selectedItems.contains(item.getId())) {
                                selectedItems.add(item.getId());
                            }

                        } else {
                            selectedItems.remove(Integer.valueOf(item.getId()));
                        }

                        if (holder.itemView.getContext() instanceof CartActivity) {
                            ((CartActivity) holder.itemView.getContext())
                                    .updateCheckoutTotal();
                        }
                    }
            );

            h.btnDeleteIngredient.setOnClickListener(v -> {

                db.removeFromCart(item.getId());

                selectedItems.remove(Integer.valueOf(item.getId()));

                rawCartItems.remove(item);

                buildDisplayItems();
                notifyDataSetChanged();

                if (holder.itemView.getContext() instanceof CartActivity) {
                    ((CartActivity) holder.itemView.getContext())
                            .updateCheckoutTotal();
                }
            });
        }

        // =====================================
        // READY-MADE MEAL
        // =====================================

        else if (holder instanceof MealVH) {

            MealVH h = (MealVH) holder;

            CartItem item = displayItem.cartItem;

            if (item == null) {
                return;
            }

            h.cbSelectMeal.setOnCheckedChangeListener(null);

            h.cbSelectMeal.setChecked(
                    selectedItems.contains(item.getId())
            );

            h.cbSelectMeal.setOnCheckedChangeListener(
                    (buttonView, isChecked) -> {

                        if (isChecked) {

                            if (!selectedItems.contains(item.getId())) {
                                selectedItems.add(item.getId());
                            }

                        } else {
                            selectedItems.remove(Integer.valueOf(item.getId()));
                        }

                        if (holder.itemView.getContext() instanceof CartActivity) {
                            ((CartActivity) holder.itemView.getContext())
                                    .updateCheckoutTotal();
                        }
                    }
            );

            h.btnPlus.setOnClickListener(v -> {

                int newQuantity = item.getQuantity() + 1;

                db.updateQuantity(item.getId(), newQuantity);

                int rawIdx = rawCartItems.indexOf(item);

                if (rawIdx != -1) {

                    rawCartItems.set(
                            position,
                            new CartItem(
                                    item.getId(),
                                    item.getMealId(),
                                    item.getName(),
                                    item.getPrice(),
                                    item.getImageName(),
                                    newQuantity
                            )
                    );
                }

                buildDisplayItems();
                notifyDataSetChanged();

                if (holder.itemView.getContext() instanceof CartActivity) {
                    ((CartActivity) holder.itemView.getContext())
                            .updateCheckoutTotal();
                }
            });

            h.btnMinus.setOnClickListener(v -> {

                if (item.getQuantity() > 1) {

                    int newQuantity = item.getQuantity() - 1;

                    db.updateQuantity(item.getId(), newQuantity);

                    int rawIdx = rawCartItems.indexOf(item);

                    if (rawIdx != -1) {

                        rawCartItems.set(
                                position,
                                new CartItem(
                                        item.getId(),
                                        item.getMealId(),
                                        item.getName(),
                                        item.getPrice(),
                                        item.getImageName(),
                                        newQuantity
                                )
                        );
                    }

                    buildDisplayItems();
                    notifyDataSetChanged();

                    if (holder.itemView.getContext() instanceof CartActivity) {
                        ((CartActivity) holder.itemView.getContext())
                                .updateCheckoutTotal();
                    }
                }
            });

            h.btnDelete.setOnClickListener(v -> {

                db.removeFromCart(item.getId());

                selectedItems.remove(
                        Integer.valueOf(item.getId())
                );

                rawCartItems.remove(position);

                buildDisplayItems();
                notifyDataSetChanged();

                if (holder.itemView.getContext() instanceof CartActivity) {
                    ((CartActivity) holder.itemView.getContext())
                            .updateCheckoutTotal();
                }
            });

            h.name.setText(item.getName());

            h.price.setText(
                    String.format(
                            Locale.getDefault(),
                            "%.2f DT",
                            item.getPrice()
                    )
            );

            h.quantity.setText(
                    String.valueOf(item.getQuantity())
            );

            h.total.setText(
                    String.format(
                            Locale.getDefault(),
                            "Total: %.2f DT",
                            item.getTotalPrice()
                    )
            );

            int imageRes = h.itemView.getContext()
                    .getResources()
                    .getIdentifier(
                            item.getImageName(),
                            "drawable",
                            h.itemView.getContext()
                                    .getPackageName()
                    );

            h.img.setImageResource(
                    imageRes != 0 ? imageRes : R.drawable.ic_logo
            );
        }
    }

    @Override
    public int getItemCount() {
        return displayItems.size();
    }
}
