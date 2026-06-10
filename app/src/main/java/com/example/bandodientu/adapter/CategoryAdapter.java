package com.example.bandodientu.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bandodientu.CategoryProductsActivity;
import com.example.bandodientu.R;
import com.example.bandodientu.model.Category;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    private List<Category> list;

    public CategoryAdapter(List<Category> list) {
        this.list = list;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        ImageView img;

        public ViewHolder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.txtCategoryName);
            img = itemView.findViewById(R.id.imgCategoryIcon);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Category c = list.get(position);
        holder.name.setText(c.name);
        
        if (c.image != null && !c.image.isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(c.image)
                    .into(holder.img);
        } else {
            holder.img.setImageResource(android.R.drawable.ic_menu_help);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), CategoryProductsActivity.class);
            intent.putExtra("category_id", c.category_id);
            intent.putExtra("category_name", c.name);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}