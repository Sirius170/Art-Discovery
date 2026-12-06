package com.example.artdiscovery;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvDailyDate;
    private TextView tvDailyTitle;
    private TextView tvDailyArtist;
    private ImageView ivDailyArtwork;
    private CardView cardDailyArtwork;

    private Button btnOpenBlindBox;
    private Button btnSearch;
    private Button btnFavorites;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupDailyDate();
        setupListeners();
    }

    private void initViews() {
        tvDailyDate = findViewById(R.id.tvDailyDate);
        tvDailyTitle = findViewById(R.id.tvDailyTitle);
        tvDailyArtist = findViewById(R.id.tvDailyArtist);
        ivDailyArtwork = findViewById(R.id.ivDailyArtwork);
        cardDailyArtwork = findViewById(R.id.cardDailyArtwork);

        btnOpenBlindBox = findViewById(R.id.btnOpenBlindBox);
        btnSearch = findViewById(R.id.btnSearch);
        btnFavorites = findViewById(R.id.btnFavorites);
    }

    /**
     * 顯示今日日期（yyyy-MM-dd），後續會作為「每日藝術推薦」的固定日期基準
     */
    private void setupDailyDate() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        tvDailyDate.setText(today);
    }

    private void setupListeners() {
        // 1. 點擊每日推薦卡片
        cardDailyArtwork.setOnClickListener(v -> {
            // TODO: 後續整合每日推薦作品詳情頁
            Toast.makeText(MainActivity.this, "每日推薦詳情（開發中）", Toast.LENGTH_SHORT).show();
        });

        // 2. 前往藝術盲盒頁面（A + B 協作）
        btnOpenBlindBox.setOnClickListener(v -> {
            // TODO: 建立 BlindBoxActivity 後解除下方註解
            // startActivity(new Intent(MainActivity.this, BlindBoxActivity.class));
            Toast.makeText(MainActivity.this, "即將前往：藝術盲盒", Toast.LENGTH_SHORT).show();
        });

        // 3. 前往搜尋與分類頁面（A 負責）
        btnSearch.setOnClickListener(v -> {
            // TODO: 與 A 整合 SearchActivity 後解除下方註解
            // startActivity(new Intent(MainActivity.this, SearchActivity.class));
            Toast.makeText(MainActivity.this, "即將前往：搜尋與分類", Toast.LENGTH_SHORT).show();
        });

        // 4. 前往我的收藏頁面（B 負責）
        btnFavorites.setOnClickListener(v -> {
            // TODO: 建立 FavoritesActivity 後解除下方註解
            // startActivity(new Intent(MainActivity.this, FavoritesActivity.class));
            Toast.makeText(MainActivity.this, "即將前往：我的收藏", Toast.LENGTH_SHORT).show();
        });
    }
}