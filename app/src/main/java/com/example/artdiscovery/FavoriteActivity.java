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
import com.example.artdiscovery.firebase.FavoriteManager;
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
    private FavoriteManager favoriteManager;
    private final List<Artwork> favoriteList = new ArrayList<>();
    private boolean isEnglish = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite);

        favoriteManager = new FavoriteManager(this);

        loadLanguagePreference();
        initViews();
        setupAdapter();
        updateLanguageUI();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLanguagePreference();
        updateLanguageUI();
        loadFavoritesFromFirestore();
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

    private void setupAdapter() {
        adapter = new ArtAdapter(this, favoriteList, true, (artwork, position) -> {
            favoriteManager.removeFavorite(artwork.getId(), new FavoriteManager.ActionCallback() {
                @Override
                public void onSuccess() {
                    if (position >= 0 && position < favoriteList.size()) {
                        favoriteList.remove(position);
                        adapter.notifyDataSetChanged();
                        updateFavoriteCount();
                        updateEmptyState();
                    }
                    String msg = isEnglish
                            ? "Removed: " + artwork.getTitle()
                            : "已移除收藏：" + artwork.getTitle();
                    Toast.makeText(FavoriteActivity.this, msg, Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(String errorMessage) {
                    String msg = isEnglish
                            ? "Failed to remove: " + errorMessage
                            : "移除失敗：" + errorMessage;
                    Toast.makeText(FavoriteActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            });
        });
        lvFavorites.setAdapter(adapter);
    }

    private void loadFavoritesFromFirestore() {
        favoriteManager.getFavorites(new FavoriteManager.LoadFavoritesCallback() {
            @Override
            public void onSuccess(List<Artwork> artworks) {
                favoriteList.clear();
                favoriteList.addAll(artworks);
                adapter.notifyDataSetChanged();
                updateFavoriteCount();
                updateEmptyState();
            }

            @Override
            public void onFailure(String errorMessage) {
                updateFavoriteCount();
                updateEmptyState();
                String msg = isEnglish
                        ? "Failed to load favorites: " + errorMessage
                        : "讀取收藏失敗：" + errorMessage;
                Toast.makeText(FavoriteActivity.this, msg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * 測試寫入用方法：其他頁面（如詳情頁、盲盒頁）未來可直接呼叫 favoriteManager.addFavorite(...)
     */
    private void testAddSampleFavorite() {
        Artwork sample = new Artwork(
                "starry_night_1889",
                "The Starry Night",
                "Vincent van Gogh",
                "1889",
                ""
        );
        favoriteManager.addFavorite(sample, new FavoriteManager.ActionCallback() {
            @Override
            public void onSuccess() {
                loadFavoritesFromFirestore();
                Toast.makeText(FavoriteActivity.this,
                        isEnglish ? "Saved to favorites" : "已加入收藏",
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(String errorMessage) {
                Toast.makeText(FavoriteActivity.this,
                        (isEnglish ? "Save failed: " : "收藏失敗：") + errorMessage,
                        Toast.LENGTH_SHORT).show();
            }
        });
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

        tvEmptyFavorites.setOnClickListener(v -> testAddSampleFavorite());

        lvFavorites.setOnItemClickListener((parent, view, position, id) -> {
            Artwork selected = favoriteList.get(position);
            String msg = isEnglish
                    ? "Selected: " + selected.getTitle()
                    : "查看作品：" + selected.getTitle();
            Toast.makeText(FavoriteActivity.this, msg, Toast.LENGTH_SHORT).show();
        });
    }
}