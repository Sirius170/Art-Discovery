
package com.example.artdiscovery;

import android.content.Intent;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 作品類型分類頁面：
 * 先顯示作品類型，點選後顯示該類型的作品。
 */
public class CategoryActivity extends AppCompatActivity {

    private Button btnHome, btnBackToCategories;
    private TextView tvPageTitle, tvCategoryStatus;
    private ListView lvCategoryResults;

    private final List<ArtworkApi.ArtworkType> typeList =
            new ArrayList<>();

    private final List<ArtworkApi.Artwork> artworkList =
            new ArrayList<>();

    private final List<String> displayItems =
            new ArrayList<>();

    private ArrayAdapter<String> listAdapter;

    // true：目前顯示作品類型
    // false：目前顯示作品清單
    private boolean showingTypes = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        btnHome = findViewById(R.id.btnCategoryHome);
        btnBackToCategories = findViewById(R.id.btnBackToCategories);
        tvPageTitle = findViewById(R.id.tvCategoryTitle);
        tvCategoryStatus = findViewById(R.id.tvCategoryStatus);
        lvCategoryResults = findViewById(R.id.lvCategoryResults);

        listAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                displayItems
        );

        lvCategoryResults.setAdapter(listAdapter);

        btnHome.setOnClickListener(v -> finish());

        btnBackToCategories.setOnClickListener(
                v -> loadArtworkTypes()
        );

        lvCategoryResults.setOnItemClickListener(
                (parent, view, position, id) -> {

                    if (showingTypes) {

                        if (position >= 0 && position < typeList.size()) {
                            loadTypeArtworks(typeList.get(position));
                        }

                    } else {

                        if (position >= 0 && position < artworkList.size()) {
                            showArtworkDetails(artworkList.get(position));
                        }
                    }
                }
        );

        loadArtworkTypes();
    }

    /**
     * 取得並顯示作品類型。
     */
    private void loadArtworkTypes() {

        showingTypes = true;

        tvPageTitle.setText("作品類型分類");
        tvCategoryStatus.setText("正在載入作品類型...");

        btnBackToCategories.setVisibility(View.GONE);

        displayItems.clear();
        typeList.clear();
        artworkList.clear();

        listAdapter.notifyDataSetChanged();

        ArtworkApi.fetchArtworkTypes(
                new ArtworkApi.ArtworkTypeCallback() {

                    @Override
                    public void onSuccess(
                            List<ArtworkApi.ArtworkType> results) {

                        if (isFinishing()) return;

                        typeList.clear();
                        typeList.addAll(results);

                        // 依照類型名稱排序
                        Collections.sort(
                                typeList,
                                (first, second) ->
                                        first.title.compareToIgnoreCase(second.title)
                        );

                        displayItems.clear();

                        for (ArtworkApi.ArtworkType type : typeList) {
                            displayItems.add(getDisplayTypeName(type.title));
                        }

                        listAdapter.notifyDataSetChanged();

                        if (results.isEmpty()) {
                            tvCategoryStatus.setText(
                                    "目前沒有取得作品類型資料。"
                            );
                        } else {
                            tvCategoryStatus.setText(
                                    "目前共有 " + typeList.size()
                                            + " 種作品類型，點選類型查看作品。"
                            );
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {

                        if (isFinishing()) return;

                        tvCategoryStatus.setText(
                                "載入作品類型失敗：\n" + errorMessage
                        );

                        Toast.makeText(
                                CategoryActivity.this,
                                "無法載入作品類型",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    /**
     * 將常見的 API 英文類型名稱轉成中文。
     * 其他類型則保留 API 原始名稱。
     */
    private String getDisplayTypeName(String typeName) {

        switch (typeName) {
            case "Painting":
                return "繪畫（Painting）";

            case "Sculpture":
                return "雕塑（Sculpture）";

            case "Photograph":
                return "攝影作品（Photograph）";

            case "Print":
                return "版畫（Print）";

            case "Drawing":
                return "素描／繪圖（Drawing）";

            case "Book":
                return "書籍（Book）";

            default:
                return typeName;
        }
    }

    /**
     * 點選作品類型後，取得該類型的作品。
     */
    private void loadTypeArtworks(ArtworkApi.ArtworkType type) {

        showingTypes = false;

        tvPageTitle.setText(getDisplayTypeName(type.title));
        tvCategoryStatus.setText("正在載入作品...");

        btnBackToCategories.setVisibility(View.VISIBLE);

        displayItems.clear();
        artworkList.clear();

        listAdapter.notifyDataSetChanged();

        ArtworkApi.searchArtworksByTypeId(
                type.id,
                new ArtworkApi.ListCallback() {

                    @Override
                    public void onSuccess(
                            List<ArtworkApi.Artwork> results) {

                        if (isFinishing()) return;

                        artworkList.clear();
                        artworkList.addAll(results);

                        displayItems.clear();

                        for (ArtworkApi.Artwork artwork : results) {

                            displayItems.add(
                                    artwork.title
                                            + "\n作者：" + artwork.artistTitle
                                            + "\n年代：" + artwork.dateDisplay
                            );
                        }

                        listAdapter.notifyDataSetChanged();

                        if (results.isEmpty()) {
                            tvCategoryStatus.setText(
                                    "目前找不到此類型的作品。"
                            );
                        } else {
                            tvCategoryStatus.setText(
                                    "找到 " + results.size()
                                            + " 件作品，點選作品查看詳細資訊。"
                            );
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {

                        if (isFinishing()) return;

                        tvCategoryStatus.setText(
                                "載入作品失敗：\n" + errorMessage
                        );
                    }
                }
        );
    }

    /**
     * 顯示作品圖片、詳細資料、作品描述
     * 與美術館官方作品頁面連結。
     */
    private void showArtworkDetails(ArtworkApi.Artwork artwork) {

        tvCategoryStatus.setText("正在讀取作品詳細資料...");

        ArtworkApi.fetchArtworkDetails(
                artwork.id,
                new ArtworkApi.DetailCallback() {

                    @Override
                    public void onSuccess(ArtworkApi.Artwork detail) {

                        if (isFinishing()) return;

                        // 建立垂直排列的內容區域
                        LinearLayout content = new LinearLayout(
                                CategoryActivity.this
                        );

                        content.setOrientation(LinearLayout.VERTICAL);
                        content.setPadding(
                                dpToPx(16), dpToPx(8),
                                dpToPx(16), dpToPx(8)
                        );

                        // 建立 WebView 顯示作品圖片
                        WebView artworkImage = new WebView(
                                CategoryActivity.this
                        );

                        artworkImage.setLayoutParams(
                                new LinearLayout.LayoutParams(
                                        LinearLayout.LayoutParams.MATCH_PARENT,
                                        dpToPx(210)
                                )
                        );

                        WebSettings settings = artworkImage.getSettings();
                        settings.setJavaScriptEnabled(true);
                        settings.setDomStorageEnabled(true);
                        settings.setLoadWithOverviewMode(true);
                        settings.setUseWideViewPort(true);
                        settings.setLoadsImagesAutomatically(true);

                        artworkImage.setVerticalScrollBarEnabled(false);
                        artworkImage.setHorizontalScrollBarEnabled(false);

                        // 判斷作品是否有圖片
                        if (detail.imageId != null
                                && !detail.imageId.isEmpty()) {

                            String imageUrl =
                                    "https://www.artic.edu/iiif/2/"
                                            + detail.imageId
                                            + "/full/843,/0/default.jpg";

                            artworkImage.loadUrl(imageUrl);

                        } else {

                            artworkImage.loadData(
                                    "<html><body><p>"
                                            + "此作品沒有可顯示的圖片。"
                                            + "</p></body></html>",
                                    "text/html",
                                    "UTF-8"
                            );
                        }

                        content.addView(artworkImage);

                        // 建立作品基本資料
                        TextView detailsText = new TextView(
                                CategoryActivity.this
                        );

                        detailsText.setTextSize(15);
                        detailsText.setPadding(
                                0, dpToPx(12), 0, dpToPx(12)
                        );

                        String plainDetails =
                                "作品名稱：" + detail.title
                                        + "\n藝術家：" + detail.artistTitle
                                        + "\n創作年代：" + detail.dateDisplay
                                        + "\n作品類型：" + detail.artworkTypeTitle
                                        + "\n創作地點：" + detail.placeOfOrigin
                                        + "\n尺寸：" + detail.dimensions
                                        + "\n公眾領域："
                                        + (detail.isPublicDomain ? "是" : "否")
                                        + "\n\n作品描述：\n";

                        detailsText.setText(plainDetails);
                        content.addView(detailsText);

                        // 顯示作品描述
                        TextView descriptionText = new TextView(
                                CategoryActivity.this
                        );

                        descriptionText.setTextSize(14);

                        descriptionText.setText(
                                Html.fromHtml(
                                        detail.description == null
                                                ? "未提供作品描述"
                                                : detail.description,
                                        Html.FROM_HTML_MODE_COMPACT
                                )
                        );

                        content.addView(descriptionText);

                        // 加入 ScrollView，讓詳細資料可以上下滑動
                        ScrollView scrollView = new ScrollView(
                                CategoryActivity.this
                        );

                        scrollView.addView(content);

                        // 建立美術館官方作品頁面網址
                        String artworkPage =
                                "https://www.artic.edu/artworks/"
                                        + detail.id;

                        // 建立前往官方頁面的按鈕
                        Button linkButton = new Button(
                                CategoryActivity.this
                        );

                        linkButton.setText("前往美術館官方作品頁面");

                        linkButton.setOnClickListener(v -> {

                            Intent intent = new Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse(artworkPage)
                            );

                            startActivity(intent);
                        });

                        // 將詳細資料與官方連結放入對話框
                        LinearLayout dialogLayout = new LinearLayout(
                                CategoryActivity.this
                        );

                        dialogLayout.setOrientation(
                                LinearLayout.VERTICAL
                        );

                        dialogLayout.addView(
                                scrollView,
                                new LinearLayout.LayoutParams(
                                        LinearLayout.LayoutParams.MATCH_PARENT,
                                        dpToPx(430)
                                )
                        );

                        dialogLayout.addView(linkButton);

                        new AlertDialog.Builder(CategoryActivity.this)
                                .setTitle("作品詳細資訊")
                                .setView(dialogLayout)
                                .setPositiveButton("關閉", null)
                                .setOnDismissListener(
                                        dialog -> artworkImage.destroy()
                                )
                                .show();

                        tvCategoryStatus.setText(
                                "已載入作品詳細資料。"
                        );
                    }

                    @Override
                    public void onError(String errorMessage) {

                        if (isFinishing()) return;

                        tvCategoryStatus.setText(
                                "讀取詳細資料失敗：" + errorMessage
                        );

                        Toast.makeText(
                                CategoryActivity.this,
                                "無法取得作品詳細資料",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    /**
     * 將 dp 轉換成手機實際使用的 px。
     */
    private int dpToPx(int dp) {

        return (int) (
                dp * getResources().getDisplayMetrics().density + 0.5f
        );
    }
}
