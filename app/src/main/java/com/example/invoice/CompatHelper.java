package com.example.invoice;

import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.view.View;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;

/**
 * Shared compatibility helpers for Android 10 (API 29) through latest Android (API 36+).
 */
public final class CompatHelper {

    private CompatHelper() {}

    /**
     * Enables edge-to-edge with theme-appropriate light/dark system bar icons.
     */
    public static void enableEdgeToEdge(ComponentActivity activity) {
        boolean isNight = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        SystemBarStyle barStyle = isNight
                ? SystemBarStyle.dark(Color.TRANSPARENT)
                : SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT);
        EdgeToEdge.enable(activity, barStyle, barStyle);
    }

    /**
     * Applies system bar, display cutout, and optional IME insets WITHOUT wiping out XML padding.
     */
    public static void applySafeInsets(View rootLayout, boolean includeIme) {
        if (rootLayout == null) return;
        final int initialLeft = rootLayout.getPaddingLeft();
        final int initialTop = rootLayout.getPaddingTop();
        final int initialRight = rootLayout.getPaddingRight();
        final int initialBottom = rootLayout.getPaddingBottom();

        final int mask = includeIme
                ? WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout()
                        | WindowInsetsCompat.Type.ime()
                : WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout();

        ViewCompat.setOnApplyWindowInsetsListener(rootLayout, (v, insets) -> {
            Insets safe = insets.getInsets(mask);
            v.setPadding(
                    initialLeft + safe.left,
                    initialTop + safe.top,
                    initialRight + safe.right,
                    initialBottom + safe.bottom
            );
            return insets;
        });
        ViewCompat.requestApplyInsets(rootLayout);
    }

    /**
     * API-safe Serializable retrieval (avoids deprecated overload on Android 13 / API 33+).
     */
    @SuppressWarnings("deprecation")
    public static <T extends Serializable> T getSerializableExtra(Intent intent, String key, Class<T> clazz) {
        if (intent == null) return null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return intent.getSerializableExtra(key, clazz);
        }
        Serializable value = intent.getSerializableExtra(key);
        return clazz.isInstance(value) ? clazz.cast(value) : null;
    }

    /**
     * Safely decodes and downscales a picked logo image from a content Uri on Android 7–16+
     * without deprecated MediaStore.getBitmap or OutOfMemoryError on high-MP photos.
     */
    public static Bitmap decodeSampledBitmap(ComponentActivity activity, Uri uri, int maxDimPx) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream is = activity.getContentResolver().openInputStream(uri)) {
            if (is == null) return null;
            BitmapFactory.decodeStream(is, null, bounds);
        }

        int sampleSize = 1;
        while ((bounds.outWidth / sampleSize) > maxDimPx || (bounds.outHeight / sampleSize) > maxDimPx) {
            sampleSize *= 2;
        }

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sampleSize;
        Bitmap decoded;
        try (InputStream is = activity.getContentResolver().openInputStream(uri)) {
            if (is == null) return null;
            decoded = BitmapFactory.decodeStream(is, null, opts);
        }
        if (decoded == null) return null;

        int w = decoded.getWidth();
        int h = decoded.getHeight();
        if (w <= maxDimPx && h <= maxDimPx) return decoded;

        float scale = Math.min((float) maxDimPx / w, (float) maxDimPx / h);
        int targetW = Math.max(1, Math.round(w * scale));
        int targetH = Math.max(1, Math.round(h * scale));
        Bitmap scaled = Bitmap.createScaledBitmap(decoded, targetW, targetH, true);
        if (scaled != decoded) decoded.recycle();
        return scaled;
    }

    /**
     * Compresses a bitmap to PNG/JPEG bytes small enough for Firestore and SharedPreferences.
     */
    public static byte[] compressLogoBytes(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 85, baos);
        byte[] bytes = baos.toByteArray();
        if (bytes.length > 250_000) {
            baos.reset();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 78, baos);
            bytes = baos.toByteArray();
        }
        return bytes;
    }
}
