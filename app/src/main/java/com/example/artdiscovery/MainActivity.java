
package com.example.artdiscovery;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    // 宣告畫面元件
    private Button btnLoadArtwork;
    private TextView tvArtworkInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 保留原本專案的 Edge-to-Edge 畫面設定。
        WindowCompat.enableEdgeToEdge(getWindow());

        // 載入 activity_main.xml 畫面。
        setContentView(R.layout.activity_main);

        // 處理系統狀態列與導覽列的空間，
        // 避免畫面內容被系統介面遮住。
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

        // 取得 XML 中的按鈕與文字顯示元件。
        btnLoadArtwork = findViewById(R.id.btnLoadArtwork);
        tvArtworkInfo = findViewById(R.id.tvArtworkInfo);

        // 設定按鈕點擊事件。
        btnLoadArtwork.setOnClickListener(v -> {

            // 顯示載入中的訊息。
            tvArtworkInfo.setText("正在探索藝術作品，請稍候...");

            // 請求尚未完成前，暫時停用按鈕，
            // 避免使用者連續點擊造成重複請求。
            btnLoadArtwork.setEnabled(false);

            // 呼叫 ArtworkApi，取得一筆藝術作品。
            ArtworkApi.fetchOneArtwork(new ArtworkApi.Callback() {

                // API 成功回傳資料時執行。
                @Override
                public void onSuccess(ArtworkApi.Artwork artwork) {

                    // 將取得的作品資料整理成文字。
                    String result =
                            "作品編號：" + artwork.id + "\n\n" +
                                    "作品名稱：" + artwork.title + "\n\n" +
                                    "作者：" + artwork.artistTitle + "\n\n" +
                                    "創作年代：" + artwork.dateDisplay + "\n\n" +
                                    "Image ID：" + artwork.imageId + "\n\n" +
                                    "公眾領域：" +
                                    (artwork.isPublicDomain ? "是" : "否");

                    // 將作品資料顯示在畫面上。
                    tvArtworkInfo.setText(result);

                    // 請求完成後重新啟用按鈕。
                    btnLoadArtwork.setEnabled(true);
                }

                // API 請求失敗時執行。
                @Override
                public void onError(String errorMessage) {

                    // 顯示錯誤原因，方便除錯。
                    tvArtworkInfo.setText(
                            "取得作品失敗！\n\n錯誤訊息："
                                    + errorMessage
                    );

                    // 即使發生錯誤，也要重新啟用按鈕，
                    // 讓使用者可以再次嘗試。
                    btnLoadArtwork.setEnabled(true);
                }
            });
        });
    }
}
