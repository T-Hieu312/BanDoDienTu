package com.example.bandodientu.adapter;


import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bandodientu.EditProductActivity;
import com.example.bandodientu.ProductDetailActivity;
import com.example.bandodientu.R;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Product;
import com.example.bandodientu.util.LangHelper;
import com.example.bandodientu.util.LocaleHelper;
import com.example.bandodientu.util.ProductPriceUtil;
import com.example.bandodientu.util.ToastUtil;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    private List<Product> list;
    private boolean isWishlist = false;
    private boolean isAdminMode = false;

    public ProductAdapter(List<Product> list) {
        this.list = list;
    }

    public ProductAdapter(List<Product> list, boolean isWishlist) {
        this.list = list;
        this.isWishlist = isWishlist;
    }
    
    public void setAdminMode(boolean adminMode) {
        this.isAdminMode = adminMode;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView img;
        TextView name, price;
        ImageButton btnRemove;
        View viewOutOfStock;
        TextView txtOutOfStock;

        public ViewHolder(View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgProduct);
            name = itemView.findViewById(R.id.txtName);
            price = itemView.findViewById(R.id.txtPrice);
            btnRemove = itemView.findViewById(R.id.btnRemoveFavorite);
            viewOutOfStock = itemView.findViewById(R.id.viewOutOfStock);
            txtOutOfStock = itemView.findViewById(R.id.txtOutOfStock);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product p = list.get(position);

        String lang = LocaleHelper.getLanguage(holder.itemView.getContext());
        holder.name.setText(LangHelper.getName(p, lang));

        ProductPriceUtil.PriceInfo priceInfo = ProductPriceUtil.getPriceInfo(p.getProduct_id(), p.getPrice());
        TextView txtDiscount = holder.itemView.findViewById(R.id.txtDiscount);
        TextView txtOldPrice = holder.itemView.findViewById(R.id.txtOldPrice);

        holder.price.setText(priceInfo.formattedCurrentPrice);

        if (priceInfo.isDiscounted) {
            if (txtDiscount != null) {
                txtDiscount.setVisibility(View.VISIBLE);
                txtDiscount.setText("-" + priceInfo.discountPercent + "%");
            }
            if (txtOldPrice != null) {
                txtOldPrice.setVisibility(View.VISIBLE);
                txtOldPrice.setText(priceInfo.formattedOldPrice);
                txtOldPrice.setPaintFlags(txtOldPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            }
        } else {
            if (txtDiscount != null) txtDiscount.setVisibility(View.GONE);
            if (txtOldPrice != null) txtOldPrice.setVisibility(View.GONE);
        }
        
        if (isWishlist && holder.btnRemove != null) {
            holder.btnRemove.setVisibility(View.VISIBLE);
            holder.btnRemove.setOnClickListener(v -> {
                SharedPreferences pref = v.getContext().getSharedPreferences("USER_INFO", android.content.Context.MODE_PRIVATE);
                int userId = pref.getInt("user_id", -1);
                if (userId != -1) {
                    new Thread(() -> {
                        AppDatabase.getInstance(v.getContext()).shopDao().deleteWishlist(userId, p.getProduct_id());
                        v.post(() -> {
                            list.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, list.size());
                            ToastUtil.showCustomToast(v.getContext(), v.getContext().getString(R.string.removed_from_wishlist));
                        });
                    }).start();
                }
            });
        } else if (holder.btnRemove != null) {
            holder.btnRemove.setVisibility(View.GONE);
        }

        // Crash Fix: Add null check for product image URL
        String imageUrl = (p.getImage() != null && !p.getImage().isEmpty()) ? p.getImage() : "https://cdn-icons-png.flaticon.com/512/570/570223.png";

        Glide.with(holder.itemView.getContext())
                .load(imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(holder.img);

        if (p.getStock() == 0) {
            if (holder.viewOutOfStock != null) holder.viewOutOfStock.setVisibility(View.VISIBLE);
            if (holder.txtOutOfStock != null) {
                holder.txtOutOfStock.setText(holder.itemView.getContext().getString(R.string.out_of_stock));
                holder.txtOutOfStock.setVisibility(View.VISIBLE);
            }
        } else {
            if (holder.viewOutOfStock != null) holder.viewOutOfStock.setVisibility(View.GONE);
            if (holder.txtOutOfStock != null) holder.txtOutOfStock.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (isAdminMode) {
                Intent intent = new Intent(v.getContext(), EditProductActivity.class);
                intent.putExtra("product_id", p.getProduct_id());
                v.getContext().startActivity(intent);
            } else {
                Intent intent = new Intent(v.getContext(), ProductDetailActivity.class);
                intent.putExtra("product_id", p.getProduct_id());
                v.getContext().startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }
}
