package com.example.bandodientu.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bandodientu.R;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.OrderDetail;
import com.example.bandodientu.model.Product;
import com.example.bandodientu.util.LangHelper;
import com.example.bandodientu.util.LocaleHelper;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    private List<OrderDetail> list;
    private OnCartChangeListener listener;
    private boolean isReadOnly = false;

    public interface OnCartChangeListener {
        void onChange();
    }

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

        holder.name.setText("...");
        holder.quantity.setText(String.valueOf(detail.quantity));
        // Hiển thị giá ngay lập tức từ giá đã lưu trong giỏ hàng, không cần chờ DB
        if (detail.price > 0) {
            holder.price.setText(String.format("%,d₫", (long) detail.price * detail.quantity));
        }

        // Chỉ cần fetch async cho tên và ảnh
        new Thread(() -> {
            Context ctx = holder.itemView.getContext();
            Product product = AppDatabase.getInstance(ctx)
                    .shopDao().getProductById(detail.product_id);
            holder.itemView.post(() -> {
                if (holder.getBindingAdapterPosition() != RecyclerView.NO_POSITION && product != null) {
                    String lang = LocaleHelper.getLanguage(ctx);
                    holder.name.setText(LangHelper.getName(product, lang));
                    Glide.with(ctx).load(product.getImage()).into(holder.img);
                }
            });
        }).start();

        if (isReadOnly) {
            holder.btnPlus.setVisibility(View.GONE);
            holder.btnMinus.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);

            View parent = (View) holder.btnPlus.getParent();
            if (parent != null) {
                parent.setBackground(null);
                parent.setPadding(0, 0, 0, 0);
            }

            holder.quantity.setText(holder.itemView.getContext().getString(R.string.qty_format, detail.quantity));
            holder.quantity.setTextSize(14);
            holder.quantity.setTextColor(android.graphics.Color.parseColor("#666666"));
            holder.quantity.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            holder.btnPlus.setOnClickListener(v -> {
                int pos = holder.getBindingAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) return;
                detail.quantity++;
                // Cập nhật view trực tiếp, không gọi notifyItemChanged để tránh reset name/image
                holder.quantity.setText(String.valueOf(detail.quantity));
                holder.price.setText(String.format("%,d₫", (long) detail.price * detail.quantity));
                if (listener != null) listener.onChange();
                new Thread(() ->
                    AppDatabase.getInstance(v.getContext()).shopDao().updateOrderDetail(detail)
                ).start();
            });

            holder.btnMinus.setOnClickListener(v -> {
                int pos = holder.getBindingAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) return;
                if (detail.quantity > 1) {
                    detail.quantity--;
                    holder.quantity.setText(String.valueOf(detail.quantity));
                    holder.price.setText(String.format("%,d₫", (long) detail.price * detail.quantity));
                    if (listener != null) listener.onChange();
                    new Thread(() ->
                        AppDatabase.getInstance(v.getContext()).shopDao().updateOrderDetail(detail)
                    ).start();
                }
            });

            holder.btnDelete.setOnClickListener(v -> {
                int pos = holder.getBindingAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) return;
                list.remove(pos);
                notifyItemRemoved(pos);
                notifyItemRangeChanged(pos, list.size());
                if (listener != null) listener.onChange();
                new Thread(() ->
                    AppDatabase.getInstance(v.getContext()).shopDao().deleteOrderDetail(detail)
                ).start();
            });
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}
