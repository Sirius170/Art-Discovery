
package com.example.artdiscovery;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.graphics.Color;
import android.content.res.ColorStateList;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    // 宣告畫面元件
    private Button btnLoadArtwork, btnOpenSearch;
    private TextView tvArtworkInfo;
    private WebView webArtwork;

    // 暫存目前取得的作品
    private ArtworkApi.Artwork currentArtwork;

    // 儲存按鈕原本的顏色
    private ColorStateList originalButtonTint;

    // 倒數計時器
    private CountDownTimer revealTimer;

    // 紀錄圖片是否已經載入
    private boolean imageReady = false;

    // 紀錄答案是否已經揭曉
    private boolean answerRevealed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 保留原本的 Edge-to-Edge 設定
        WindowCompat.enableEdgeToEdge(getWindow());

        setContentView(R.layout.activity_main);

        // 處理系統狀態列與導覽列空間
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        // 取得畫面元件
        btnLoadArtwork = findViewById(R.id.btnLoadArtwork);
        tvArtworkInfo = findViewById(R.id.tvArtworkInfo);
        webArtwork = findViewById(R.id.webArtwork);
        btnOpenSearch = findViewById(R.id.btnOpenSearch);

        // 記錄按鈕原本的顏色
        originalButtonTint = btnLoadArtwork.getBackgroundTintList();

        // 設定 WebView
        WebSettings webSettings = webArtwork.getSettings();

        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setLoadsImagesAutomatically(true);

        webArtwork.setVerticalScrollBarEnabled(true);
        webArtwork.setHorizontalScrollBarEnabled(false);

        // 設定 WebView 頁面載入監聽
        webArtwork.setWebViewClient(new WebViewClient() {

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);

                // 確認載入的是作品圖片
                if (url != null &&
                        url.startsWith("https://www.artic.edu/iiif/2/") &&
                        currentArtwork != null) {

                    // 紀錄圖片頁面已載入
                    imageReady = true;

                    // 隱藏原本的載入提示文字
                    tvArtworkInfo.setVisibility(View.GONE);

                    // 按鈕改成揭曉答案
                    btnLoadArtwork.setText("揭曉答案");

                    // 將按鈕改成淡紫色
                    btnLoadArtwork.setBackgroundTintList(
                            ColorStateList.valueOf(
                                    Color.parseColor("#DCCBFA")
                            )
                    );

                    // 重新啟用按鈕
                    btnLoadArtwork.setEnabled(true);

                    Toast.makeText(
                            MainActivity.this,
                            "圖片載入完成！",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }
        });

        // 點擊搜尋按鈕，切換到藝術家搜尋頁面
        btnOpenSearch.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SearchActivity.class);
            startActivity(intent);
        });

        // 設定探索／揭曉共用按鈕
        btnLoadArtwork.setOnClickListener(v -> {

            // 如果作品已經載入，而且尚未揭曉
            if (currentArtwork != null &&
                    imageReady &&
                    !answerRevealed) {

                // 執行揭曉答案
                revealAnswer();

            } else {

                // 開始探索下一件作品
                loadRandomArtwork();
            }
        });
    }

    // 切換成作品探索畫面
    private void showArtworkMode() {

        // 暫時隱藏藝術家探索按鈕
        btnOpenSearch.setVisibility(View.GONE);

        // 讓探索作品按鈕延伸到整個內容區域
        ConstraintLayout.LayoutParams params =
                (ConstraintLayout.LayoutParams) btnLoadArtwork.getLayoutParams();

        params.width = 0;

        // 左右兩側都連接到父版面
        params.startToStart = ConstraintSet.PARENT_ID;
        params.endToEnd = ConstraintSet.PARENT_ID;

        // 清除原本連接藝術家探索按鈕的限制
        params.endToStart = ConstraintSet.UNSET;

        // 取消原本兩顆按鈕的間距
        params.setMarginEnd(0);

        btnLoadArtwork.setLayoutParams(params);
    }

    // 恢復首頁的兩顆並排按鈕
    private void showHomeMode() {

        // 顯示藝術家探索按鈕
        btnOpenSearch.setVisibility(View.VISIBLE);

        // 恢復探索作品按鈕原本的左右限制
        ConstraintLayout.LayoutParams params =
                (ConstraintLayout.LayoutParams) btnLoadArtwork.getLayoutParams();

        params.width = 0;

        params.startToStart = ConstraintSet.PARENT_ID;
        params.endToEnd = ConstraintSet.UNSET;
        params.endToStart = R.id.btnOpenSearch;

        // 恢復兩顆按鈕之間的間距
        params.setMarginEnd(
                (int) (6 * getResources().getDisplayMetrics().density + 0.5f)
        );

        btnLoadArtwork.setLayoutParams(params);
    }

    // 取得隨機藝術作品
    private void loadRandomArtwork() {

        // 切換成作品探索畫面
        showArtworkMode();

        // 清除上一件作品資料
        currentArtwork = null;

        // 重設狀態
        imageReady = false;
        answerRevealed = false;

        // 隱藏上一件作品資訊
        tvArtworkInfo.setVisibility(View.GONE);

        // 顯示探索中的提示文字
        tvArtworkInfo.setText("請稍候...");
        tvArtworkInfo.setVisibility(View.VISIBLE);

        // 按鈕暫時停用
        btnLoadArtwork.setEnabled(false);

        // 按鈕恢復原本文字與顏色
        btnLoadArtwork.setText("探索一件藝術作品");
        btnLoadArtwork.setBackgroundTintList(originalButtonTint);

        // 清除上一件作品圖片
        webArtwork.loadUrl("about:blank");

        // 呼叫 API 取得隨機作品
        ArtworkApi.fetchRandomArtwork(new ArtworkApi.Callback() {

            @Override
            public void onSuccess(ArtworkApi.Artwork artwork) {

                // 暫存取得的作品
                currentArtwork = artwork;

                // 確認作品是否有圖片識別碼
                if (artwork.imageId == null ||
                        artwork.imageId.isEmpty()) {

                    tvArtworkInfo.setText(
                            "這件作品沒有可用的圖片識別碼。"
                    );

                    btnLoadArtwork.setEnabled(true);

                    currentArtwork = null;

                    // 發生錯誤時恢復首頁按鈕
                    showHomeMode();

                    return;
                }

                // 組合 AIC 官方圖片網址
                String imageUrl =
                        "https://www.artic.edu/iiif/2/" +
                                artwork.imageId +
                                "/full/843,/0/default.jpg";

                // 載入作品圖片
                webArtwork.loadUrl(imageUrl);
            }

            @Override
            public void onError(String errorMessage) {

                // 顯示錯誤訊息
                tvArtworkInfo.setText(
                        "取得作品失敗！\n\n錯誤訊息：" +
                                errorMessage
                );

                tvArtworkInfo.setVisibility(View.VISIBLE);

                // 恢復按鈕
                btnLoadArtwork.setText("探索一件藝術作品");
                btnLoadArtwork.setBackgroundTintList(originalButtonTint);
                btnLoadArtwork.setEnabled(true);

                // 發生錯誤時恢復首頁按鈕
                showHomeMode();
            }
        });
    }

    // 揭曉作品答案
    private void revealAnswer() {

        if (currentArtwork == null) {
            return;
        }

        // 整理作品資訊
        String result =
                "作品編號：" + currentArtwork.id + "\n" +
                        "作品名稱：" + currentArtwork.title + "\n" +
                        "作者：" + currentArtwork.artistTitle + "\n" +
                        "創作年代：西元" +
                        currentArtwork.dateDisplay + "年\n" +
                        "公眾領域：" +
                        (currentArtwork.isPublicDomain ? "是" : "否");

        // 顯示作品資訊
        tvArtworkInfo.setText(result);
        tvArtworkInfo.setVisibility(View.VISIBLE);

        // 紀錄答案已經揭曉
        answerRevealed = true;

        // 開始五秒倒數
        btnLoadArtwork.setEnabled(false);
        btnLoadArtwork.setText("探索下一件作品(5)");

        revealTimer = new CountDownTimer(5000, 1000) {

            @Override
            public void onTick(long millisUntilFinished) {

                // 計算剩餘秒數
                int seconds = (int) Math.ceil(
                        millisUntilFinished / 1000.0
                );

                // 更新按鈕文字
                btnLoadArtwork.setText(
                        "探索下一件作品(" + seconds + ")"
                );
            }

            @Override
            public void onFinish() {

                // 清除上一件作品資料
                currentArtwork = null;

                // 重設作品狀態
                imageReady = false;
                answerRevealed = false;

                // 隱藏上一件作品資訊
                tvArtworkInfo.setVisibility(View.GONE);

                // 清除上一件作品圖片
                webArtwork.loadUrl("about:blank");

                // 恢復原本按鈕文字與顏色
                btnLoadArtwork.setText("探索一件藝術作品");
                btnLoadArtwork.setBackgroundTintList(originalButtonTint);

                // 重新啟用按鈕
                btnLoadArtwork.setEnabled(true);

                // 恢復首頁的兩顆並排按鈕
                showHomeMode();

                revealTimer = null;
            }
        };

        revealTimer.start();
    }

    // Activity 關閉時，釋放資源
    @Override
    protected void onDestroy() {

        // 停止倒數計時器
        if (revealTimer != null) {
            revealTimer.cancel();
            revealTimer = null;
        }

        if (webArtwork != null) {
            webArtwork.destroy();
        }

        super.onDestroy();
    }
}
