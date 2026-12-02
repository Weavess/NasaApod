package com.example.nasaapod.util;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.net.Uri;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.nasaapod.R;

/**
 * Helpers for showing and opening web links.
 *
 * @author YOUR NAME
 * @version 1.0
 */
public final class Links {

    /** Utility class; not meant to be instantiated. */
    private Links() {
    }

    /**
     * Opens a URL in the device's web browser.
     *
     * @param context any context
     * @param url     the address to open
     */
    public static void open(@NonNull Context context, @Nullable String url) {
        if (TextUtils.isEmpty(url)) {
            Toast.makeText(context, R.string.no_link, Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, R.string.no_browser, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Underlines a TextView so it looks like a link.
     *
     * @param textView the view to style
     */
    public static void styleAsLink(@NonNull TextView textView) {
        textView.setPaintFlags(textView.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
    }
}
