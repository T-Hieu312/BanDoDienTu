package com.example.bandodientu;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.TextView;

import com.example.bandodientu.util.ToastUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class WalletActivity extends BaseActivity {

    private TextView txtBalance;
    private int userId;
    private SharedPreferences walletPref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallet);

        txtBalance = findViewById(R.id.txtBalance);

        SharedPreferences userPref = getSharedPreferences("USER_INFO", MODE_PRIVATE);
        userId = userPref.getInt("user_id", -1);
        walletPref = getSharedPreferences("WALLET_PREF", MODE_PRIVATE);

        refreshBalance();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnTopUp).setOnClickListener(v -> showTopUpDialog());
        findViewById(R.id.btnHistory).setOnClickListener(v -> showHistory());
    }

    private void refreshBalance() {
        long balance = walletPref.getLong("balance_" + userId, 0);
        txtBalance.setText(String.format("%,d₫", balance));
    }

    private void showTopUpDialog() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint(getString(R.string.wallet_topup_hint));
        input.setPadding(48, 32, 48, 32);

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.wallet_topup_dialog_title))
                .setMessage(getString(R.string.wallet_topup_dialog_msg))
                .setView(input)
                .setPositiveButton(getString(R.string.top_up), (dialog, which) -> {
                    String amountStr = input.getText().toString().trim();
                    if (amountStr.isEmpty()) {
                        ToastUtil.showCustomToast(this, getString(R.string.wallet_enter_amount));
                        return;
                    }
                    try {
                        long amount = Long.parseLong(amountStr);
                        if (amount <= 0) {
                            ToastUtil.showCustomToast(this, getString(R.string.wallet_amount_positive));
                            return;
                        }
                        topUp(amount);
                    } catch (NumberFormatException e) {
                        ToastUtil.showCustomToast(this, getString(R.string.wallet_invalid_amount));
                    }
                })
                .setNegativeButton(getString(R.string.confirm_no), null)
                .show();
    }

    private void topUp(long amount) {
        long currentBalance = walletPref.getLong("balance_" + userId, 0);
        long newBalance = currentBalance + amount;
        String date = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

        String historyKey = "history_" + userId;
        String existingJson = walletPref.getString(historyKey, "[]");

        try {
            JSONArray existing = new JSONArray(existingJson);
            JSONObject tx = new JSONObject();
            tx.put("amount", amount);
            tx.put("date", date);
            tx.put("type", "Nạp tiền");

            JSONArray updated = new JSONArray();
            updated.put(tx);
            for (int i = 0; i < existing.length(); i++) updated.put(existing.get(i));

            walletPref.edit()
                    .putLong("balance_" + userId, newBalance)
                    .putString(historyKey, updated.toString())
                    .apply();
        } catch (JSONException e) {
            walletPref.edit().putLong("balance_" + userId, newBalance).apply();
        }

        refreshBalance();
        ToastUtil.showCustomToast(this, getString(R.string.wallet_topup_success, amount));
    }

    private void showHistory() {
        String historyKey = "history_" + userId;
        String json = walletPref.getString(historyKey, "[]");

        StringBuilder sb = new StringBuilder();
        try {
            JSONArray arr = new JSONArray(json);
            if (arr.length() == 0) {
                sb.append(getString(R.string.no_wallet_history));
            } else {
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject tx = arr.getJSONObject(i);
                    sb.append("+ ").append(String.format("%,d₫", tx.getLong("amount")))
                            .append("  |  ").append(tx.getString("date"))
                            .append("\n");
                }
            }
        } catch (JSONException e) {
            sb.append(getString(R.string.wallet_history_error));
        }

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.wallet_history_title))
                .setMessage(sb.toString().trim())
                .setPositiveButton(getString(R.string.dialog_close), null)
                .show();
    }
}
