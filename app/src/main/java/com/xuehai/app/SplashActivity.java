package com.xuehai.app;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean hasNavigated;
    private final Runnable startFadeOutRunnable = this::startFadeOutPhase;
    private final Runnable navigateRunnable = this::goMain;
    private View splashRoot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_splash);

        splashRoot = findViewById(R.id.splash_root);
        View circle = findViewById(R.id.splash_circle);
        TextView title = findViewById(R.id.splash_title);
        TextView subtitle = findViewById(R.id.splash_subtitle);

        title.setAlpha(0f);
        subtitle.setAlpha(0f);

        splashRoot.setOnClickListener(view -> goMain());

        AnimationSet circleAnimation = new AnimationSet(true);
        Animation expandAnimation = AnimationUtils.loadAnimation(this, R.anim.circle_expand);
        Animation circleFadeAnimation = AnimationUtils.loadAnimation(this, R.anim.fade_out);
        circleFadeAnimation.setDuration(500);
        circleFadeAnimation.setStartOffset(500);
        circleFadeAnimation.setFillAfter(true);
        circleAnimation.addAnimation(expandAnimation);
        circleAnimation.addAnimation(circleFadeAnimation);
        circleAnimation.setFillAfter(true);
        circle.startAnimation(circleAnimation);

        Animation titleFadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        titleFadeIn.setStartOffset(500);
        title.startAnimation(titleFadeIn);

        Animation subtitleFadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        subtitleFadeIn.setStartOffset(700);
        subtitle.startAnimation(subtitleFadeIn);

        handler.postDelayed(startFadeOutRunnable, 2000);
        handler.postDelayed(navigateRunnable, 2500);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private void startFadeOutPhase() {
        if (hasNavigated || splashRoot == null) {
            return;
        }
        Animation rootFadeOut = AnimationUtils.loadAnimation(this, R.anim.fade_out);
        rootFadeOut.setDuration(500);
        rootFadeOut.setFillAfter(true);
        splashRoot.startAnimation(rootFadeOut);
    }

    private void goMain() {
        if (hasNavigated) {
            return;
        }
        hasNavigated = true;
        handler.removeCallbacksAndMessages(null);
        startActivity(new Intent(SplashActivity.this, MainActivity.class));
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}