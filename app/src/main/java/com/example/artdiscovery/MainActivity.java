package com.example.artdiscovery;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.artdiscovery.firebase.FavoriteManager;
import com.example.artdiscovery.model.Artwork;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    public static final String PREF_NAME = "AppSettings";
    public static final String KEY_IS_ENGLISH = "is_english";

    private static final int COLOR_ACTIVE_FAVORITE = Color.parseColor("#E63946");
    private static final int COLOR_SAVED_GRAY = Color.parseColor("#ADB5BD");
    private static final int COLOR_TEXT_WHITE = Color.parseColor("#FFFFFF");
    private static final int COLOR_TEXT_SAVED = Color.parseColor("#495057");

    private TextView tvAppSubtitle;
    private TextView tvDailySectionTitle;
    private TextView tvDailyDate;
    private TextView tvDailyTitle;
    private TextView tvDailyArtist;
    private ImageView ivDailyArtwork;
    private WebView webDailyArtwork;
    private Button btnFavoriteDaily;
    private CardView cardDailyArtwork;

    private Button btnToggleLang;
    private Button btnOpenBlindBox;
    private Button btnSearch;
    private Button btnFavorites;
    private Button btnOpenCategory;

    private FavoriteManager favoriteManager;
    private ArtworkApi.Artwork dailyArtwork;
    private Artwork dailyModelArtwork;
    private boolean isDailySaved = false;
    private boolean isEnglish = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        favoriteManager = new FavoriteManager(this);

        initViews();
        loadLanguagePreference();
        setupDailyDate();
        updateLanguageUI();
        setupListeners();
        loadDailyArtworkFromApi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLanguagePreference();
        updateLanguageUI();
        if (dailyModelArtwork != null) {
            refreshDailyFavoriteState(dailyModelArtwork.getId());
        }
    }

    @Override
    protected void onDestroy() {
        if (webDailyArtwork != null) {
            try {
                webDailyArtwork.stopLoading();
                webDailyArtwork.destroy();
            } catch (Exception ignored) {
            }
            webDailyArtwork = null;
        }
        super.onDestroy();
    }

    private void initViews() {
        tvAppSubtitle = findViewById(R.id.tvAppSubtitle);
        tvDailySectionTitle = findViewById(R.id.tvDailySectionTitle);
        tvDailyDate = findViewById(R.id.tvDailyDate);
        tvDailyTitle = findViewById(R.id.tvDailyTitle);
        tvDailyArtist = findViewById(R.id.tvDailyArtist);
        ivDailyArtwork = findViewById(R.id.ivDailyArtwork);
        btnFavoriteDaily = findViewById(R.id.btnFavoriteDaily);
        cardDailyArtwork = findViewById(R.id.cardDailyArtwork);

        btnToggleLang = findViewById(R.id.btnToggleLang);
        btnOpenBlindBox = findViewById(R.id.btnOpenBlindBox);
        btnSearch = findViewById(R.id.btnSearch);
        btnFavorites = findViewById(R.id.btnFavorites);
        btnOpenCategory = findViewById(R.id.btnOpenCategory);

        if (ivDailyArtwork != null) {
            ivDailyArtwork.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            ivDailyArtwork.setImageResource(android.R.drawable.ic_menu_gallery);

            if (ivDailyArtwork.getParent() instanceof ViewGroup) {
                ViewGroup parentGroup = (ViewGroup) ivDailyArtwork.getParent();
                int ivIndex = parentGroup.indexOfChild(ivDailyArtwork);

                webDailyArtwork = new WebView(this);
                webDailyArtwork.setLayoutParams(new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
                WebSettings settings = webDailyArtwork.getSettings();
                settings.setJavaScriptEnabled(true);
                settings.setDomStorageEnabled(true);
                settings.setLoadWithOverviewMode(true);
                settings.setUseWideViewPort(true);
                settings.setLoadsImagesAutomatically(true);
                webDailyArtwork.setVerticalScrollBarEnabled(false);
                webDailyArtwork.setHorizontalScrollBarEnabled(false);
                webDailyArtwork.setVisibility(View.GONE);

                parentGroup.addView(webDailyArtwork, ivIndex + 1);
            }
        }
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
            btnOpenBlindBox.setText("🎁 Open Today's Blind Box");
            btnSearch.setText("🔍 Search Artists");
            btnFavorites.setText("❤️ My Favorites");
            btnOpenCategory.setText("🏷️ Categories");
        } else {
            btnToggleLang.setText("EN");
            tvAppSubtitle.setText("藝術盲盒｜探索世界各地的經典作品");
            tvDailySectionTitle.setText("每日藝術推薦");
            btnOpenBlindBox.setText("🎁 開啟今日藝術盲盒");
            btnSearch.setText("🔍 藝術家搜尋");
            btnFavorites.setText("❤️ 我的收藏");
            btnOpenCategory.setText("🏷️ 作品類型分類");
        }

        if (dailyArtwork != null) {
            tvDailyTitle.setText(dailyArtwork.title);
            tvDailyArtist.setText(dailyArtwork.artistTitle + " (" + dailyArtwork.dateDisplay + ")");
        } else {
            tvDailyTitle.setText(isEnglish ? "Loading today's pick..." : "今日推薦作品載入中...");
            tvDailyArtist.setText(isEnglish ? "Tap to view artwork details" : "點擊查看作品詳細資訊");
        }

        updateDailyFavoriteButtonUI();
    }

    private void updateDailyFavoriteButtonUI() {
        if (dailyModelArtwork == null) {
            btnFavoriteDaily.setEnabled(false);
            btnFavoriteDaily.setBackgroundTintList(ColorStateList.valueOf(COLOR_SAVED_GRAY));
            btnFavoriteDaily.setTextColor(COLOR_TEXT_SAVED);
            btnFavoriteDaily.setText(isEnglish ? "❤️ Save" : "❤️ 收藏");
            return;
        }

        if (isDailySaved) {
            btnFavoriteDaily.setEnabled(false);
            btnFavoriteDaily.setBackgroundTintList(ColorStateList.valueOf(COLOR_SAVED_GRAY));
            btnFavoriteDaily.setTextColor(COLOR_TEXT_SAVED);
            btnFavoriteDaily.setText(isEnglish ? "✓ Saved" : "✓ 已收藏");
        } else {
            btnFavoriteDaily.setEnabled(true);
            btnFavoriteDaily.setBackgroundTintList(ColorStateList.valueOf(COLOR_ACTIVE_FAVORITE));
            btnFavoriteDaily.setTextColor(COLOR_TEXT_WHITE);
            btnFavoriteDaily.setText(isEnglish ? "❤️ Save" : "❤️ 收藏");
        }
    }

    private void loadDailyArtworkFromApi() {
        dailyModelArtwork = null;
        isDailySaved = false;
        updateDailyFavoriteButtonUI();

        ArtworkApi.fetchRandomArtwork(new ArtworkApi.Callback() {
            @Override
            public void onSuccess(ArtworkApi.Artwork artwork) {
                if (isFinishing()) return;
                dailyArtwork = artwork;
                dailyModelArtwork = Artwork.fromApiArtwork(artwork);
                isDailySaved = false;
                updateLanguageUI();

                if (dailyModelArtwork != null) {
                    refreshDailyFavoriteState(dailyModelArtwork.getId());
                }

                if (webDailyArtwork != null && artwork.imageId != null && !artwork.imageId.trim().isEmpty()) {
                    ivDailyArtwork.setVisibility(View.GONE);
                    webDailyArtwork.setVisibility(View.VISIBLE);
                    String imageUrl = "https://www.artic.edu/iiif/2/"
                            + artwork.imageId.trim() + "/full/843,/0/default.jpg";
                    webDailyArtwork.loadUrl(imageUrl);
                } else {
                    if (webDailyArtwork != null) {
                        webDailyArtwork.setVisibility(View.GONE);
                    }
                    ivDailyArtwork.setVisibility(View.VISIBLE);
                    ivDailyArtwork.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (isFinishing()) return;
                tvDailyTitle.setText(isEnglish ? "Unable to load pick" : "無法載入推薦作品");
                tvDailyArtist.setText(isEnglish ? "Tap to retry" : "點擊重新載入");
                updateDailyFavoriteButtonUI();
            }
        });
    }

    private void refreshDailyFavoriteState(String artworkId) {
        if (artworkId == null || artworkId.isEmpty()) {
            return;
        }
        favoriteManager.isFavorite(artworkId, new FavoriteManager.CheckFavoriteCallback() {
            @Override
            public void onResult(boolean isFavorite) {
                if (isFinishing()) return;
                if (dailyModelArtwork != null && artworkId.equals(dailyModelArtwork.getId())) {
                    isDailySaved = isFavorite;
                    updateDailyFavoriteButtonUI();
                }
            }

            @Override
            public void onFailure(String errorMessage) {
            }
        });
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

        btnFavoriteDaily.setOnClickListener(v -> {
            if (dailyModelArtwork == null || isDailySaved) {
                return;
            }
            btnFavoriteDaily.setEnabled(false);

            favoriteManager.addFavorite(dailyModelArtwork, new FavoriteManager.ActionCallback() {
                @Override
                public void onSuccess() {
                    if (isFinishing()) return;
                    isDailySaved = true;
                    updateDailyFavoriteButtonUI();
                    Toast.makeText(
                            MainActivity.this,
                            isEnglish ? "Saved to favorites!" : "已加入收藏！",
                            Toast.LENGTH_SHORT
                    ).show();
                }

                @Override
                public void onFailure(String errorMessage) {
                    if (isFinishing()) return;
                    isDailySaved = false;
                    updateDailyFavoriteButtonUI();
                    Toast.makeText(
                            MainActivity.this,
                            (isEnglish ? "Failed: " : "收藏失敗：") + errorMessage,
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        });

        cardDailyArtwork.setOnClickListener(v -> {
            if (dailyArtwork == null) {
                loadDailyArtworkFromApi();
                return;
            }
            String url = "https://www.artic.edu/artworks/" + dailyArtwork.id;
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        });

        btnOpenBlindBox.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BlindBoxActivity.class);
            startActivity(intent);
        });

        btnSearch.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SearchActivity.class);
            startActivity(intent);
        });

        btnFavorites.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FavoriteActivity.class);
            startActivity(intent);
        });

        btnOpenCategory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CategoryActivity.class);
            startActivity(intent);
        });
    }
}