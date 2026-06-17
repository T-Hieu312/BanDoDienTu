package com.example.bandodientu;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bandodientu.adapter.NotificationAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Notification;

import java.util.ArrayList;
import java.util.List;

public class NotificationActivity extends BaseActivity {

    private RecyclerView rvNotifications;
    private View layoutEmpty;
    private NotificationAdapter adapter;
    private List<Notification> list = new ArrayList<>();
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        SharedPreferences pref = getSharedPreferences("USER_INFO", MODE_PRIVATE);
        userId = pref.getInt("user_id", -1);

        rvNotifications = findViewById(R.id.rvNotifications);
        layoutEmpty = findViewById(R.id.layoutEmpty);

        rvNotifications.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnMarkAllRead).setOnClickListener(v -> markAllRead());

        loadNotifications();
    }

    private void loadNotifications() {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            list = userId != -1
                    ? db.shopDao().getNotifications(userId)
                    : db.shopDao().getNotifications(0);
            runOnUiThread(() -> {
                if (list.isEmpty()) {
                    layoutEmpty.setVisibility(View.VISIBLE);
                    rvNotifications.setVisibility(View.GONE);
                } else {
                    layoutEmpty.setVisibility(View.GONE);
                    rvNotifications.setVisibility(View.VISIBLE);
                    adapter = new NotificationAdapter(list, notif -> {
                        if (notif.is_read == 0) {
                            notif.is_read = 1;
                            new Thread(() ->
                                AppDatabase.getInstance(this).shopDao().markNotifRead(notif.notification_id)
                            ).start();
                            adapter.notifyDataSetChanged();
                        }
                    });
                    rvNotifications.setLayoutManager(new LinearLayoutManager(this));
                    rvNotifications.setAdapter(adapter);
                }
            });
        }).start();
    }

    private void markAllRead() {
        new Thread(() -> {
            AppDatabase.getInstance(this).shopDao().markAllRead(userId != -1 ? userId : 0);
            for (Notification n : list) n.is_read = 1;
            runOnUiThread(() -> {
                if (adapter != null) adapter.notifyDataSetChanged();
            });
        }).start();
    }
}
