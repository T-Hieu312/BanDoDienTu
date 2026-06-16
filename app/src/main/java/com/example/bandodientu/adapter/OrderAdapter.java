package com.example.bandodientu.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.OrderDetailActivity;
import com.example.bandodientu.R;
import com.example.bandodientu.model.Order;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private List<Order> list;

    public OrderAdapter(List<Order> list) {
        this.list = list;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView id, status, date, total;

        public ViewHolder(View itemView) {
            super(itemView);
            id = itemView.findViewById(R.id.txtOrderId);
            status = itemView.findViewById(R.id.txtOrderStatus);
            date = itemView.findViewById(R.id.txtOrderDate);
            total = itemView.findViewById(R.id.txtOrderTotal);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order o = list.get(position);
        holder.id.setText("Đơn hàng #" + o.order_id);
        holder.total.setText("Tổng tiền: " + String.format("%,.0f₫", o.total_amount));
        
        // Mock date
        holder.date.setText("Ngày đặt: 09/06/2026");

        if (o.status == 1) {
            holder.status.setText("Chờ xác nhận");
            holder.status.setTextColor(android.graphics.Color.parseColor("#FFA500"));
        } else if (o.status == 2) {
            holder.status.setText("Chờ lấy hàng");
            holder.status.setTextColor(android.graphics.Color.parseColor("#4285F4"));
        } else if (o.status == 3) {
            holder.status.setText("Đang giao");
            holder.status.setTextColor(android.graphics.Color.parseColor("#0066FF"));
        } else if (o.status == 4) {
            holder.status.setText("Đã giao");
            holder.status.setTextColor(android.graphics.Color.parseColor("#009933"));
        } else if (o.status == -1) {
            holder.status.setText("Đã hủy");
            holder.status.setTextColor(android.graphics.Color.parseColor("#FF0000"));
        } else {
            holder.status.setText("Đã giao");
            holder.status.setTextColor(android.graphics.Color.parseColor("#009933"));
        }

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
