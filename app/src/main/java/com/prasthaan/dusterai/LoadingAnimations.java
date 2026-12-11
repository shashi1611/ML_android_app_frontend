package com.prasthaan.dusterai;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Small collection of looping animations used by the generation dialog and the result screens.
 * Everything started through an instance is stopped by {@link #stop()}.
 */
public class LoadingAnimations {

    private final List<Animator> running = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable stageRunnable;

    /** Sweeps {@code beam} from above the top of {@code frame} to its bottom, forever. */
    public void scan(View beam, View frame) {
        // Sizes are read every frame: the views may not be laid out yet when this starts.
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(2200);
        a.setInterpolator(new AccelerateDecelerateInterpolator());
        a.setRepeatCount(ValueAnimator.INFINITE);
        a.addUpdateListener(anim -> {
            float f = (float) anim.getAnimatedValue();
            float bh = beam.getHeight();
            beam.setTranslationY(-bh + f * (frame.getHeight() + bh));
        });
        a.start();
        running.add(a);
    }

    /** Sweeps a shimmer highlight horizontally across {@code container}, forever. */
    public void shimmer(View shine, View container) {
        ValueAnimator a = ValueAnimator.ofFloat(-1f, 1f);
        a.setDuration(1600);
        a.setInterpolator(new LinearInterpolator());
        a.setRepeatCount(ValueAnimator.INFINITE);
        a.addUpdateListener(anim ->
                shine.setTranslationX((float) anim.getAnimatedValue() * container.getWidth()));
        a.start();
        running.add(a);
    }

    /** Gentle breathing scale/alpha pulse. */
    public void pulse(View v, float minScale, float maxScale, long duration) {
        ObjectAnimator a = ObjectAnimator.ofPropertyValuesHolder(v,
                PropertyValuesHolder.ofFloat(View.SCALE_X, minScale, maxScale),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, minScale, maxScale),
                PropertyValuesHolder.ofFloat(View.ALPHA, 0.55f, 1f));
        a.setDuration(duration);
        a.setInterpolator(new AccelerateDecelerateInterpolator());
        a.setRepeatCount(ValueAnimator.INFINITE);
        a.setRepeatMode(ValueAnimator.REVERSE);
        a.start();
        running.add(a);
    }

    /** Slow continuous rotation. */
    public void spin(View v, long duration) {
        ObjectAnimator a = ObjectAnimator.ofFloat(v, View.ROTATION, 0f, 360f);
        a.setDuration(duration);
        a.setInterpolator(new LinearInterpolator());
        a.setRepeatCount(ValueAnimator.INFINITE);
        a.start();
        running.add(a);
    }

    /**
     * Blurs {@code v} and gradually brings it into focus over {@code durationMs}, so the photo
     * visibly "sharpens" while the server works. No-op below Android 12 (no RenderEffect).
     */
    public void sharpenOver(View v, long durationMs) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
        ValueAnimator a = ValueAnimator.ofFloat(18f, 0.01f);
        a.setDuration(durationMs);
        a.setInterpolator(new DecelerateInterpolator(1.4f));
        a.addUpdateListener(anim -> {
            float r = (float) anim.getAnimatedValue();
            v.setRenderEffect(RenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP));
        });
        a.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                v.setRenderEffect(null);
            }
        });
        a.start();
        running.add(a);
    }

    /** Cycles through {@code messages} in {@code tv} with a fade/slide transition. */
    public void rotateMessages(TextView tv, String[] messages, long intervalMs) {
        final int[] index = {0};
        tv.setText(messages[0]);
        stageRunnable = new Runnable() {
            @Override
            public void run() {
                index[0] = (index[0] + 1) % messages.length;
                tv.animate().alpha(0f).translationY(-8f).setDuration(220).withEndAction(() -> {
                    tv.setText(messages[index[0]]);
                    tv.setTranslationY(8f);
                    tv.animate().alpha(1f).translationY(0f).setDuration(260).start();
                }).start();
                handler.postDelayed(this, intervalMs);
            }
        };
        handler.postDelayed(stageRunnable, intervalMs);
    }

    /** Stops every animation started through this instance. */
    public void stop() {
        for (Animator a : running) a.cancel();
        running.clear();
        if (stageRunnable != null) handler.removeCallbacks(stageRunnable);
        stageRunnable = null;
    }

    /**
     * Loads a generated result into {@code target} while the ds_result_loading overlay
     * (included in {@code activity}'s layout) animates, then reveals the image.
     * The returned instance is stopped automatically once loading ends.
     */
    public static LoadingAnimations loadResult(android.app.Activity activity, String url, android.widget.ImageView target) {
        View overlay = activity.findViewById(R.id.result_loading_overlay);
        LoadingAnimations anims = new LoadingAnimations();
        if (overlay != null) {
            overlay.setVisibility(View.VISIBLE);
            overlay.setAlpha(1f);
            anims.shimmer(activity.findViewById(R.id.result_shimmer), overlay);
            anims.pulse(activity.findViewById(R.id.result_halo), 0.75f, 1.15f, 1000);
            anims.pulse(activity.findViewById(R.id.result_sparkle), 0.9f, 1.1f, 1000);
        }

        com.bumptech.glide.Glide.with(activity)
                .load(url)
                .error(R.drawable.errorloadingimage)
                .listener(new com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable>() {
                    @Override
                    public boolean onLoadFailed(@androidx.annotation.Nullable com.bumptech.glide.load.engine.GlideException e,
                                                Object model,
                                                @androidx.annotation.NonNull com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> t,
                                                boolean isFirstResource) {
                        finish();
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(@androidx.annotation.NonNull android.graphics.drawable.Drawable resource,
                                                   @androidx.annotation.NonNull Object model,
                                                   com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> t,
                                                   @androidx.annotation.NonNull com.bumptech.glide.load.DataSource dataSource,
                                                   boolean isFirstResource) {
                        finish();
                        return false;
                    }

                    private void finish() {
                        anims.stop();
                        if (overlay != null) reveal(target, overlay);
                    }
                })
                .into(target);
        return anims;
    }

    /**
     * Puts a MaterialButton into a busy state: spinner icon, animated "Preparing..." text and
     * disabled. Returns a Runnable that restores the original look; safe to call more than once
     * and from any thread.
     */
    public static Runnable buttonBusy(View view, String busyText) {
        if (!(view instanceof com.google.android.material.button.MaterialButton)) {
            return () -> { };
        }
        com.google.android.material.button.MaterialButton button =
                (com.google.android.material.button.MaterialButton) view;
        android.content.Context ctx = button.getContext();
        CharSequence originalText = button.getText();
        android.graphics.drawable.Drawable originalIcon = button.getIcon();

        com.google.android.material.progressindicator.CircularProgressIndicatorSpec spec =
                new com.google.android.material.progressindicator.CircularProgressIndicatorSpec(ctx, null);
        float density = ctx.getResources().getDisplayMetrics().density;
        spec.indicatorSize = (int) (18 * density);
        spec.trackThickness = (int) (2.5f * density);
        spec.indicatorInset = 0;
        spec.indicatorColors = new int[]{button.getCurrentTextColor()};
        spec.trackColor = android.graphics.Color.TRANSPARENT;
        com.google.android.material.progressindicator.IndeterminateDrawable<?> spinner =
                com.google.android.material.progressindicator.IndeterminateDrawable
                        .createCircularDrawable(ctx, spec);

        button.setClickable(false); // keep the normal colors, just ignore taps
        button.setIcon(spinner);
        spinner.start();

        String[] frames = {busyText, busyText + ".", busyText + "..", busyText + "..."};
        Handler h = new Handler(Looper.getMainLooper());
        final int[] i = {0};
        Runnable tick = new Runnable() {
            @Override
            public void run() {
                button.setText(frames[i[0]++ % frames.length]);
                h.postDelayed(this, 350);
            }
        };
        tick.run();

        ObjectAnimator glow = ObjectAnimator.ofFloat(button, View.ALPHA, 1f, 0.75f);
        glow.setDuration(700);
        glow.setRepeatCount(ValueAnimator.INFINITE);
        glow.setRepeatMode(ValueAnimator.REVERSE);
        glow.start();

        final boolean[] restored = {false};
        return () -> h.post(() -> {
            if (restored[0]) return;
            restored[0] = true;
            h.removeCallbacks(tick);
            glow.cancel();
            spinner.stop();
            button.setAlpha(1f);
            button.setText(originalText);
            button.setIcon(originalIcon);
            button.setClickable(true);
        });
    }

    /** Fades {@code overlay} away and pops {@code content} in. */
    public static void reveal(View content, View overlay) {
        content.setAlpha(0f);
        content.setScaleX(0.94f);
        content.setScaleY(0.94f);
        content.animate().alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(450).setInterpolator(new DecelerateInterpolator()).start();
        overlay.animate().alpha(0f).setDuration(300)
                .withEndAction(() -> overlay.setVisibility(View.GONE)).start();
    }
}
