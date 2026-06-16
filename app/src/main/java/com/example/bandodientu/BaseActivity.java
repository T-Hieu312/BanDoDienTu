package com.example.bandodientu;

import android.content.Context;
import androidx.appcompat.app.AppCompatActivity;
import com.example.bandodientu.util.LocaleHelper;

public class BaseActivity extends AppCompatActivity {
    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase));
    }
}
