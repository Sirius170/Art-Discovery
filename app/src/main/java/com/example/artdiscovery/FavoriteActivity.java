package com.example.artdiscovery;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.artdiscovery.adapter.ArtAdapter;
import com.example.artdiscovery.model.Artwork;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FavoriteActivity extends AppCompatActivity {

    private Button btnBackHome;
    private TextView tvFavoriteTitle;
    private TextView tvFavoriteCount;
    private ListView lvFavorites;
    private TextView tvEmptyFavorites;

    private ArtAdapter adapter;
    private final List<Artwork> favoriteList = new ArrayList<>();
    private boolean isEnglish = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite);

        loadLanguagePreference();
        initViews();
        loadSampleFavorites(); // Day 4 先用測試資料驗證 ListView UI，Day 5 改接 Firestore
        setupAdapter();
        updateLanguageUI();
        updateEmptyState();
        setupListeners();
    }

    private void loadLanguagePreference() {
        SharedPreferences prefs = getSharedPreferences(MainActivity.PREF_NAME, MODE_PRIVATE);
        isEnglish = prefs.getBoolean(MainActivity.KEY_IS_ENGLISH, false);
    }

    private void initViews() {
        btnBackHome = findViewById(R.id.btnBackHome);
        tvFavoriteTitle = findViewById(R.id.tvFavoriteTitle);
        tvFavoriteCount = findViewById(R.id.tvFavoriteCount);
        lvFavorites = findViewById(R.id.lvFavorites);
        tvEmptyFavorites = findViewById(R.id.tvEmptyFavorites);
    }

    private void loadSampleFavorites() {
        favoriteList.clear();
        favoriteList.add(new Artwork("1", "星夜 The Starry Night", "Vincent van Gogh", "1889", ""));
        favoriteList.add(new Artwork("2", "吶喊 The Scream", "Edvard Munch", "1893", ""));
        favoriteList.add(new Artwork("3", "記憶的永恆", "Salvador Dalí", "1931", ""));
    }

    private void setupAdapter() {
        adapter = new ArtAdapter(this, favoriteList, true, (artwork, position) -> {
            favoriteList.remove(position);
            adapter.notifyDataSetChanged();
            updateFavoriteCount();
            updateEmptyState();

            String msg = isEnglish
                    ? "Removed: " + artwork.getTitle()
                    : "已移除收藏：" + artwork.getTitle();
            Toast.makeText(FavoriteActivity.this, msg, Toast.LENGTH_SHORT).show();
        });
        lvFavorites.setAdapter(adapter);
    }

    private void updateLanguageUI() {
        if (isEnglish) {
            btnBackHome.setText("← Back");
            tvFavoriteTitle.setText("My Favorites");
            tvEmptyFavorites.setText("No favorites yet.\nOpen a blind box or search to explore!");
        } else {
            btnBackHome.setText("← 返回");
            tvFavoriteTitle.setText("我的收藏");
            tvEmptyFavorites.setText("目前還沒有收藏的作品\n快去開啟盲盒或搜尋探索吧！");
        }
        updateFavoriteCount();
    }

    private void updateFavoriteCount() {
        int count = favoriteList.size();
        if (isEnglish) {
            tvFavoriteCount.setText(String.format(Locale.getDefault(), "%d items", count));
        } else {
            tvFavoriteCount.setText(String.format(Locale.getDefault(), "%d 件", count));
        }
    }

    private void updateEmptyState() {
        boolean isEmpty = favoriteList.isEmpty();
        lvFavorites.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        tvEmptyFavorites.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    private void setupListeners() {
        btnBackHome.setOnClickListener(v -> finish());

        lvFavorites.setOnItemClickListener((parent, view, position, id) -> {
            Artwork selected = favoriteList.get(position);
            String msg = isEnglish
                    ? "Selected: " + selected.getTitle()
                    : "查看作品：" + selected.getTitle();
            Toast.makeText(FavoriteActivity.this, msg, Toast.LENGTH_SHORT).show();
        });
    }
}