package com.example.bandodientu;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.bandodientu.adapter.AdminUsersAdapter;
import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.User;
import com.example.bandodientu.util.ToastUtil;
import java.util.List;

public class AdminUsersActivity extends AppCompatActivity {

    private RecyclerView rvUsers;
    private AdminUsersAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_users);

        rvUsers = findViewById(R.id.rvAdminUsers);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        loadUsers();
    }

    private void loadUsers() {
        AppDatabase db = AppDatabase.getInstance(this);
        List<User> users = db.shopDao().getAllUsers();
        
        adapter = new AdminUsersAdapter(users, user -> {
            // Confirm delete
            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Xóa người dùng")
                .setMessage("Bạn có chắc chắn muốn xóa người dùng " + user.full_name + "?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    // Note: In a real app, you might want to check if they have active orders first
                    // For now, let's just show a toast as deleting users might break foreign keys if not handled
                    ToastUtil.showCustomToast(this, "Chức năng xóa đang được bảo trì để đảm bảo an toàn dữ liệu");
                })
                .setNegativeButton("Hủy", null)
                .show();
        });
        
        rvUsers.setLayoutManager(new LinearLayoutManager(this));
        rvUsers.setAdapter(adapter);
    }
}
