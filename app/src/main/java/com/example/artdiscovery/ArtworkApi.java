package com.example.artdiscovery;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * ArtworkApi
 *
 * 專門負責與 Art Institute of Chicago API 溝通。
 *
 * 目前功能：
 * 1. 向 API 發送請求。
 * 2. 取得一筆公眾領域藝術作品。
 * 3. 將 JSON 資料解析成 Artwork 物件。
 * 4. 將結果回傳給 MainActivity。
 *
 * 將 API 程式獨立出來，可以避免 MainActivity
 * 同時負責畫面和網路連線，讓後續維護更容易。
 */
public class ArtworkApi {

    // API 網址：
    // 搜尋條件為 is_public_domain = true
    // limit = 20，代表一次取得 20 筆資料
    // fields 用來指定我們需要的欄位
    private static final String API_URL =
            "https://api.artic.edu/api/v1/artworks/search"
                    + "?query%5Bterm%5D%5Bis_public_domain%5D=true"
                    + "&limit=20"
                    + "&fields=id,title,artist_title,date_display,image_id,is_public_domain";

    // 建立背景執行緒，負責處理網路請求。
    // 網路請求不能直接在主執行緒執行，否則可能造成畫面卡住。
    private static final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    // Handler 用來將背景執行緒取得的結果，
    // 傳回 Android 的主執行緒，更新畫面。
    private static final Handler mainHandler =
            new Handler(Looper.getMainLooper());


    /**
     * Artwork 類別：
     * 用來保存一筆藝術作品的基本資料。
     *
     * 每個變數都對應 API 回傳的 JSON 欄位。
     */
    public static class Artwork {

        public int id;
        public String title;
        public String artistTitle;
        public String dateDisplay;
        public String imageId;
        public boolean isPublicDomain;

        // 建構子：建立作品物件時，將取得的資料存進去。
        public Artwork(int id, String title, String artistTitle,
                       String dateDisplay, String imageId,
                       boolean isPublicDomain) {

            this.id = id;
            this.title = title;
            this.artistTitle = artistTitle;
            this.dateDisplay = dateDisplay;
            this.imageId = imageId;
            this.isPublicDomain = isPublicDomain;
        }
    }


    /**
     * Callback 介面：
     * 用來通知 MainActivity API 請求的結果。
     *
     * onSuccess：成功取得作品資料。
     * onError：請求或解析過程發生錯誤。
     */
    public interface Callback {
        void onSuccess(Artwork artwork);
        void onError(String errorMessage);
    }


    /**
     * 取得一筆公眾領域藝術作品。
     *
     * @param callback 用來接收成功或失敗的結果
     */
    public static void fetchRandomArtwork(Callback callback) {

        // 將網路工作交給背景執行緒處理。
        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                // 將 API 網址轉換成 URL 物件。
                URL url = new URL(API_URL);

                // 建立 HTTP 連線。
                connection = (HttpURLConnection) url.openConnection();

                // 設定請求方式為 GET。
                connection.setRequestMethod("GET");

                // 設定連線逾時時間為 10 秒。
                connection.setConnectTimeout(10000);

                // 設定讀取資料逾時時間為 10 秒。
                connection.setReadTimeout(10000);

                // 告訴伺服器希望接收 JSON 格式資料。
                connection.setRequestProperty(
                        "Accept", "application/json"
                );

                // 依照美術館 API 文件的建議，標示應用程式名稱。
                connection.setRequestProperty(
                        "AIC-User-Agent", "ArtDiscovery Android App"
                );

                // 發送請求，並取得伺服器回傳的 HTTP 狀態碼。
                int responseCode = connection.getResponseCode();

                // HTTP 200 代表請求成功。
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    throw new IOException(
                            "伺服器回應錯誤，HTTP 狀態碼：" + responseCode
                    );
                }

                // 取得伺服器回傳的資料串流。
                InputStream inputStream = connection.getInputStream();

                // 使用 BufferedReader 逐行讀取 JSON 文字。
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                inputStream, StandardCharsets.UTF_8
                        )
                );

                StringBuilder response = new StringBuilder();
                String line;

                // 將每一行資料串接起來，組成完整 JSON 字串。
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                // 關閉資料讀取串流。
                reader.close();

                // 將 JSON 字串轉換成 JSONObject。
                JSONObject jsonObject =
                        new JSONObject(response.toString());

                // 取得 API 回傳的作品資料放在 data 陣列中。
                JSONArray dataArray = jsonObject.getJSONArray("data");

                // 建立作品清單，用來保存符合條件的作品。
                List<Artwork> artworkList = new ArrayList<>();

                // 逐一檢查 API 回傳的作品。
                for (int i = 0; i < dataArray.length(); i++) {

                    JSONObject artworkJson =
                            dataArray.getJSONObject(i);

                    // 取得圖片識別碼。
                    String imageId = getJsonString(
                            artworkJson, "image_id", ""
                    );

                    // 沒有圖片識別碼的作品先跳過。
                    if (imageId.isEmpty()) {
                        continue;
                    }

                    // 取得作品編號。
                    int id = artworkJson.getInt("id");

                    // 取得作品名稱。
                    String title = getJsonString(
                            artworkJson, "title", "未提供作品名稱"
                    );

                    // 取得作者。
                    String artistTitle = getJsonString(
                            artworkJson, "artist_title", "未知作者"
                    );

                    // 取得創作年代。
                    String dateDisplay = getJsonString(
                            artworkJson, "date_display", "未提供年代"
                    );

                    // 取得是否為公眾領域作品。
                    boolean isPublicDomain =
                            artworkJson.optBoolean(
                                    "is_public_domain", false
                            );

                    // 將資料整理成 Artwork 物件。
                    Artwork artwork = new Artwork(
                            id,
                            title,
                            artistTitle,
                            dateDisplay,
                            imageId,
                            isPublicDomain
                    );

                    // 將作品加入清單。
                    artworkList.add(artwork);
                }

                // 確認是否有任何符合條件的作品。
                if (artworkList.isEmpty()) {
                    throw new IOException(
                            "目前沒有取得具有圖片的作品"
                    );
                }

                // 建立 Random 物件，用來產生隨機數字。
                Random random = new Random();

                // 隨機產生作品清單中的索引值。
                int randomIndex = random.nextInt(artworkList.size());

                // 根據隨機索引值，取得一件作品。
                Artwork selectedArtwork = artworkList.get(randomIndex);

                // 除錯：確認這次隨機抽到的作品。
                android.util.Log.d(
                        "ArtworkApi",
                        "隨機抽到作品：" + selectedArtwork.title
                                + "，作品編號：" + selectedArtwork.id
                );

                // 將結果傳回主執行緒。
                mainHandler.post(
                        () -> callback.onSuccess(selectedArtwork)
                );

            } catch (Exception e) {

                // 如果連線或 JSON 解析失敗，取得錯誤訊息。
                String errorMessage = e.getMessage();

                if (errorMessage == null) {
                    errorMessage = "發生未知錯誤";
                }

                final String finalErrorMessage = errorMessage;

                // 將錯誤訊息傳回 MainActivity。
                mainHandler.post(
                        () -> callback.onError(finalErrorMessage)
                );

            } finally {

                // 不論成功或失敗，都要關閉連線，
                // 避免長時間占用網路資源。
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }


    /**
     * 安全取得 JSON 字串的方法。
     *
     * 有些作品可能沒有作者或年代資料，
     * 因此不能直接假設每個欄位一定有內容。
     *
     * 如果欄位不存在或值為 null，就回傳預設文字。
     */
    private static String getJsonString(
            JSONObject jsonObject,
            String key,
            String defaultValue) {

        if (jsonObject.isNull(key)) {
            return defaultValue;
        }

        return jsonObject.optString(key, defaultValue);
    }
}
