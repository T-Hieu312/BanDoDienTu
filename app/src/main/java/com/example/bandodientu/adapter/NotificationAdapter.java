package com.example.bandodientu.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.R;
import com.example.bandodientu.model.Notification;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private final List<Notification> list;
    private final OnNotifClickListener listener;

    public interface OnNotifClickListener {
        void onItemClick(Notification n);
    }

    public NotificationAdapter(List<Notification> list, OnNotifClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgIcon;
        TextView txtTitle, txtMessage, txtTime;
        View dotUnread, divider;

        public ViewHolder(View v) {
            super(v);
            imgIcon    = v.findViewById(R.id.imgNotifIcon);
            txtTitle   = v.findViewById(R.id.txtNotifTitle);
            txtMessage = v.findViewById(R.id.txtNotifMessage);
            txtTime    = v.findViewById(R.id.txtNotifTime);
            dotUnread  = v.findViewById(R.id.dotUnread);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Notification n = list.get(position);
        Context ctx = holder.itemView.getContext();

        String title;
        String message;
        int iconRes;

        int extraId = 0;
        try { extraId = Integer.parseInt(n.extra_data); } catch (Exception ignored) {}

        switch (n.type == null ? "" : n.type) {
            case "ORDER_CONFIRMED":
                title   = ctx.getString(R.string.notif_order_title);
                message = ctx.getString(R.string.notif_order_msg, extraId);
                iconRes = android.R.drawable.ic_menu_send;
                break;
            case "ORDER_DELIVERED":
                title   = ctx.getString(R.string.notif_delivered_title);
                message = ctx.getString(R.string.notif_delivered_msg, extraId);
                iconRes = android.R.drawable.ic_menu_directions;
                break;
            case "PROMO_FLASH_SALE":
                title   = ctx.getString(R.string.notif_promo_title_1);
                message = ctx.getString(R.string.notif_promo_msg_1);
                iconRes = android.R.drawable.ic_menu_today;
                break;
            case "PROMO_NEW_ARRIVAL":
                title   = ctx.getString(R.string.notif_promo_title_2);
                message = ctx.getString(R.string.notif_promo_msg_2);
                iconRes = android.R.drawable.ic_menu_gallery;
                break;
            case "SYSTEM_WELCOME":
            default:
                title   = ctx.getString(R.string.notif_system_title);
                message = ctx.getString(R.string.notif_system_msg);
                iconRes = android.R.drawable.ic_dialog_info;
                break;
        }

        holder.txtTitle.setText(title);
        holder.txtMessage.setText(message);
        holder.txtTime.setText(n.timestamp != null ? n.timestamp : "");
        holder.imgIcon.setImageResource(iconRes);

        if (n.is_read == 0) {
            holder.itemView.setBackgroundResource(R.drawable.bg_notif_unread);
            holder.dotUnread.setVisibility(View.VISIBLE);
            holder.txtTitle.setTextColor(Color.parseColor("#003399"));
        } else {
            holder.itemView.setBackgroundColor(Color.WHITE);
            holder.dotUnread.setVisibility(View.GONE);
            holder.txtTitle.setTextColor(Color.parseColor("#333333"));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(n);
        });
    }

    @Override
    public int getItemCount() { return list.size(); }
}
