package com.example.artdiscovery;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.artdiscovery.firebase.FavoriteManager;
import com.example.artdiscovery.model.Artwork;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 藝術家探索頁面：先列出藝術家，點選後再列出該藝術家的作品。
 * 此 Activity 與首頁的隨機盲盒流程分開，僅透過首頁按鈕進入。
 */
public class SearchActivity extends AppCompatActivity {

    private static final int COLOR_ACTIVE_FAVORITE = Color.parseColor("#E63946");
    private static final int COLOR_SAVED_GRAY = Color.parseColor("#ADB5BD");
    private static final int COLOR_TEXT_WHITE = Color.parseColor("#FFFFFF");
    private static final int COLOR_TEXT_SAVED = Color.parseColor("#495057");

    private Button btnHome, btnBackToArtists;
    private TextView tvPageTitle, tvSearchStatus;
    private ListView lvSearchResults;

    private FavoriteManager favoriteManager;

    private final List<ArtworkApi.Artist> artistList = new ArrayList<>();
    private final List<ArtworkApi.Artwork> artworkList = new ArrayList<>();
    private final List<String> displayItems = new ArrayList<>();
    private ArrayAdapter<String> listAdapter;

    // true 代表目前正在顯示藝術家清單；false 代表作品清單。
    private boolean showingArtists = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        favoriteManager = new FavoriteManager(this);

        btnHome = findViewById(R.id.btnHome);
        btnBackToArtists = findViewById(R.id.btnBackToArtists);
        tvPageTitle = findViewById(R.id.tvPageTitle);
        tvSearchStatus = findViewById(R.id.tvSearchStatus);
        lvSearchResults = findViewById(R.id.lvSearchResults);

        listAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, displayItems
        );
        lvSearchResults.setAdapter(listAdapter);

        // 右上角按鈕直接結束此頁，回到首頁 MainActivity。
        btnHome.setOnClickListener(v -> finish());
        btnBackToArtists.setOnClickListener(v -> loadArtistList());

        lvSearchResults.setOnItemClickListener((parent, view, position, id) -> {
            if (showingArtists) {
                if (position >= 0 && position < artistList.size()) {
                    loadArtistWorks(artistList.get(position));
                }
            } else if (position >= 0 && position < artworkList.size()) {
                showArtworkDetails(artworkList.get(position));
            }
        });

        loadArtistList();
    }

    /** 取得並顯示藝術家名稱清單。 */
    private void loadArtistList() {
        showingArtists = true;
        tvPageTitle.setText("藝術家探索");
        tvSearchStatus.setText("正在載入藝術家清單...");
        btnBackToArtists.setVisibility(View.GONE);
        displayItems.clear();
        artistList.clear();
        artworkList.clear();
        listAdapter.notifyDataSetChanged();

        ArtworkApi.fetchArtists(new ArtworkApi.ArtistCallback() {
            @Override
            public void onSuccess(List<ArtworkApi.Artist> results) {
                if (isFinishing()) return;
                artistList.clear();
                artistList.addAll(results);

                // 將取得的藝術家依名稱排序，方便使用者瀏覽。
                Collections.sort(artistList,
                        (first, second) -> first.title.compareToIgnoreCase(second.title));

                displayItems.clear();
                for (ArtworkApi.Artist artist : artistList) {
                    displayItems.add(artist.title);
                }
                listAdapter.notifyDataSetChanged();

                if (results.isEmpty()) {
                    tvSearchStatus.setText("目前沒有取得藝術家資料。");
                } else {
                    tvSearchStatus.setText(
                            "目前顯示前 " + artistList.size()
                                    + " 位藝術家，點選名稱探索其作品。"
                    );
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (isFinishing()) return;
                tvSearchStatus.setText("載入藝術家失敗：\n" + errorMessage);
                Toast.makeText(SearchActivity.this,
                        "無法載入藝術家清單", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** 點選藝術家後，依照藝術家名稱搜尋其作品。 */
    private void loadArtistWorks(ArtworkApi.Artist artist) {
        showingArtists = false;
        tvPageTitle.setText(artist.title + " 的作品");
        tvSearchStatus.setText("正在載入「" + artist.title + "」的作品...");
        btnBackToArtists.setVisibility(View.VISIBLE);
        displayItems.clear();
        artworkList.clear();
        listAdapter.notifyDataSetChanged();

        ArtworkApi.searchArtworksByArtistId(artist.id,
                new ArtworkApi.ListCallback() {
                    @Override
                    public void onSuccess(List<ArtworkApi.Artwork> results) {
                        if (isFinishing()) return;
                        artworkList.clear();
                        artworkList.addAll(results);
                        displayItems.clear();
                        for (ArtworkApi.Artwork artwork : results) {
                            displayItems.add(
                                    artwork.title + "\n作者：" + artwork.artistTitle
                                            + " 年代：" + artwork.dateDisplay
                            );
                        }
                        listAdapter.notifyDataSetChanged();

                        tvSearchStatus.setText(results.isEmpty()
                                ? "目前找不到這位藝術家的作品。"
                                : "找到 " + results.size()
                                + " 件作品，點選作品查看詳細資訊。");
                    }

                    @Override
                    public void onError(String errorMessage) {
                        if (isFinishing()) return;
                        tvSearchStatus.setText("載入作品失敗：\n" + errorMessage);
                    }
                });
    }

    /** 顯示作品圖片、作品描述、收藏操作與美術館官方作品頁面連結。 */
    private void showArtworkDetails(ArtworkApi.Artwork artwork) {
        tvSearchStatus.setText("正在讀取作品詳細資料...");

        ArtworkApi.fetchArtworkDetails(artwork.id,
                new ArtworkApi.DetailCallback() {
                    @Override
                    public void onSuccess(ArtworkApi.Artwork detail) {
                        if (isFinishing()) return;
                        LinearLayout content = new LinearLayout(SearchActivity.this);
                        content.setOrientation(LinearLayout.VERTICAL);
                        content.setPadding(24, 8, 24, 8);

                        // 使用 WebView 顯示作品圖片，沿用目前專案已成功的圖片呈現方式。
                        WebView artworkImage = new WebView(SearchActivity.this);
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

                        if (detail.imageId != null && !detail.imageId.isEmpty()) {
                            String imageUrl = "https://www.artic.edu/iiif/2/"
                                    + detail.imageId + "/full/843,/0/default.jpg";
                            artworkImage.loadUrl(imageUrl);
                        } else {
                            artworkImage.loadData(
                                    "<html><body><p>此作品沒有可顯示的圖片。</p></body></html>",
                                    "text/html", "UTF-8");
                        }
                        content.addView(artworkImage);

                        TextView detailsText = new TextView(SearchActivity.this);
                        detailsText.setTextSize(15);
                        detailsText.setPadding(0, dpToPx(12), 0, dpToPx(12));
                        String plainDetails = "作品名稱：" + detail.title
                                + "\n藝術家：" + detail.artistTitle
                                + "\n創作年代：" + detail.dateDisplay
                                + "\n作品類型：" + detail.artworkTypeTitle
                                + "\n創作地點：" + detail.placeOfOrigin
                                + "\n尺寸：" + detail.dimensions
                                + "\n公眾領域：" + (detail.isPublicDomain ? "是" : "否")
                                + "\n\n作品描述：\n";
                        detailsText.setText(plainDetails);
                        content.addView(detailsText);

                        TextView descriptionText = new TextView(SearchActivity.this);
                        descriptionText.setTextSize(14);
                        descriptionText.setText(Html.fromHtml(
                                detail.description == null ? "未提供作品描述" : detail.description,
                                Html.FROM_HTML_MODE_COMPACT));
                        content.addView(descriptionText);

                        ScrollView scrollView = new ScrollView(SearchActivity.this);
                        scrollView.addView(content);

                        Artwork favArtwork = Artwork.fromApiArtwork(detail);
                        Button favoriteButton = new Button(SearchActivity.this);
                        favoriteButton.setEnabled(false);
                        setFavoriteButtonStyle(favoriteButton, false);

                        if (favArtwork != null) {
                            favoriteManager.isFavorite(favArtwork.getId(), new FavoriteManager.CheckFavoriteCallback() {
                                @Override
                                public void onResult(boolean isFavorite) {
                                    if (isFinishing()) return;
                                    setFavoriteButtonStyle(favoriteButton, isFavorite);
                                }

                                @Override
                                public void onFailure(String errorMessage) {
                                    if (isFinishing()) return;
                                    setFavoriteButtonStyle(favoriteButton, false);
                                }
                            });

                            favoriteButton.setOnClickListener(v -> {
                                favoriteButton.setEnabled(false);
                                favoriteManager.addFavorite(favArtwork, new FavoriteManager.ActionCallback() {
                                    @Override
                                    public void onSuccess() {
                                        if (isFinishing()) return;
                                        setFavoriteButtonStyle(favoriteButton, true);
                                        Toast.makeText(SearchActivity.this,
                                                "已加入收藏！", Toast.LENGTH_SHORT).show();
                                    }

                                    @Override
                                    public void onFailure(String errorMessage) {
                                        if (isFinishing()) return;
                                        setFavoriteButtonStyle(favoriteButton, false);
                                        Toast.makeText(SearchActivity.this,
                                                "收藏失敗：" + errorMessage, Toast.LENGTH_SHORT).show();
                                    }
                                });
                            });
                        }

                        String artworkPage = "https://www.artic.edu/artworks/" + detail.id;
                        Button linkButton = new Button(SearchActivity.this);
                        linkButton.setText("前往美術館官方作品頁面");
                        linkButton.setOnClickListener(v -> {
                            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(artworkPage));
                            startActivity(intent);
                        });

                        LinearLayout dialogLayout = new LinearLayout(SearchActivity.this);
                        dialogLayout.setOrientation(LinearLayout.VERTICAL);
                        dialogLayout.addView(scrollView, new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(380)));
                        dialogLayout.addView(favoriteButton);
                        dialogLayout.addView(linkButton);

                        new AlertDialog.Builder(SearchActivity.this)
                                .setTitle("作品詳細資訊")
                                .setView(dialogLayout)
                                .setPositiveButton("關閉", null)
                                .setOnDismissListener(dialog -> artworkImage.destroy())
                                .show();
                        tvSearchStatus.setText("已載入作品詳細資料。");
                    }

                    @Override
                    public void onError(String errorMessage) {
                        if (isFinishing()) return;
                        tvSearchStatus.setText("讀取詳細資料失敗：" + errorMessage);
                        Toast.makeText(SearchActivity.this,
                                "無法取得作品詳細資料", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void setFavoriteButtonStyle(Button button, boolean isSaved) {
        if (isSaved) {
            button.setEnabled(false);
            button.setBackgroundTintList(ColorStateList.valueOf(COLOR_SAVED_GRAY));
            button.setTextColor(COLOR_TEXT_SAVED);
            button.setText("✓ 已收藏");
        } else {
            button.setEnabled(true);
            button.setBackgroundTintList(ColorStateList.valueOf(COLOR_ACTIVE_FAVORITE));
            button.setTextColor(COLOR_TEXT_WHITE);
            button.setText("❤️ 加入收藏");
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density + 0.5f);
    }
}