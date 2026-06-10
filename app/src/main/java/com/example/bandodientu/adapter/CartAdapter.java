package com.example.bandodientu.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bandodientu.R;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.OrderDetail;
import com.example.bandodientu.model.Product;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    private List<OrderDetail> list;
    private OnCartChangeListener listener;

    public interface OnCartChangeListener {
        void onChange();
    }

    private boolean isReadOnly = false;

    public CartAdapter(List<OrderDetail> list, OnCartChangeListener listener) {
        this.list = list;
        this.listener = listener;
    }

    public CartAdapter(List<OrderDetail> list, boolean isReadOnly) {
        this.list = list;
        this.isReadOnly = isReadOnly;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView img;
        ImageButton btnDelete;
        TextView name, price, quantity;
        TextView btnPlus, btnMinus;

        public ViewHolder(View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgCartProduct);
            name = itemView.findViewById(R.id.txtCartName);
            price = itemView.findViewById(R.id.txtCartPrice);
            quantity = itemView.findViewById(R.id.txtQuantity);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        OrderDetail detail = list.get(position);
        Product product = AppDatabase.getInstance(holder.itemView.getContext())
                .shopDao().getProductById(detail.product_id);

        if (product != null) {
            holder.name.setText(product.getName());
            holder.price.setText(String.format("%,d₫", product.getPrice() * detail.quantity));
            Glide.with(holder.itemView.getContext()).load(product.getImage()).into(holder.img);
        }

        holder.quantity.setText(String.valueOf(detail.quantity));

        if (isReadOnly) {
            holder.btnPlus.setVisibility(View.GONE);
            holder.btnMinus.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);
            
            // Find and hide the container box for quantity controls
            View parent = (View) holder.btnPlus.getParent();
            if (parent != null) {
                parent.setBackground(null);
                parent.setPadding(0, 0, 0, 0);
            }
            
            holder.quantity.setText("Số lượng: " + detail.quantity);
            holder.quantity.setTextSize(14);
            holder.quantity.setTextColor(android.graphics.Color.parseColor("#666666"));
            holder.quantity.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            holder.btnPlus.setOnClickListener(v -> {
                detail.quantity++;
                AppDatabase.getInstance(v.getContext()).shopDao().updateOrderDetail(detail);
                notifyItemChanged(position);
                if (listener != null) listener.onChange();
            });

            holder.btnMinus.setOnClickListener(v -> {
                if (detail.quantity > 1) {
                    detail.quantity--;
                    AppDatabase.getInstance(v.getContext()).shopDao().updateOrderDetail(detail);
                    notifyItemChanged(position);
                    if (listener != null) listener.onChange();
                }
            });

            holder.btnDelete.setOnClickListener(v -> {
                AppDatabase.getInstance(v.getContext()).shopDao().deleteOrderDetail(detail);
                list.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, list.size());
                if (listener != null) listener.onChange();
            });
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}