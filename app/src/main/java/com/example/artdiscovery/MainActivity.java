package com.example.artdiscovery;

import android.content.SharedPreferences;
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

    // SharedPreferences 設定常數（後續其他頁面也可共用）
    public static final String PREF_NAME = "AppSettings";
    public static final String KEY_IS_ENGLISH = "is_english";

    private TextView tvAppSubtitle;
    private TextView tvDailySectionTitle;
    private TextView tvDailyDate;
    private TextView tvDailyTitle;
    private TextView tvDailyArtist;
    private ImageView ivDailyArtwork;
    private CardView cardDailyArtwork;

    private Button btnToggleLang;
    private Button btnOpenBlindBox;
    private Button btnSearch;
    private Button btnFavorites;

    private boolean isEnglish = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        loadLanguagePreference();
        setupDailyDate();
        updateLanguageUI();
        setupListeners();
    }

    private void initViews() {
        tvAppSubtitle = findViewById(R.id.tvAppSubtitle);
        tvDailySectionTitle = findViewById(R.id.tvDailySectionTitle);
        tvDailyDate = findViewById(R.id.tvDailyDate);
        tvDailyTitle = findViewById(R.id.tvDailyTitle);
        tvDailyArtist = findViewById(R.id.tvDailyArtist);
        ivDailyArtwork = findViewById(R.id.ivDailyArtwork);
        cardDailyArtwork = findViewById(R.id.cardDailyArtwork);

        btnToggleLang = findViewById(R.id.btnToggleLang);
        btnOpenBlindBox = findViewById(R.id.btnOpenBlindBox);
        btnSearch = findViewById(R.id.btnSearch);
        btnFavorites = findViewById(R.id.btnFavorites);
    }

    /**
     * 讀取上次儲存的語言偏好設定（預設為中文）
     */
    private void loadLanguagePreference() {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        isEnglish = prefs.getBoolean(KEY_IS_ENGLISH, false);
    }

    /**
     * 儲存語言偏好設定
     */
    private void saveLanguagePreference(boolean english) {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_IS_ENGLISH, english).apply();
    }

    /**
     * 根據目前語言狀態更新首頁所有文字
     */
    private void updateLanguageUI() {
        if (isEnglish) {
            btnToggleLang.setText("中文");
            tvAppSubtitle.setText("Art Blind Box | Explore Classic Masterpieces");
            tvDailySectionTitle.setText("Daily Art Pick");
            tvDailyTitle.setText("Loading today's pick...");
            tvDailyArtist.setText("Tap to view artwork details");
            btnOpenBlindBox.setText("🎁 Open Today's Blind Box");
            btnSearch.setText("🔍 Search & Filter");
            btnFavorites.setText("❤️ My Favorites");
        } else {
            btnToggleLang.setText("EN");
            tvAppSubtitle.setText("藝術盲盒｜探索世界各地的經典作品");
            tvDailySectionTitle.setText("每日藝術推薦");
            tvDailyTitle.setText("今日推薦作品載入中...");
            tvDailyArtist.setText("點擊查看作品詳細資訊");
            btnOpenBlindBox.setText("🎁 開啟今日藝術盲盒");
            btnSearch.setText("🔍 搜尋與分類");
            btnFavorites.setText("❤️ 我的收藏");
        }
    }

    /**
     * 顯示今日日期（yyyy-MM-dd），後續會作為「每日藝術推薦」的固定日期基準
     */
    private void setupDailyDate() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        tvDailyDate.setText(today);
    }

    private void setupListeners() {
        // 0. 切換中／英文介面
        btnToggleLang.setOnClickListener(v -> {
            isEnglish = !isEnglish;
            saveLanguagePreference(isEnglish);
            updateLanguageUI();

            String msg = isEnglish ? "Switched to English" : "已切換為中文介面";
            Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
        });

        // 1. 點擊每日推薦卡片
        cardDailyArtwork.setOnClickListener(v -> {
            String msg = isEnglish ? "Daily Pick Details (Coming Soon)" : "每日推薦詳情（開發中）";
            Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
        });

        // 2. 前往藝術盲盒頁面（A + B 協作）
        btnOpenBlindBox.setOnClickListener(v -> {
            // TODO: 建立 BlindBoxActivity 後解除下方註解
            // startActivity(new Intent(MainActivity.this, BlindBoxActivity.class));
            String msg = isEnglish ? "Opening: Art Blind Box" : "即將前往：藝術盲盒";
            Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
        });

        // 3. 前往搜尋與分類頁面（A 負責）
        btnSearch.setOnClickListener(v -> {
            // TODO: 與 A 整合 SearchActivity 後解除下方註解
            // startActivity(new Intent(MainActivity.this, SearchActivity.class));
            String msg = isEnglish ? "Opening: Search & Filter" : "即將前往：搜尋與分類";
            Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
        });

        // 4. 前往我的收藏頁面（B 負責）
        btnFavorites.setOnClickListener(v -> {
            // TODO: 建立 FavoritesActivity 後解除下方註解
            // startActivity(new Intent(MainActivity.this, FavoritesActivity.class));
            String msg = isEnglish ? "Opening: My Favorites" : "即將前往：我的收藏";
            Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
        });
    }
}