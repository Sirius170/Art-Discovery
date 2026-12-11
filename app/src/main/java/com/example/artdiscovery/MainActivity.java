package com.example.artdiscovery;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    // 宣告畫面元件
    private Button btnLoadArtwork;
    private TextView tvArtworkInfo;
    private WebView webArtwork;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 保留原本專案的 Edge-to-Edge 畫面設定。
        WindowCompat.enableEdgeToEdge(getWindow());

        // 載入 activity_main.xml 畫面。
        setContentView(R.layout.activity_main);

        // 處理系統狀態列與導覽列的空間。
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

        // 取得 XML 中的按鈕、文字及 WebView。
        btnLoadArtwork = findViewById(R.id.btnLoadArtwork);
        tvArtworkInfo = findViewById(R.id.tvArtworkInfo);
        webArtwork = findViewById(R.id.webArtwork);

        // 設定 WebView 的載入功能。
        WebSettings webSettings = webArtwork.getSettings();

        // 開啟 JavaScript，讓網頁能正常執行必要的網頁程式。
        webSettings.setJavaScriptEnabled(true);

        // 開啟 DOM Storage，提供網頁儲存功能。
        webSettings.setDomStorageEnabled(true);

        // 讓 WebView 依照手機螢幕寬度調整網頁顯示比例。
        webSettings.setLoadWithOverviewMode(true);

        // 開啟自動調整網頁寬度的功能。
        webSettings.setUseWideViewPort(true);

        // 設定圖片不超出 WebView 的顯示範圍。
        webSettings.setLoadsImagesAutomatically(true);

        // 允許上下滑動
        webArtwork.setVerticalScrollBarEnabled(true);
        webArtwork.setHorizontalScrollBarEnabled(false);
        

        // 讓網頁留在目前的 WebView 中開啟。
        webArtwork.setWebViewClient(new WebViewClient() {

            // 網頁載入完成時執行。
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);

                // 確認目前載入的是作品圖片，而不是清空畫面的 about:blank。
                if (url != null && url.startsWith("https://www.artic.edu/iiif/2/")) {

                    // 顯示圖片載入完成的 Toast 訊息。
                    Toast.makeText(
                            MainActivity.this,
                            "圖片載入完成！",
                            Toast.LENGTH_SHORT
                    ).show();

                    // 重新啟用按鈕。
                    btnLoadArtwork.setEnabled(true);
                }
            }
        });

        // 設定按鈕點擊事件。
        btnLoadArtwork.setOnClickListener(v -> {

            // 顯示載入中的訊息。
            tvArtworkInfo.setText("正在探索藝術作品，請稍候...");

            // 請求尚未完成前，暫時停用按鈕。
            btnLoadArtwork.setEnabled(false);

            // 清除上一件作品的圖片。
            webArtwork.loadUrl("about:blank");

            // 呼叫 ArtworkApi，取得一筆藝術作品。
            ArtworkApi.fetchRandomArtwork(new ArtworkApi.Callback() {

                // API 成功回傳資料時執行。
                @Override
                public void onSuccess(ArtworkApi.Artwork artwork) {

                    // 將取得的作品資料整理成文字。
                    String result =
                            "作品編號：" + artwork.id + "\n" +
                                    "作品名稱：" + artwork.title + "\n" +
                                    "作者：" + artwork.artistTitle + "\n" +
                                    "創作年代：西元" + artwork.dateDisplay + "年\n" +
                                    "公眾領域：" +
                                    (artwork.isPublicDomain ? "是" : "否");

                    // 將作品資料顯示在畫面上。
                    tvArtworkInfo.setText(result);

                    // 確認這件作品是否有圖片識別碼。
                    if (artwork.imageId == null ||
                            artwork.imageId.isEmpty()) {

                        tvArtworkInfo.append(
                                "\n\n這件作品沒有可用的圖片識別碼。"
                        );

                        btnLoadArtwork.setEnabled(true);
                        return;
                    }

                    // 根據 image_id 組合 AIC 官方圖片網址。
                    String imageUrl =
                            "https://www.artic.edu/iiif/2/" +
                                    artwork.imageId +
                                    "/full/843,/0/default.jpg";

//                    // 顯示圖片載入中的 Toast 訊息。
//                    Toast.makeText(
//                            MainActivity.this,
//                            "正在載入作品圖片...",
//                            Toast.LENGTH_SHORT
//                    ).show();


                    // 使用 WebView 載入圖片網址。
                    webArtwork.loadUrl(imageUrl);
                }

                // API 請求失敗時執行。
                @Override
                public void onError(String errorMessage) {

                    // 顯示錯誤原因，方便除錯。
                    tvArtworkInfo.setText(
                            "取得作品失敗！\n\n錯誤訊息：" +
                                    errorMessage
                    );

                    // 發生錯誤時重新啟用按鈕。
                    btnLoadArtwork.setEnabled(true);
                }
            });
        });
    }


    // Activity 關閉時，釋放 WebView 資源。
    @Override
    protected void onDestroy() {
        if (webArtwork != null) {
            webArtwork.destroy();
        }

        super.onDestroy();
    }
}