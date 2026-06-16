package com.example.bandodientu.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bandodientu.R;
import com.example.bandodientu.model.Category;
import com.example.bandodientu.util.LocaleHelper;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    private List<Category> list;
    private OnCategoryClickListener listener;
    private boolean isVerticalMode = false;
    private boolean isGridMode = false;

    public interface OnCategoryClickListener {
        void onClick(Category category);
    }

    public CategoryAdapter(List<Category> list, OnCategoryClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    public void setVerticalMode(boolean verticalMode) {
        isVerticalMode = verticalMode;
    }

    public void setGridMode(boolean gridMode) {
        isGridMode = gridMode;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView img;
        TextView name;

        public ViewHolder(View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgCategory);
            name = itemView.findViewById(R.id.txtCategoryName);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = R.layout.item_category;
        if (isVerticalMode) {
            layoutId = R.layout.item_category_vertical;
        } else if (isGridMode) {
            layoutId = R.layout.item_category_grid;
        }
        
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (list == null || position >= list.size()) return;
        
        Category c = list.get(position);
        if (c == null) return;
        
        Context context = holder.itemView.getContext();
        
        if (holder.name != null) {
            String displayName = c.name != null ? c.name : "";
            
            // DYNAMIC TRANSLATION (Since DB is fixed to Vietnamese)
            String lang = LocaleHelper.getLanguage(context);
            if (lang.equals("en")) {
                if (displayName.equalsIgnoreCase("Điện lạnh")) displayName = context.getString(R.string.cat_refrigeration);
                else if (displayName.equalsIgnoreCase("Điện tử")) displayName = context.getString(R.string.cat_electronics);
                else if (displayName.equalsIgnoreCase("Điện gia dụng")) displayName = context.getString(R.string.cat_appliances);
                else if (displayName.equalsIgnoreCase("Điện thoại")) displayName = context.getString(R.string.cat_others); // Mapping to others or phone
                else if (displayName.equalsIgnoreCase("Sản phẩm khác")) displayName = context.getString(R.string.cat_others);
            }
            
            holder.name.setText(displayName);
        }

        if (context != null && holder.img != null) {
            Object imageSource = null;
            
            if (c.image != null && !c.image.isEmpty()) {
                if (c.image.startsWith("http")) {
                    imageSource = c.image;
                } else {
                    int resId = context.getResources().getIdentifier(c.image, "drawable", context.getPackageName());
                    if (resId != 0) {
                        imageSource = resId;
                    } else {
                        imageSource = R.drawable.category;
                    }
                }
            } else {
                imageSource = R.drawable.category;
            }

            try {
                Glide.with(context)
                        .load(imageSource)
                        .placeholder(R.drawable.category)
                        .error(R.drawable.category)
                        .into(holder.img);
            } catch (Exception e) {
                Log.e("CategoryAdapter", "Glide error: " + e.getMessage());
                holder.img.setImageResource(R.drawable.category);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(c);
        });
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }
}
