package com.example.bandodientu.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.OrderDetailActivity;
import com.example.bandodientu.R;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Notification;
import com.example.bandodientu.model.Order;
import com.example.bandodientu.util.PushNotifHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.ViewHolder> {

    private List<Order> list;
    private OnOrderActionListener listener;
    private final int[] statusCodes = {-1, 1, 2, 3, 4};

    public interface OnOrderActionListener {
        void onAction();
    }

    public AdminOrderAdapter(List<Order> list, OnOrderActionListener listener) {
        this.list = list;
        this.listener = listener;
    }

    private String[] getLocalizedStatusNames(android.content.Context context) {
        return new String[]{
            context.getString(R.string.status_name_canceled),
            context.getString(R.string.status_name_pending),
            context.getString(R.string.status_name_pickup),
            context.getString(R.string.status_name_shipping),
            context.getString(R.string.status_name_delivered)
        };
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView id, total;
        Spinner spinnerStatus;
        Button btnCancel;

        public ViewHolder(View itemView) {
            super(itemView);
            id = itemView.findViewById(R.id.txtOrderId);
            total = itemView.findViewById(R.id.txtTotal);
            spinnerStatus = itemView.findViewById(R.id.spinnerStatus);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order o = list.get(position);
        holder.id.setText(holder.itemView.getContext().getString(R.string.order_id_prefix, o.order_id));
        holder.total.setText(String.format("%,.0f₫", o.total_amount));

        ArrayAdapter<String> adapter = new ArrayAdapter<>(holder.itemView.getContext(),
                android.R.layout.simple_spinner_item, getLocalizedStatusNames(holder.itemView.getContext()));
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        holder.spinnerStatus.setAdapter(adapter);

        int selectionIndex = 1;
        for (int i = 0; i < statusCodes.length; i++) {
            if (statusCodes[i] == o.status) {
                selectionIndex = i;
                break;
            }
        }
        
        final int finalSelection = selectionIndex;
        holder.spinnerStatus.post(() -> holder.spinnerStatus.setSelection(finalSelection, false));

        holder.spinnerStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                int newStatus = statusCodes[pos];
                if (newStatus != o.status) {
                    o.status = newStatus;
                    new Thread(() -> {
                        Context ctx = holder.itemView.getContext();
                        AppDatabase.getInstance(ctx).shopDao().updateOrder(o);
                        if (newStatus == 4) {
                            String ts = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
                            Notification notif = new Notification();
                            notif.user_id = o.user_id;
                            notif.type = "ORDER_DELIVERED";
                            notif.extra_data = String.valueOf(o.order_id);
                            notif.timestamp = ts;
                            notif.is_read = 0;
                            AppDatabase.getInstance(ctx).shopDao().insertNotification(notif);
                            holder.itemView.post(() -> PushNotifHelper.showOrderDelivered(ctx, o.order_id));
                        }
                        if (listener != null) holder.itemView.post(() -> listener.onAction());
                    }).start();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        holder.btnCancel.setOnClickListener(v -> {
            o.status = -1; // canceled
            new Thread(() -> {
                AppDatabase.getInstance(v.getContext()).shopDao().updateOrder(o);
                if (listener != null) holder.itemView.post(() -> listener.onAction());
            }).start();
        });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), OrderDetailActivity.class);
            intent.putExtra("order_id", o.order_id);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}
