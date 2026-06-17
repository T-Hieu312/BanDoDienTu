package com.example.bandodientu.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;

import com.example.bandodientu.MainActivity;
import com.example.bandodientu.R;
import com.example.bandodientu.util.LocaleHelper;

public class AdminSettingsFragment extends Fragment {

    public AdminSettingsFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_settings, container, false);

        view.findViewById(R.id.btnAdminChangeLanguage).setOnClickListener(v -> toggleLanguage());

        SharedPreferences pref = requireActivity().getSharedPreferences("USER_INFO", Context.MODE_PRIVATE);
        String email = pref.getString("email", "admin@gmail.com");
        android.widget.TextView txtEmail = view.findViewById(R.id.txtAdminSettingsEmail);
        if (txtEmail != null) txtEmail.setText(email);

        return view;
    }

    private void toggleLanguage() {
        String currentLang = LocaleHelper.getLanguage(getContext());
        String targetLang = currentLang.equals("vi") ? "en" : "vi";
        String message = "vi".equals(targetLang)
                ? getString(R.string.lang_confirm_msg_to_vi)
                : getString(R.string.lang_confirm_msg);

        new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setTitle(getString(R.string.lang_confirm_title))
                .setMessage(message)
                .setPositiveButton(getString(R.string.confirm_yes), (dialog, which) -> {
                    LocaleHelper.setLocale(getContext(), targetLang);
                    Intent intent = new Intent(getActivity(), MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    if (getActivity() != null) getActivity().finish();
                })
                .setNegativeButton(getString(R.string.confirm_no), null)
                .show();
    }
}
