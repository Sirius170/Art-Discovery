package com.example.artdiscovery;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.artdiscovery.firebase.FavoriteManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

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

        // Day 3 Firestore 連線測試（驗證成功後可註解或移除）
        //runFirestoreConnectionTest();
    }

    /*private void runFirestoreConnectionTest() {
        FavoriteManager favoriteManager = new FavoriteManager(this);
        favoriteManager.testConnection(new FavoriteManager.ConnectionCallback() {
            @Override
            public void onSuccess(String message) {
                Log.d(TAG, message);
                Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e(TAG, errorMessage);
                Toast.makeText(MainActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }*/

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

    private void loadLanguagePreference() {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        isEnglish = prefs.getBoolean(KEY_IS_ENGLISH, false);
    }

    private void saveLanguagePreference(boolean english) {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_IS_ENGLISH, english).apply();
    }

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

    private void setupDailyDate() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        tvDailyDate.setText(today);
    }

    private void setupListeners() {
        btnToggleLang.setOnClickListener(v -> {
            isEnglish = !isEnglish;
            saveLanguagePreference(isEnglish);
            updateLanguageUI();

            String msg = isEnglish ? "Switched to English" : "已切換為中文介面";
            Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
        });

        cardDailyArtwork.setOnClickListener(v -> {
            String msg = isEnglish ? "Daily Pick Details (Coming Soon)" : "每日推薦詳情（開發中）";
            Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
        });

        btnOpenBlindBox.setOnClickListener(v -> {
            String msg = isEnglish ? "Opening: Art Blind Box" : "即將前往：藝術盲盒";
            Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
        });

        btnSearch.setOnClickListener(v -> {
            String msg = isEnglish ? "Opening: Search & Filter" : "即將前往：搜尋與分類";
            Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
        });

        btnFavorites.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FavoriteActivity.class);
            startActivity(intent);
        });
    }
}