# 🎨 Art Discovery

一款結合 Art Institute of Chicago (AIC) 開放 API、Lottie 互動動畫 與 Firebase Firestore 雲端資料庫 的 Android 藝術探索與盲盒收藏應用程式。支援繁體中文／英文雙語即時切換、每日藝術推薦、盲盒抽卡體驗、多維度藝術探索以及跨頁面雲端收藏管理。

✨ 主要功能

1. 每日藝術推薦（MainActivity）

即時推薦：串接 AIC 公眾領域作品 API 隨機取得精選藝術品。

互動操作：圖卡右下角內建即時收藏按鈕，自動同步 Firestore 收藏狀態；點擊圖卡可直接開啟美術館官方作品網頁。

雙語切換：支援一鍵切換繁體中文／英文介面，並透過 SharedPreferences 持久化保存語系偏好。

2. 藝術盲盒（BlindBoxActivity）

開盒動畫：整合 Lottie 動畫（res/raw/blind_box_open.json）呈現開盒過程。

隨機抽卡：從 AIC 公眾領域館藏中即時抽取作品並揭曉標題、藝術家與創作年代。

即時收藏：揭曉卡片可直接加入 Firestore 收藏，並自動偵測已收藏狀態與更新按鈕樣式。

3. 藝術家探索（SearchActivity）

列出藝術家清單並依名稱排序，點選藝術家即可瀏覽其代表作品。

點選作品可開啟詳細資訊對話框（含 IIIF 高解析作品圖、創作年代、媒材類型、尺寸、作品描述與官方頁面連結），並支援即時加入收藏。

4. 作品類型分類（CategoryActivity）

讀取 AIC 作品類型（繪畫、雕塑、攝影、版畫、素描等）並提供中英文對照顯示。

點選分類可瀏覽該類別館藏，並支援詳情檢視與一鍵收藏。

5. 我的收藏（FavoriteActivity & FavoriteManager）

雲端同步：透過匿名使用者識別碼（UUID）對應 Firestore users/{userId}/favorites 集合，依收藏時間由新到舊排序。

完整管理：支援單筆移除收藏、空清單提示、點擊收藏項目檢視完整作品資訊與開啟官方網頁。

📂 專案目錄結構

app/src/main/
├── java/com/example/artdiscovery/
│   ├── MainActivity.java              # 首頁、雙語切換與每日藝術推薦
│   ├── BlindBoxActivity.java          # Lottie 盲盒開盒動畫與抽卡互動
│   ├── SearchActivity.java            # 藝術家探索與作品詳情彈窗
│   ├── CategoryActivity.java          # 作品類型分類瀏覽與篩選
│   ├── FavoriteActivity.java          # 我的收藏清單與詳情檢視
│   ├── ArtworkApi.java                # Art Institute of Chicago API 網路請求與解析
│   ├── ArtworkImageLoader.java        # IIIF 圖片下載工具
│   ├── adapter/
│   │   └── ArtAdapter.java            # 收藏清單 ListView 轉接器
│   ├── firebase/
│   │   └── FavoriteManager.java       # Firebase Firestore 收藏增刪查管理
│   └── model/
│       └── Artwork.java               # 統一作品資料模型與 API 轉接工具
└── res/
├── layout/
│   ├── activity_main.xml          # 首頁版面
│   ├── activity_blind_box.xml     # 盲盒頁面版面
│   ├── activity_search.xml        # 藝術家搜尋版面
│   ├── activity_category.xml      # 作品分類版面
│   ├── activity_favorite.xml      # 我的收藏版面
│   └── item_artwork.xml           # 收藏清單單筆項目版面
└── raw/
└── blind_box_open.json        # 盲盒開盒 Lottie 動畫檔


🛠️ 環境與設定需求

開發工具：Android Studio（支援 Kotlin DSL Gradle 設定）。

Firebase 配置：

請確認已於 Firebase Console 建立專案並啟用 Cloud Firestore。

將設定檔 google-services.json 放置於 app/ 目錄下。

網路權限：應用程式需連線至 api.artic.edu、www.artic.edu 與 Firebase 服務，請確認裝置或模擬器具備正常網路連線。

🚀 建置與測試

於專案根目錄執行以下 Gradle 指令進行建置或測試：

# 建置 Debug APK
./gradlew assembleDebug

# 執行單元測試
./gradlew test


🔗 資料來源

藝術作品資料與影像由 Art Institute of Chicago API（https://api.artic.edu/api/v1）提供。