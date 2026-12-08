package com.example.artdiscovery.firebase;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class FavoriteManager {

    private final FirebaseFirestore db;

    public interface ConnectionCallback {
        void onSuccess(String message);
        void onFailure(String errorMessage);
    }

    public FavoriteManager() {
        // 初始化 Cloud Firestore 實例
        this.db = FirebaseFirestore.getInstance();
    }

    /**
     * Day 3 連線測試：寫入一筆測試資料至 connection_test/ping，成功後再讀回驗證
     */
    public void testConnection(ConnectionCallback callback) {
        Map<String, Object> testData = new HashMap<>();
        testData.put("status", "connected");
        testData.put("app", "ArtDiscovery");
        testData.put("updatedAt", Timestamp.now());

        // 1. 測試寫入 Firestore
        db.collection("connection_test")
                .document("ping")
                .set(testData)
                .addOnSuccessListener(unused -> {
                    // 2. 寫入成功後，接著測試讀取
                    db.collection("connection_test")
                            .document("ping")
                            .get()
                            .addOnSuccessListener(documentSnapshot -> {
                                if (documentSnapshot.exists()) {
                                    String status = documentSnapshot.getString("status");
                                    callback.onSuccess("Firestore 寫入與讀取成功！狀態：" + status);
                                } else {
                                    callback.onFailure("寫入完成，但讀取不到測試文件");
                                }
                            })
                            .addOnFailureListener(e ->
                                    callback.onFailure("Firestore 讀取失敗：" + e.getMessage())
                            );
                })
                .addOnFailureListener(e ->
                        callback.onFailure("Firestore 寫入失敗：" + e.getMessage())
                );
    }
}