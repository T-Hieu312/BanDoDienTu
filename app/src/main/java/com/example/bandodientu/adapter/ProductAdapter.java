package com.example.bandodientu.adapter;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bandodientu.R;
import com.example.bandodientu.model.Product;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    List<Product> list;

    public ProductAdapter(List<Product> list) {
        this.list = list;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView img;
        TextView name, price;

        public ViewHolder(View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgProduct);
            name = itemView.findViewById(R.id.txtName);
            price = itemView.findViewById(R.id.txtPrice);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Product p = list.get(position);

        holder.name.setText(p.getName());
        holder.price.setText(p.getPrice() + "đ");
        Glide.with(holder.itemView.getContext())
                .load(p.getImage()) // p.getImage() lúc này là String (link ảnh)
                .into(holder.img);

        // click item
        holder.itemView.setOnClickListener(v -> {
            // xử lý click
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}