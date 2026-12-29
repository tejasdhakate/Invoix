package com.example.invoice;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import androidx.appcompat.app.AppCompatActivity;

public class activity_splash extends AppCompatActivity {

    private ObjectAnimator glowAnimX, glowAnimY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        CompatHelper.enableEdgeToEdge(this);
        setContentView(R.layout.activity_splash);
        CompatHelper.applySafeInsets(findViewById(R.id.main), false);

        View logoCard = findViewById(R.id.ivSplashLogo);
        View title = findViewById(R.id.tvSplashTitle);
        View tagline = findViewById(R.id.tvSplashTagline);
        View progress = findViewById(R.id.viewSplashProgress);

        if (logoCard != null) {
            logoCard.setAlpha(0f);
            logoCard.setScaleX(0.55f);
            logoCard.setScaleY(0.55f);
            logoCard.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(550)
                    .setInterpolator(new OvershootInterpolator(1.5f))
                    .start();

            glowAnimX = ObjectAnimator.ofFloat(logoCard, View.SCALE_X, 0.96f, 1.05f);
            glowAnimX.setStartDelay(550);
            glowAnimX.setDuration(750);
            glowAnimX.setRepeatMode(ValueAnimator.REVERSE);
            glowAnimX.setRepeatCount(ValueAnimator.INFINITE);
            glowAnimX.setInterpolator(new AccelerateDecelerateInterpolator());
            glowAnimX.start();

            glowAnimY = ObjectAnimator.ofFloat(logoCard, View.SCALE_Y, 0.96f, 1.05f);
            glowAnimY.setStartDelay(550);
            glowAnimY.setDuration(750);
            glowAnimY.setRepeatMode(ValueAnimator.REVERSE);
            glowAnimY.setRepeatCount(ValueAnimator.INFINITE);
            glowAnimY.setInterpolator(new AccelerateDecelerateInterpolator());
            glowAnimY.start();
        }

        if (title != null) {
            title.setAlpha(0f);
            title.setTranslationY(32f);
            title.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(250)
                    .setDuration(480)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }

        if (tagline != null) {
            tagline.setAlpha(0f);
            tagline.setTranslationY(18f);
            tagline.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(420)
                    .setDuration(450)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }

        if (progress != null) {
            progress.setPivotX(0f);
            progress.setScaleX(0f);
            progress.animate()
                    .scaleX(1f)
                    .setStartDelay(180)
                    .setDuration(1800)
                    .setInterpolator(new AccelerateDecelerateInterpolator())
                    .start();
        }

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent;
            if (FirebaseHelper.getInstance().isUserLoggedIn()) {
                intent = new Intent(activity_splash.this, activity_dashboard.class);
            } else {
                intent = new Intent(activity_splash.this, activity_login.class);
            }
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 2100);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (glowAnimX != null) glowAnimX.cancel();
        if (glowAnimY != null) glowAnimY.cancel();
    }
}