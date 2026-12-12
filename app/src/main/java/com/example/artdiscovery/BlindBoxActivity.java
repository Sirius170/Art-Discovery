package com.example.artdiscovery;

import android.animation.Animator;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.airbnb.lottie.LottieAnimationView;
import com.example.artdiscovery.firebase.FavoriteManager;
import com.example.artdiscovery.model.Artwork;

public class BlindBoxActivity extends AppCompatActivity {

    private static final int COLOR_ACTIVE_FAVORITE = Color.parseColor("#E63946");
    private static final int COLOR_SAVED_GRAY = Color.parseColor("#ADB5BD");
    private static final int COLOR_TEXT_WHITE = Color.parseColor("#FFFFFF");
    private static final int COLOR_TEXT_SAVED = Color.parseColor("#495057");

    private Button btnBackFromBlindBox;
    private TextView tvBlindBoxTitle;
    private LottieAnimationView lottieBlindBox;
    private Button btnOpenBoxAction;

    private CardView cardRevealedArtwork;
    private WebView webRevealedArtwork;
    private TextView tvRevealedLabel;
    private TextView tvRevealedTitle;
    private TextView tvRevealedArtist;
    private TextView tvRevealedDate;
    private Button btnFavoriteRevealed;

    private FavoriteManager favoriteManager;

    private Artwork currentArtwork;
    private String currentImageId = "";
    private boolean isCurrentSaved = false;
    private boolean isPlayingAnimation = false;
    private boolean isFetchingArtwork = false;
    private boolean isEnglish = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blind_box);

        favoriteManager = new FavoriteManager(this);

        loadLanguagePreference();
        initViews();
        updateLanguageUI();
        setupLottieListener();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLanguagePreference();
        updateLanguageUI();
        if (currentArtwork != null && cardRevealedArtwork.getVisibility() == View.VISIBLE) {
            refreshFavoriteState(currentArtwork.getId());
        }
    }

    @Override
    protected void onDestroy() {
        if (webRevealedArtwork != null) {
            try {
                webRevealedArtwork.stopLoading();
                webRevealedArtwork.destroy();
            } catch (Exception ignored) {
            }
            webRevealedArtwork = null;
        }
        super.onDestroy();
    }

    private void loadLanguagePreference() {
        SharedPreferences prefs = getSharedPreferences(MainActivity.PREF_NAME, MODE_PRIVATE);
        isEnglish = prefs.getBoolean(MainActivity.KEY_IS_ENGLISH, false);
    }

    private void initViews() {
        btnBackFromBlindBox = findViewById(R.id.btnBackFromBlindBox);
        tvBlindBoxTitle = findViewById(R.id.tvBlindBoxTitle);
        lottieBlindBox = findViewById(R.id.lottieBlindBox);
        btnOpenBoxAction = findViewById(R.id.btnOpenBoxAction);

        cardRevealedArtwork = findViewById(R.id.cardRevealedArtwork);
        tvRevealedLabel = findViewById(R.id.tvRevealedLabel);
        tvRevealedTitle = findViewById(R.id.tvRevealedTitle);
        tvRevealedArtist = findViewById(R.id.tvRevealedArtist);
        tvRevealedDate = findViewById(R.id.tvRevealedDate);
        btnFavoriteRevealed = findViewById(R.id.btnFavoriteRevealed);

        if (cardRevealedArtwork != null && cardRevealedArtwork.getChildCount() > 0
                && cardRevealedArtwork.getChildAt(0) instanceof LinearLayout) {
            LinearLayout innerLayout = (LinearLayout) cardRevealedArtwork.getChildAt(0);
            webRevealedArtwork = new WebView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(200));
            lp.bottomMargin = dpToPx(12);
            webRevealedArtwork.setLayoutParams(lp);

            WebSettings settings = webRevealedArtwork.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setLoadWithOverviewMode(true);
            settings.setUseWideViewPort(true);
            settings.setLoadsImagesAutomatically(true);
            webRevealedArtwork.setVerticalScrollBarEnabled(false);
            webRevealedArtwork.setHorizontalScrollBarEnabled(false);

            innerLayout.addView(webRevealedArtwork, 0);
        }
    }

    private void updateLanguageUI() {
        if (isEnglish) {
            btnBackFromBlindBox.setText("← Back");
            tvBlindBoxTitle.setText("Art Blind Box");
            if (isFetchingArtwork) {
                btnOpenBoxAction.setText("🎁 Opening blind box...");
            } else {
                btnOpenBoxAction.setText(cardRevealedArtwork.getVisibility() == View.VISIBLE
                        ? "🎁 Draw Again"
                        : "🎁 Open Blind Box");
            }
            tvRevealedLabel.setText("Revealed Artwork");
        } else {
            btnBackFromBlindBox.setText("← 返回");
            tvBlindBoxTitle.setText("藝術盲盒");
            if (isFetchingArtwork) {
                btnOpenBoxAction.setText("🎁 正在打開盲盒...");
            } else {
                btnOpenBoxAction.setText(cardRevealedArtwork.getVisibility() == View.VISIBLE
                        ? "🎁 再抽一次"
                        : "🎁 開啟盲盒");
            }
            tvRevealedLabel.setText("揭曉作品");
        }
        updateFavoriteButtonUI();
    }

    private void updateFavoriteButtonUI() {
        if (isCurrentSaved) {
            btnFavoriteRevealed.setEnabled(false);
            btnFavoriteRevealed.setBackgroundTintList(ColorStateList.valueOf(COLOR_SAVED_GRAY));
            btnFavoriteRevealed.setTextColor(COLOR_TEXT_SAVED);
            btnFavoriteRevealed.setText(isEnglish ? "✓ Saved" : "✓ 已收藏");
        } else {
            btnFavoriteRevealed.setEnabled(true);
            btnFavoriteRevealed.setBackgroundTintList(ColorStateList.valueOf(COLOR_ACTIVE_FAVORITE));
            btnFavoriteRevealed.setTextColor(COLOR_TEXT_WHITE);
            btnFavoriteRevealed.setText(isEnglish ? "❤️ Save to Favorites" : "❤️ 加入收藏");
        }
    }

    private void setupLottieListener() {
        lottieBlindBox.addAnimatorListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(@NonNull Animator animation) {
                isPlayingAnimation = true;
                btnOpenBoxAction.setEnabled(false);
                cardRevealedArtwork.setVisibility(View.GONE);
            }

            @Override
            public void onAnimationEnd(@NonNull Animator animation) {
                isPlayingAnimation = false;
                btnOpenBoxAction.setEnabled(true);
                revealArtwork();
            }

            @Override
            public void onAnimationCancel(@NonNull Animator animation) {
                isPlayingAnimation = false;
                btnOpenBoxAction.setEnabled(true);
            }

            @Override
            public void onAnimationRepeat(@NonNull Animator animation) {
            }
        });
    }

    private void startBlindBoxFromApi() {
        if (isPlayingAnimation || isFetchingArtwork) {
            return;
        }

        isFetchingArtwork = true;
        btnOpenBoxAction.setEnabled(false);
        cardRevealedArtwork.setVisibility(View.GONE);
        updateLanguageUI();

        ArtworkApi.fetchRandomArtwork(new ArtworkApi.Callback() {
            @Override
            public void onSuccess(ArtworkApi.Artwork apiArtwork) {
                if (isFinishing()) {
                    return;
                }
                isFetchingArtwork = false;
                btnOpenBoxAction.setEnabled(true);
                currentArtwork = Artwork.fromApiArtwork(apiArtwork);
                currentImageId = apiArtwork.imageId != null ? apiArtwork.imageId.trim() : "";
                isCurrentSaved = false;

                lottieBlindBox.setProgress(0f);
                lottieBlindBox.playAnimation();
            }

            @Override
            public void onError(String errorMessage) {
                if (isFinishing()) {
                    return;
                }
                isFetchingArtwork = false;
                btnOpenBoxAction.setEnabled(true);
                updateLanguageUI();

                String msg = isEnglish
                        ? "Unable to open blind box: " + errorMessage
                        : "無法打開盲盒：" + errorMessage;
                Toast.makeText(BlindBoxActivity.this, msg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void revealArtwork() {
        if (currentArtwork == null) {
            return;
        }
        tvRevealedTitle.setText(currentArtwork.getTitle());
        tvRevealedArtist.setText(currentArtwork.getArtist());
        tvRevealedDate.setText(currentArtwork.getDateDisplay());

        String imageIdToLoad = (currentImageId != null && !currentImageId.isEmpty())
                ? currentImageId
                : currentArtwork.extractImageId();

        if (webRevealedArtwork != null) {
            if (imageIdToLoad != null && !imageIdToLoad.isEmpty()) {
                webRevealedArtwork.setVisibility(View.VISIBLE);
                String imageUrl = "https://www.artic.edu/iiif/2/" + imageIdToLoad + "/full/843,/0/default.jpg";
                webRevealedArtwork.loadUrl(imageUrl);
            } else {
                webRevealedArtwork.setVisibility(View.GONE);
            }
        }

        isCurrentSaved = false;
        updateFavoriteButtonUI();
        cardRevealedArtwork.setVisibility(View.VISIBLE);
        updateLanguageUI();
        refreshFavoriteState(currentArtwork.getId());
    }

    private void refreshFavoriteState(String artworkId) {
        if (artworkId == null || artworkId.isEmpty()) {
            return;
        }
        favoriteManager.isFavorite(artworkId, new FavoriteManager.CheckFavoriteCallback() {
            @Override
            public void onResult(boolean isFavorite) {
                if (isFinishing()) {
                    return;
                }
                if (currentArtwork != null && artworkId.equals(currentArtwork.getId())) {
                    isCurrentSaved = isFavorite;
                    updateFavoriteButtonUI();
                }
            }

            @Override
            public void onFailure(String errorMessage) {
            }
        });
    }

    private void setupListeners() {
        btnBackFromBlindBox.setOnClickListener(v -> finish());

        btnOpenBoxAction.setOnClickListener(v -> startBlindBoxFromApi());

        btnFavoriteRevealed.setOnClickListener(v -> {
            if (currentArtwork == null || isCurrentSaved) {
                return;
            }
            btnFavoriteRevealed.setEnabled(false);

            favoriteManager.addFavorite(currentArtwork, new FavoriteManager.ActionCallback() {
                @Override
                public void onSuccess() {
                    if (isFinishing()) {
                        return;
                    }
                    isCurrentSaved = true;
                    updateFavoriteButtonUI();
                    Toast.makeText(
                            BlindBoxActivity.this,
                            isEnglish ? "Saved to favorites!" : "已加入收藏！",
                            Toast.LENGTH_SHORT
                    ).show();
                }

                @Override
                public void onFailure(String errorMessage) {
                    if (isFinishing()) {
                        return;
                    }
                    isCurrentSaved = false;
                    updateFavoriteButtonUI();
                    Toast.makeText(
                            BlindBoxActivity.this,
                            (isEnglish ? "Failed: " : "收藏失敗：") + errorMessage,
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        });
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density + 0.5f);
    }
}