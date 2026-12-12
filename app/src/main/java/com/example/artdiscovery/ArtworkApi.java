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
import java.net.URLEncoder;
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

    // API 的共同網址，之後搜尋和取得詳細資料都會使用。
    private static final String BASE_URL =
            "https://api.artic.edu/api/v1";

    //  隨機盲盒使用的 API 網址。
    // 一次取得 20 筆作品，再由 App 隨機挑選一筆。
    //
    // 搜尋條件為 is_public_domain = true
    // limit = 20，代表一次取得 20 筆資料
    // fields 用來指定我們需要的欄位
    private static final String RANDOM_API_URL  =
            BASE_URL + "/artworks/search"
                    + "?query%5Bterm%5D%5Bis_public_domain%5D=true"
                    + "&limit=20"
                    + "&fields=id,title,artist_title,date_display,image_id,is_public_domain";

    // 保留原本的 API_URL 名稱，避免舊程式碼引用時發生錯誤。
    private static final String API_URL = RANDOM_API_URL;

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

        // 以下欄位主要提供作品詳細資訊使用。
        public String artworkTypeTitle;
        public String description;
        public String dimensions;
        public String placeOfOrigin;
        public String artistDisplay;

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

            // 先給予預設值，避免欄位為 null 時畫面顯示 null。
            this.artworkTypeTitle = "未提供";
            this.description = "未提供";
            this.dimensions = "未提供";
            this.placeOfOrigin = "未提供";
            this.artistDisplay = "未提供";
        }
    }

    /**
     * Artist 類別：保存藝術家清單所需的 ID 與名稱。
     */
    public static class Artist {
        public int id;
        public String title;

        public Artist(int id, String title) {
            this.id = id;
            this.title = title;
        }
    }

    /** 回傳藝術家清單的 Callback。 */
    public interface ArtistCallback {
        void onSuccess(List<Artist> artists);
        void onError(String errorMessage);
    }

    /**
     * 取得藝術家清單，讓探索頁面直接顯示名稱，無須使用者輸入。
     * 先讀取 API 的 artists 資源，最多顯示 100 位藝術家。
     */
    public static void fetchArtists(ArtistCallback callback) {
        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                String requestUrl = BASE_URL
                        + "/artists?limit=100&fields=id,title";
                connection = openConnection(requestUrl);

                JSONObject jsonObject = new JSONObject(readResponse(connection));
                JSONArray dataArray = jsonObject.getJSONArray("data");
                List<Artist> artists = new ArrayList<>();

                for (int i = 0; i < dataArray.length(); i++) {
                    JSONObject artistJson = dataArray.getJSONObject(i);
                    int id = artistJson.getInt("id");
                    String title = getJsonString(
                            artistJson, "title", "未提供藝術家名稱"
                    );
                    if (!title.isEmpty()) {
                        artists.add(new Artist(id, title));
                    }
                }

                mainHandler.post(() -> callback.onSuccess(artists));
            } catch (Exception e) {
                postError(callback::onError, e);
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }


    /**
     * 取得 AIC 提供的作品類型清單。
     */
    public static void fetchArtworkTypes(ArtworkTypeCallback callback) {

        executor.execute(() -> {
            HttpURLConnection connection = null;

            try {
                String requestUrl = BASE_URL
                        + "/artwork-types?limit=100&fields=id,title";

                connection = openConnection(requestUrl);

                String response = readResponse(connection);
                JSONObject jsonObject = new JSONObject(response);
                JSONArray dataArray = jsonObject.getJSONArray("data");

                List<ArtworkType> artworkTypes = new ArrayList<>();

                for (int i = 0; i < dataArray.length(); i++) {
                    JSONObject typeJson = dataArray.getJSONObject(i);

                    int id = typeJson.getInt("id");
                    String title = getJsonString(
                            typeJson, "title", "未提供類型名稱"
                    );

                    if (!title.isEmpty()) {
                        artworkTypes.add(new ArtworkType(id, title));
                    }
                }

                mainHandler.post(() -> callback.onSuccess(artworkTypes));

            } catch (Exception e) {
                postError(callback::onError, e);

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }



    /**
     * 單筆作品 Callback：
     * 用於隨機抽取作品時回傳一筆作品。
     *
     * onSuccess：成功取得作品資料。
     * onError：請求或解析過程發生錯誤。
     */
    public interface Callback {
        void onSuccess(Artwork artwork);
        void onError(String errorMessage);
    }

    /**
     * 多筆作品 Callback：
     * 用於藝術家搜尋等會回傳作品清單的功能。
     */
    public interface ListCallback {
        void onSuccess(List<Artwork> artworks);
        void onError(String errorMessage);
    }

    /**
     * 取得詳細資料 Callback：
     * 點選搜尋結果後，使用作品 ID 取得完整資料。
     */
    public interface DetailCallback {
        void onSuccess(Artwork artwork);
        void onError(String errorMessage);
    }

    /**
     * 取得一筆公眾領域藝術作品。
     * @param callback 用來接收成功或失敗的結果
     */
    public static void fetchRandomArtwork(Callback callback) {

        // 將網路工作交給背景執行緒處理。
        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                // 建立 API 連線。
                connection = openConnection(RANDOM_API_URL);

                // 讀取 API 回傳的 JSON 內容。
                String response = readResponse(connection);

                JSONObject jsonObject = new JSONObject(response);
                JSONArray dataArray = jsonObject.getJSONArray("data");

                // 將 API 回傳的多筆作品整理成清單。
                List<Artwork> artworkList = new ArrayList<>();

                for (int i = 0; i < dataArray.length(); i++) {
                    Artwork artwork = parseArtwork(dataArray.getJSONObject(i));

                    // 盲盒需要顯示圖片，因此沒有 image_id 的作品先略過。
                    if (artwork.imageId != null && !artwork.imageId.isEmpty()) {
                        artworkList.add(artwork);
                    }
                }

                if (artworkList.isEmpty()) {
                    throw new IOException("目前沒有取得具有圖片的作品");
                }

                // 從取得的作品清單中隨機挑選一筆。
                Random random = new Random();
                int randomIndex = random.nextInt(artworkList.size());
                Artwork selectedArtwork = artworkList.get(randomIndex);

                android.util.Log.d(
                        "ArtworkApi",
                        "隨機抽到作品：" + selectedArtwork.title
                                + "，作品編號：" + selectedArtwork.id
                );

                // 將成功結果送回 Android 主執行緒。
                mainHandler.post(() -> callback.onSuccess(selectedArtwork));

            } catch (Exception e) {
                postError(callback::onError, e);

            } finally {
                // 請求結束後關閉連線。
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    /**
     * 依照藝術家名稱搜尋作品。
     *
     * 使用 Elasticsearch 的 match 查詢 artist_title 欄位，
     * 而不是只用一般 q 搜尋所有作品文字，
     * 讓搜尋結果更符合「藝術家搜尋」的需求。
     *
     * @param artistName 使用者輸入的藝術家名稱
     * @param callback   接收作品清單或錯誤訊息
     */
    public static void searchArtworksByArtist(
            String artistName,
            ListCallback callback) {

        executor.execute(() -> {
            HttpURLConnection connection = null;

            try {
                // 建立 Elasticsearch Query DSL 查詢內容。
                JSONObject matchObject = new JSONObject();
                matchObject.put("artist_title", artistName);

                JSONObject queryObject = new JSONObject();
                queryObject.put("match", matchObject);

                // params 是 API 支援的 JSON 查詢參數。
                JSONObject paramsObject = new JSONObject();
                paramsObject.put("query", queryObject);
                paramsObject.put("limit", 30);
                paramsObject.put(
                        "fields",
                        "id,title,artist_title,date_display,image_id,"
                                + "is_public_domain,artwork_type_title"
                );

                // 將 JSON 轉成 URL 可使用的編碼字串。
                String encodedParams = URLEncoder.encode(
                        paramsObject.toString(), "UTF-8"
                );

                String requestUrl =
                        BASE_URL + "/artworks/search?params=" + encodedParams;

                connection = openConnection(requestUrl);

                String response = readResponse(connection);
                JSONObject jsonObject = new JSONObject(response);
                JSONArray dataArray = jsonObject.getJSONArray("data");

                List<Artwork> artworkList = new ArrayList<>();

                // 將每一筆搜尋結果轉換成 Artwork 物件。
                for (int i = 0; i < dataArray.length(); i++) {
                    JSONObject artworkJson = dataArray.getJSONObject(i);
                    artworkList.add(parseArtwork(artworkJson));
                }

                // 搜尋結果可能為空，這不代表 API 發生錯誤。
                // 因此仍回傳空清單，交由畫面顯示「查無作品」。
                mainHandler.post(() -> callback.onSuccess(artworkList));

            } catch (Exception e) {
                postError(callback::onError, e);

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    /**
     * 依照藝術家 ID 搜尋作品，避免只用名稱比對時出現同名或近似名稱結果。
     */
    public static void searchArtworksByArtistId(
            int artistId,
            ListCallback callback) {

        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                JSONObject termObject = new JSONObject();
                termObject.put("artist_id", artistId);

                JSONObject queryObject = new JSONObject();
                queryObject.put("term", termObject);

                JSONObject paramsObject = new JSONObject();
                paramsObject.put("query", queryObject);
                paramsObject.put("size", 30);
                paramsObject.put("fields",
                        "id,title,artist_title,date_display,image_id,"
                                + "is_public_domain,artwork_type_title");

                String encodedParams = URLEncoder.encode(
                        paramsObject.toString(), "UTF-8");
                String requestUrl = BASE_URL
                        + "/artworks/search?params=" + encodedParams;

                connection = openConnection(requestUrl);
                JSONObject response = new JSONObject(readResponse(connection));
                JSONArray dataArray = response.getJSONArray("data");
                List<Artwork> artworks = new ArrayList<>();

                for (int i = 0; i < dataArray.length(); i++) {
                    artworks.add(parseArtwork(dataArray.getJSONObject(i)));
                }

                mainHandler.post(() -> callback.onSuccess(artworks));
            } catch (Exception e) {
                postError(callback::onError, e);
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }


    /**
     * 依照作品類型 ID 搜尋作品。
     *
     * 使用 artwork_type_id 進行精確篩選，
     * 避免使用作品名稱或其他文字進行模糊比對。
     */
    public static void searchArtworksByTypeId(
            int artworkTypeId,
            ListCallback callback) {

        executor.execute(() -> {
            HttpURLConnection connection = null;

            try {
                JSONObject termObject = new JSONObject();
                termObject.put("artwork_type_id", artworkTypeId);

                JSONObject queryObject = new JSONObject();
                queryObject.put("term", termObject);

                JSONObject paramsObject = new JSONObject();
                paramsObject.put("query", queryObject);
                paramsObject.put("size", 30);
                paramsObject.put(
                        "fields",
                        "id,title,artist_title,date_display,image_id,"
                                + "is_public_domain,artwork_type_title"
                );

                String encodedParams = URLEncoder.encode(
                        paramsObject.toString(), "UTF-8"
                );

                String requestUrl = BASE_URL
                        + "/artworks/search?params=" + encodedParams;

                connection = openConnection(requestUrl);

                String response = readResponse(connection);
                JSONObject jsonObject = new JSONObject(response);
                JSONArray dataArray = jsonObject.getJSONArray("data");

                List<Artwork> artworks = new ArrayList<>();

                for (int i = 0; i < dataArray.length(); i++) {
                    JSONObject artworkJson = dataArray.getJSONObject(i);
                    artworks.add(parseArtwork(artworkJson));
                }

                mainHandler.post(() -> callback.onSuccess(artworks));

            } catch (Exception e) {
                postError(callback::onError, e);

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }


    /**
     * ArtworkType 類別：
     * 保存作品類型的 ID 與名稱。
     */
    public static class ArtworkType {
        public int id;
        public String title;

        public ArtworkType(int id, String title) {
            this.id = id;
            this.title = title;
        }
    }

    /**
     * 回傳作品類型清單的 Callback。
     */
    public interface ArtworkTypeCallback {
        void onSuccess(List<ArtworkType> artworkTypes);
        void onError(String errorMessage);
    }


    /**
     * 依照作品 ID 取得單件作品的詳細資料。
     *
     * 搜尋清單只顯示必要欄位，使用者點選作品時，
     * 再向 API 取得描述、尺寸、來源地等詳細資訊。
     *
     * @param artworkId 作品唯一編號
     * @param callback  接收詳細資料或錯誤訊息
     */
    public static void fetchArtworkDetails(
            int artworkId,
            DetailCallback callback) {

        executor.execute(() -> {
            HttpURLConnection connection = null;

            try {
                // 指定需要的詳細欄位，避免下載不必要的資料。
                String fields =
                        "id,title,artist_title,artist_display,date_display,"
                                + "image_id,is_public_domain,artwork_type_title,"
                                + "description,dimensions,place_of_origin";

                String requestUrl =
                        BASE_URL + "/artworks/" + artworkId
                                + "?fields=" + URLEncoder.encode(fields, "UTF-8");

                connection = openConnection(requestUrl);

                String response = readResponse(connection);
                JSONObject jsonObject = new JSONObject(response);

                // 詳細資料 API 的 data 是單一 JSON 物件，不是陣列。
                JSONObject artworkJson = jsonObject.getJSONObject("data");
                Artwork artwork = parseArtwork(artworkJson);

                // 將詳細資料傳回主執行緒。
                mainHandler.post(() -> callback.onSuccess(artwork));

            } catch (Exception e) {
                postError(callback::onError, e);

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    /**
     * 建立 HTTP GET 連線。
     *
     * 將共用的連線設定集中在這裡，
     * 之後新增 API 功能時就不必重複撰寫。
     */
    private static HttpURLConnection openConnection(String requestUrl)
            throws IOException {

        URL url = new URL(requestUrl);
        HttpURLConnection connection =
                (HttpURLConnection) url.openConnection();

        connection.setRequestMethod("GET");
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);

        // 告知伺服器希望接收 JSON 格式。
        connection.setRequestProperty("Accept", "application/json");

        // 標示應用程式名稱，符合 AIC API 文件的建議。
        connection.setRequestProperty(
                "AIC-User-Agent", "ArtDiscovery Android App"
        );

        return connection;
    }

    /**
     * 讀取 HTTP 回應內容。
     *
     * 如果 HTTP 狀態碼不是 200，就視為請求失敗。
     */
    private static String readResponse(HttpURLConnection connection)
            throws IOException {

        int responseCode = connection.getResponseCode();

        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw new IOException(
                    "伺服器回應錯誤，HTTP 狀態碼：" + responseCode
            );
        }

        InputStream inputStream = connection.getInputStream();

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8)
        );

        StringBuilder response = new StringBuilder();
        String line;

        // 逐行讀取回應內容，組成完整 JSON 字串。
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }

        reader.close();
        return response.toString();
    }

    /**
     * 將 API 的 JSON 作品資料轉換成 Artwork 物件。
     *
     * 搜尋結果和詳細資料都使用這個方法，
     * 可避免相同欄位的解析程式重複出現。
     */
    private static Artwork parseArtwork(JSONObject artworkJson)
            throws Exception {

        int id = artworkJson.getInt("id");

        String title = getJsonString(
                artworkJson, "title", "未提供作品名稱"
        );

        String artistTitle = getJsonString(
                artworkJson, "artist_title", "未知作者"
        );

        String dateDisplay = getJsonString(
                artworkJson, "date_display", "未提供年代"
        );

        String imageId = getJsonString(
                artworkJson, "image_id", ""
        );

        boolean isPublicDomain =
                artworkJson.optBoolean("is_public_domain", false);

        Artwork artwork = new Artwork(
                id, title, artistTitle, dateDisplay,
                imageId, isPublicDomain
        );

        // 以下是搜尋或詳細資料可能會回傳的額外欄位。
        artwork.artworkTypeTitle = getJsonString(
                artworkJson, "artwork_type_title", "未提供"
        );

        artwork.description = getJsonString(
                artworkJson, "description", "未提供"
        );

        artwork.dimensions = getJsonString(
                artworkJson, "dimensions", "未提供"
        );

        artwork.placeOfOrigin = getJsonString(
                artworkJson, "place_of_origin", "未提供"
        );

        artwork.artistDisplay = getJsonString(
                artworkJson, "artist_display", "未提供"
        );

        return artwork;
    }

    /**
     * 安全取得 JSON 字串。
     *
     * API 的部分欄位可能是 null，
     * 因此先檢查欄位，再回傳預設文字。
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

    /**
     * 統一處理錯誤訊息，並將錯誤回傳主執行緒。
     */
    private static void postError(
            java.util.function.Consumer<String> errorCallback,
            Exception e) {

        String errorMessage = e.getMessage();

        if (errorMessage == null) {
            errorMessage = "發生未知錯誤";
        }

        final String finalErrorMessage = errorMessage;

        mainHandler.post(() -> errorCallback.accept(finalErrorMessage));
    }
}
