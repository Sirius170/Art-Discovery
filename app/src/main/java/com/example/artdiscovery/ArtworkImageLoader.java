package com.example.artdiscovery;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * ArtworkImageLoader
 *
 * 專門負責下載藝術作品圖片。
 *
 * 工作流程：
 * 1. 接收 API 回傳的 image_id。
 * 2. 組合成 IIIF 圖片網址。
 * 3. 從網路下載圖片。
 * 4. 將圖片轉換成 Bitmap。
 * 5. 把圖片回傳給 MainActivity 顯示。
 *
 * 將圖片下載獨立出來，可以讓 MainActivity
 * 不需要處理複雜的網路下載細節。
 */
public class ArtworkImageLoader {

    // 使用單一背景執行緒下載圖片。
    // 避免下載圖片時讓 App 畫面卡住。
    private static final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    // 將下載完成的圖片傳回 Android 主執行緒。
    private static final Handler mainHandler =
            new Handler(Looper.getMainLooper());


    /**
     * 圖片下載結果的 Callback。
     *
     * onSuccess：成功取得圖片 Bitmap。
     * onError：下載圖片時發生錯誤。
     */
    public interface ImageCallback {

        void onSuccess(Bitmap bitmap);

        void onError(String errorMessage);
    }


    /**
     * 根據 image_id 下載藝術作品圖片。
     *
     * @param imageId API 回傳的圖片識別碼
     * @param callback 回傳下載結果
     */
    public static void loadImage(
            String imageId,
            ImageCallback callback) {

        // 如果 image_id 是空的，就不需要發送網路請求。
        if (imageId == null || imageId.trim().isEmpty()) {
            callback.onError("這件作品沒有提供圖片識別碼");
            return;
        }
        // 移除識別碼前後可能存在的空白。
        String safeImageId = imageId.trim();

        // 將圖片下載工作放到背景執行緒。
        executor.execute(() -> {

            HttpURLConnection connection = null;
            InputStream inputStream = null;

            try {

                // 根據 image_id 組合 IIIF 圖片網址。
                // 843 代表圖片寬度設定為 843 像素。
                String imageUrl =
                        "https://www.artic.edu/iiif/2/"
                                + imageId
                                + "/full/843,/0/default.jpg";

                // 記錄網址，方便在 Logcat 除錯。
                android.util.Log.d(
                        "ArtworkImageLoader",
                        "圖片網址：" + imageUrl
                );

                // 建立圖片網址。
                URL url = new URL(imageUrl);

                // 建立 HTTP 連線。
                connection =
                        (HttpURLConnection) url.openConnection();

                // 設定使用 GET 方法取得圖片。
                connection.setRequestMethod("GET");

                // 設定連線逾時時間。
                connection.setConnectTimeout(10000);

                // 設定讀取圖片的逾時時間。
                connection.setReadTimeout(15000);

                // 加入請求標頭。
                connection.setRequestProperty(
                        "User-Agent",
                        "ArtDiscovery Android App"
                );

                connection.setRequestProperty(
                        "Accept",
                        "image/jpeg,image/*,*/*"
                );

                // 取得伺服器回傳的 HTTP 狀態碼。
                int responseCode = connection.getResponseCode();

                // 除錯：確認實際請求的圖片網址與伺服器回應。
                android.util.Log.d("ArtworkImageLoader", "圖片網址：" + imageUrl);

                android.util.Log.d(
                        "ArtworkImageLoader",
                        "HTTP 狀態碼：" + responseCode
                );

                // 確認圖片伺服器是否成功回傳資料。
                if (responseCode != HttpURLConnection.HTTP_OK) {

                    StringBuilder errorResponse = new StringBuilder();

                    InputStream errorStream =
                            connection.getErrorStream();

                    if (errorStream != null) {

                        BufferedReader reader = new BufferedReader(
                                new InputStreamReader(
                                        errorStream,
                                        StandardCharsets.UTF_8
                                )
                        );

                        String line;

                        while ((line = reader.readLine()) != null) {
                            errorResponse.append(line);
                        }

                        reader.close();
                    }

                    throw new Exception(
                            "HTTP 狀態碼：" + responseCode
                                    + "\n伺服器訊息："
                                    + errorResponse
                    );
                }

                // 取得圖片資料串流。
                inputStream = connection.getInputStream();

                // 將下載到的圖片資料轉換成 Bitmap。
                // Bitmap 是 Android 用來表示點陣圖片的類別。
                Bitmap bitmap =
                        BitmapFactory.decodeStream(inputStream);

                // 確認圖片是否成功轉換。
                if (bitmap == null) {
                    throw new Exception("圖片格式無法解析");
                }

                // 將圖片結果傳回主執行緒。
                // 因為 ImageView 必須在主執行緒更新。
                mainHandler.post(
                        () -> callback.onSuccess(bitmap)
                );

            } catch (Exception e) {

                // 發生錯誤時，取得錯誤訊息。
                String errorMessage = e.getMessage();

                if (errorMessage == null) {
                    errorMessage = "圖片下載失敗";
                }

                android.util.Log.e(
                        "ArtworkImageLoader",
                        "圖片下載錯誤",
                        e
                );

                final String finalErrorMessage = errorMessage;

                // 將錯誤訊息傳回主執行緒。
                mainHandler.post(
                        () -> callback.onError(finalErrorMessage)
                );

            } finally {

                // 關閉圖片資料串流。
                try {
                    if (inputStream != null) {
                        inputStream.close();
                    }
                } catch (Exception ignored) {
                    // 關閉串流失敗時，不影響其他程式流程。
                }

                // 斷開 HTTP 連線，釋放網路資源。
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }
}
