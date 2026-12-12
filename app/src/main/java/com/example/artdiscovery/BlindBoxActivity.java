package com.example.artdiscovery;

import android.animation.Animator;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.airbnb.lottie.LottieAnimationView;
import com.example.artdiscovery.firebase.FavoriteManager;
import com.example.artdiscovery.model.Artwork;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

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
    private TextView tvRevealedLabel;
    private TextView tvRevealedTitle;
    private TextView tvRevealedArtist;
    private TextView tvRevealedDate;
    private Button btnFavoriteRevealed;

    private FavoriteManager favoriteManager;
    private final Random random = new Random();
    private final List<Artwork> sampleArtworks = Arrays.asList(
            new Artwork("art_1889_starry", "The Starry Night 星夜", "Vincent van Gogh", "1889", ""),
            new Artwork("art_1893_scream", "The Scream 吶喊", "Edvard Munch", "1893", ""),
            new Artwork("art_1931_memory", "The Persistence of Memory 記憶的永恆", "Salvador Dalí", "1931", ""),
            new Artwork("art_1831_wave", "The Great Wave off Kanagawa 神奈川沖浪裏", "Katsushika Hokusai", "c. 1831", "")
    );

    private Artwork currentArtwork;
    private boolean isCurrentSaved = false;
    private boolean isPlayingAnimation = false;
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
    }

    private void updateLanguageUI() {
        if (isEnglish) {
            btnBackFromBlindBox.setText("← Back");
            tvBlindBoxTitle.setText("Art Blind Box");
            btnOpenBoxAction.setText(cardRevealedArtwork.getVisibility() == View.VISIBLE
                    ? "🎁 Draw Again"
                    : "🎁 Open Blind Box");
            tvRevealedLabel.setText("Revealed Artwork");
        } else {
            btnBackFromBlindBox.setText("← 返回");
            tvBlindBoxTitle.setText("藝術盲盒");
            btnOpenBoxAction.setText(cardRevealedArtwork.getVisibility() == View.VISIBLE
                    ? "🎁 再抽一次"
                    : "🎁 開啟盲盒");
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

    private void startBlindBoxAnimation() {
        if (isPlayingAnimation) {
            return;
        }
        currentArtwork = sampleArtworks.get(random.nextInt(sampleArtworks.size()));
        isCurrentSaved = false;
        lottieBlindBox.setProgress(0f);
        lottieBlindBox.playAnimation();
    }

    private void revealArtwork() {
        if (currentArtwork == null) {
            return;
        }
        tvRevealedTitle.setText(currentArtwork.getTitle());
        tvRevealedArtist.setText(currentArtwork.getArtist());
        tvRevealedDate.setText(currentArtwork.getDateDisplay());

        // 先設為可按狀態，再向 Firestore 確認這件作品是否已存在於收藏中
        isCurrentSaved = false;
        updateFavoriteButtonUI();
        cardRevealedArtwork.setVisibility(View.VISIBLE);
        updateLanguageUI();

        favoriteManager.isFavorite(currentArtwork.getId(), new FavoriteManager.CheckFavoriteCallback() {
            @Override
            public void onResult(boolean isFavorite) {
                if (currentArtwork != null && currentArtwork.getId().equals(getCurrentArtworkIdSafely())) {
                    isCurrentSaved = isFavorite;
                    updateFavoriteButtonUI();
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                // 查詢失敗時維持可按狀態，不阻擋使用者收藏
            }
        });
    }

    private String getCurrentArtworkIdSafely() {
        return currentArtwork != null ? currentArtwork.getId() : "";
    }

    private void setupListeners() {
        btnBackFromBlindBox.setOnClickListener(v -> finish());

        btnOpenBoxAction.setOnClickListener(v -> startBlindBoxAnimation());

        btnFavoriteRevealed.setOnClickListener(v -> {
            if (currentArtwork == null || isCurrentSaved) {
                return;
            }
            btnFavoriteRevealed.setEnabled(false);

            favoriteManager.addFavorite(currentArtwork, new FavoriteManager.ActionCallback() {
                @Override
                public void onSuccess() {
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
}