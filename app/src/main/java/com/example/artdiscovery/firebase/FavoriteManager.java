package com.example.artdiscovery.firebase;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.artdiscovery.model.Artwork;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FavoriteManager {

    private static final String PREF_USER = "FavoriteUserPrefs";
    private static final String KEY_USER_ID = "anonymous_user_id";
    private static final String COLLECTION_USERS = "users";
    private static final String SUBCOLLECTION_FAVORITES = "favorites";

    private final FirebaseFirestore db;
    private final String userId;

    public interface ActionCallback {
        void onSuccess();
        void onFailure(String errorMessage);
    }

    public interface LoadFavoritesCallback {
        void onSuccess(List<Artwork> artworks);
        void onFailure(String errorMessage);
    }

    public interface CheckFavoriteCallback {
        void onResult(boolean isFavorite);
        void onFailure(String errorMessage);
    }

    public FavoriteManager(Context context) {
        this.db = FirebaseFirestore.getInstance();
        this.userId = getOrCreateUserId(context.getApplicationContext());
    }

    private String getOrCreateUserId(Context appContext) {
        SharedPreferences prefs = appContext.getSharedPreferences(PREF_USER, Context.MODE_PRIVATE);
        String id = prefs.getString(KEY_USER_ID, null);
        if (id == null || id.isEmpty()) {
            id = "user_" + UUID.randomUUID().toString();
            prefs.edit().putString(KEY_USER_ID, id).apply();
        }
        return id;
    }

    private com.google.firebase.firestore.CollectionReference getFavoritesCollection() {
        return db.collection(COLLECTION_USERS)
                .document(userId)
                .collection(SUBCOLLECTION_FAVORITES);
    }

    /**
     * 新增或覆寫單筆收藏作品
     */
    public void addFavorite(Artwork artwork, ActionCallback callback) {
        if (artwork == null || artwork.getId() == null || artwork.getId().isEmpty()) {
            if (callback != null) {
                callback.onFailure("作品資料不完整，缺少 ID");
            }
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("id", artwork.getId());
        data.put("title", artwork.getTitle() != null ? artwork.getTitle() : "");
        data.put("artist", artwork.getArtist() != null ? artwork.getArtist() : "");
        data.put("dateDisplay", artwork.getDateDisplay() != null ? artwork.getDateDisplay() : "");
        data.put("imageUrl", artwork.getImageUrl() != null ? artwork.getImageUrl() : "");
        data.put("savedAt", Timestamp.now());

        getFavoritesCollection()
                .document(artwork.getId())
                .set(data)
                .addOnSuccessListener(unused -> {
                    if (callback != null) {
                        callback.onSuccess();
                    }
                })
                .addOnFailureListener(e -> {
                    if (callback != null) {
                        callback.onFailure(e.getMessage());
                    }
                });
    }

    /**
     * 讀取目前使用者的所有收藏作品（依收藏時間由新到舊排序）
     */
    public void getFavorites(LoadFavoritesCallback callback) {
        getFavoritesCollection()
                .orderBy("savedAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Artwork> result = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String id = doc.getString("id");
                        if (id == null || id.isEmpty()) {
                            id = doc.getId();
                        }
                        String title = doc.getString("title");
                        String artist = doc.getString("artist");
                        String dateDisplay = doc.getString("dateDisplay");
                        String imageUrl = doc.getString("imageUrl");

                        result.add(new Artwork(
                                id,
                                title != null ? title : "",
                                artist != null ? artist : "",
                                dateDisplay != null ? dateDisplay : "",
                                imageUrl != null ? imageUrl : ""
                        ));
                    }
                    if (callback != null) {
                        callback.onSuccess(result);
                    }
                })
                .addOnFailureListener(e -> {
                    if (callback != null) {
                        callback.onFailure(e.getMessage());
                    }
                });
    }

    /**
     * 依作品 ID 移除收藏
     */
    public void removeFavorite(String artworkId, ActionCallback callback) {
        if (artworkId == null || artworkId.isEmpty()) {
            if (callback != null) {
                callback.onFailure("缺少作品 ID，無法移除");
            }
            return;
        }

        getFavoritesCollection()
                .document(artworkId)
                .delete()
                .addOnSuccessListener(unused -> {
                    if (callback != null) {
                        callback.onSuccess();
                    }
                })
                .addOnFailureListener(e -> {
                    if (callback != null) {
                        callback.onFailure(e.getMessage());
                    }
                });
    }

    /**
     * 查詢某件作品是否已收藏（供詳情頁或盲盒頁切換愛心狀態使用）
     */
    public void isFavorite(String artworkId, CheckFavoriteCallback callback) {
        if (artworkId == null || artworkId.isEmpty()) {
            if (callback != null) {
                callback.onResult(false);
            }
            return;
        }

        getFavoritesCollection()
                .document(artworkId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (callback != null) {
                        callback.onResult(doc.exists());
                    }
                })
                .addOnFailureListener(e -> {
                    if (callback != null) {
                        callback.onFailure(e.getMessage());
                    }
                });
    }
}