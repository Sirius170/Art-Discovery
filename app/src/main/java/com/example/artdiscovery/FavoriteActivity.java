package com.example.artdiscovery;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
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
    private boolean isLoadingFavorites = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite);

        initFavoriteManager();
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

    private void initFavoriteManager() {
        try {
            favoriteManager = new FavoriteManager(this);
        } catch (Exception e) {
            favoriteManager = null;
            Toast.makeText(
                    this,
                    isEnglish ? "Favorites service unavailable" : "收藏服務初始化失敗",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void loadLanguagePreference() {
        try {
            SharedPreferences prefs = getSharedPreferences(MainActivity.PREF_NAME, MODE_PRIVATE);
            isEnglish = prefs.getBoolean(MainActivity.KEY_IS_ENGLISH, false);
        } catch (Exception e) {
            isEnglish = false;
        }
    }

    private void initViews() {
        btnBackHome = findViewById(R.id.btnBackHome);
        tvFavoriteTitle = findViewById(R.id.tvFavoriteTitle);
        tvFavoriteCount = findViewById(R.id.tvFavoriteCount);
        lvFavorites = findViewById(R.id.lvFavorites);
        tvEmptyFavorites = findViewById(R.id.tvEmptyFavorites);
    }

    private void setupAdapter() {
        adapter = new ArtAdapter(this, favoriteList, true, this::handleRemoveFavorite);
        if (lvFavorites != null) {
            lvFavorites.setAdapter(adapter);
        }
    }

    private void handleRemoveFavorite(Artwork artwork, int position) {
        if (artwork == null || favoriteManager == null || isFinishing() || isDestroyed()) {
            return;
        }

        String artworkId = artwork.getId();
        favoriteManager.removeFavorite(artworkId, new FavoriteManager.ActionCallback() {
            @Override
            public void onSuccess() {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (position >= 0 && position < favoriteList.size()
                        && favoriteList.get(position) == artwork) {
                    favoriteList.remove(position);
                } else {
                    for (int i = favoriteList.size() - 1; i >= 0; i--) {
                        Artwork current = favoriteList.get(i);
                        if (current != null && artworkId != null && artworkId.equals(current.getId())) {
                            favoriteList.remove(i);
                            break;
                        }
                    }
                }
                adapter.notifyDataSetChanged();
                updateFavoriteCount();
                updateEmptyState();

                String title = artwork.getTitle() != null ? artwork.getTitle() : "";
                String msg = isEnglish ? "Removed: " + title : "已移除收藏：" + title;
                Toast.makeText(FavoriteActivity.this, msg, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(String errorMessage) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                String msg = isEnglish
                        ? "Failed to remove: " + (errorMessage != null ? errorMessage : "")
                        : "移除失敗：" + (errorMessage != null ? errorMessage : "");
                Toast.makeText(FavoriteActivity.this, msg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadFavoritesFromFirestore() {
        if (favoriteManager == null || isLoadingFavorites) {
            updateFavoriteCount();
            updateEmptyState();
            return;
        }

        isLoadingFavorites = true;
        favoriteManager.getFavorites(new FavoriteManager.LoadFavoritesCallback() {
            @Override
            public void onSuccess(List<Artwork> artworks) {
                isLoadingFavorites = false;
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                favoriteList.clear();
                if (artworks != null) {
                    for (Artwork item : artworks) {
                        if (item != null) {
                            favoriteList.add(item);
                        }
                    }
                }
                adapter.notifyDataSetChanged();
                updateFavoriteCount();
                updateEmptyState();
            }

            @Override
            public void onFailure(String errorMessage) {
                isLoadingFavorites = false;
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                updateFavoriteCount();
                updateEmptyState();
                String msg = isEnglish
                        ? "Failed to load favorites: " + (errorMessage != null ? errorMessage : "")
                        : "讀取收藏失敗：" + (errorMessage != null ? errorMessage : "");
                Toast.makeText(FavoriteActivity.this, msg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showArtworkDetails(Artwork selected) {
        if (selected == null || isFinishing() || isDestroyed()) {
            return;
        }

        String idStr = selected.getId() != null ? selected.getId().trim() : "";
        int parsedId = -1;
        try {
            parsedId = Integer.parseInt(idStr);
        } catch (NumberFormatException ignored) {
        }

        if (parsedId <= 0) {
            openDetailDialog(selected, null);
            return;
        }

        ArtworkApi.fetchArtworkDetails(parsedId, new ArtworkApi.DetailCallback() {
            @Override
            public void onSuccess(ArtworkApi.Artwork detail) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                openDetailDialog(selected, detail);
            }

            @Override
            public void onError(String errorMessage) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                openDetailDialog(selected, null);
            }
        });
    }

    private void openDetailDialog(Artwork selected, ArtworkApi.Artwork detail) {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dpToPx(16), dpToPx(8), dpToPx(16), dpToPx(8));

        WebView artworkImage = null;
        String imageId = "";
        if (detail != null && detail.imageId != null && !detail.imageId.trim().isEmpty()) {
            imageId = detail.imageId.trim();
        } else if (selected != null) {
            imageId = selected.extractImageId();
        }

        if (imageId != null && !imageId.isEmpty()) {
            try {
                artworkImage = new WebView(this);
                artworkImage.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(210)));
                WebSettings settings = artworkImage.getSettings();
                settings.setJavaScriptEnabled(true);
                settings.setDomStorageEnabled(true);
                settings.setLoadWithOverviewMode(true);
                settings.setUseWideViewPort(true);
                settings.setLoadsImagesAutomatically(true);
                artworkImage.setVerticalScrollBarEnabled(false);
                artworkImage.setHorizontalScrollBarEnabled(false);

                String imageUrl = "https://www.artic.edu/iiif/2/"
                        + imageId + "/full/843,/0/default.jpg";
                artworkImage.loadUrl(imageUrl);
                content.addView(artworkImage);
            } catch (Exception ignored) {
                artworkImage = null;
            }
        }

        String title = (detail != null && detail.title != null && !detail.title.isEmpty())
                ? detail.title : (selected.getTitle() != null ? selected.getTitle() : "");
        String artist = (detail != null && detail.artistTitle != null && !detail.artistTitle.isEmpty())
                ? detail.artistTitle : (selected.getArtist() != null ? selected.getArtist() : "");
        String date = (detail != null && detail.dateDisplay != null && !detail.dateDisplay.isEmpty())
                ? detail.dateDisplay : (selected.getDateDisplay() != null ? selected.getDateDisplay() : "");

        StringBuilder infoBuilder = new StringBuilder();
        infoBuilder.append(isEnglish ? "Title: " : "作品名稱：").append(title);
        infoBuilder.append(isEnglish ? "\nArtist: " : "\n藝術家：").append(artist);
        infoBuilder.append(isEnglish ? "\nDate: " : "\n創作年代：").append(date);

        if (detail != null) {
            infoBuilder.append(isEnglish ? "\nType: " : "\n作品類型：").append(detail.artworkTypeTitle);
            infoBuilder.append(isEnglish ? "\nOrigin: " : "\n創作地點：").append(detail.placeOfOrigin);
            infoBuilder.append(isEnglish ? "\nDimensions: " : "\n尺寸：").append(detail.dimensions);
            infoBuilder.append(isEnglish ? "\nPublic Domain: " : "\n公眾領域：")
                    .append(detail.isPublicDomain
                            ? (isEnglish ? "Yes" : "是")
                            : (isEnglish ? "No" : "否"));
            infoBuilder.append(isEnglish ? "\n\nDescription:\n" : "\n\n作品描述：\n");
        }

        TextView detailsText = new TextView(this);
        detailsText.setTextSize(15);
        detailsText.setPadding(0, dpToPx(12), 0, dpToPx(8));
        detailsText.setText(infoBuilder.toString());
        content.addView(detailsText);

        if (detail != null) {
            TextView descriptionText = new TextView(this);
            descriptionText.setTextSize(14);
            descriptionText.setText(Html.fromHtml(
                    detail.description == null
                            ? (isEnglish ? "No description provided" : "未提供作品描述")
                            : detail.description,
                    Html.FROM_HTML_MODE_COMPACT));
            content.addView(descriptionText);
        }

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(content);

        String rawId = detail != null
                ? String.valueOf(detail.id)
                : (selected.getId() != null ? selected.getId().trim() : "");
        String numericId = rawId.replaceAll("\\D+", "");

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(isEnglish ? "Artwork Details" : "作品詳細資訊")
                .setView(scrollView)
                .setNegativeButton(isEnglish ? "Close" : "關閉", null);

        if (!numericId.isEmpty()) {
            String artworkPage = "https://www.artic.edu/artworks/" + numericId;
            builder.setPositiveButton(
                    isEnglish ? "Official Website" : "前往網站",
                    (dialog, which) -> {
                        try {
                            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(artworkPage));
                            startActivity(intent);
                        } catch (Exception e) {
                            Toast.makeText(FavoriteActivity.this, artworkPage, Toast.LENGTH_SHORT).show();
                        }
                    }
            );
        }

        final WebView dialogWebView = artworkImage;
        builder.setOnDismissListener(dialog -> {
            if (dialogWebView != null) {
                try {
                    dialogWebView.stopLoading();
                    dialogWebView.destroy();
                } catch (Exception ignored) {
                }
            }
        });

        builder.show();
    }

    private void updateLanguageUI() {
        if (isEnglish) {
            if (btnBackHome != null) btnBackHome.setText("← Back");
            if (tvFavoriteTitle != null) tvFavoriteTitle.setText("My Favorites");
            if (tvEmptyFavorites != null) {
                tvEmptyFavorites.setText("No favorites yet.\nOpen a blind box or search to explore!");
            }
        } else {
            if (btnBackHome != null) btnBackHome.setText("← 返回");
            if (tvFavoriteTitle != null) tvFavoriteTitle.setText("我的收藏");
            if (tvEmptyFavorites != null) {
                tvEmptyFavorites.setText("目前還沒有收藏的作品\n快去開啟盲盒或搜尋探索吧！");
            }
        }
        updateFavoriteCount();
    }

    private void updateFavoriteCount() {
        if (tvFavoriteCount == null) {
            return;
        }
        int count = favoriteList.size();
        if (isEnglish) {
            tvFavoriteCount.setText(String.format(Locale.getDefault(), "%d items", count));
        } else {
            tvFavoriteCount.setText(String.format(Locale.getDefault(), "%d 件", count));
        }
    }

    private void updateEmptyState() {
        boolean isEmpty = favoriteList.isEmpty();
        if (lvFavorites != null) {
            lvFavorites.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }
        if (tvEmptyFavorites != null) {
            tvEmptyFavorites.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        }
    }

    private void setupListeners() {
        if (btnBackHome != null) {
            btnBackHome.setOnClickListener(v -> finish());
        }

        if (lvFavorites != null) {
            lvFavorites.setOnItemClickListener((parent, view, position, id) -> {
                if (position >= 0 && position < favoriteList.size()) {
                    showArtworkDetails(favoriteList.get(position));
                }
            });
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density + 0.5f);
    }
}