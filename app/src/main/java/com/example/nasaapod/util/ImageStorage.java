package com.example.nasaapod.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Data layer helper that saves, loads and deletes image files in the app's private storage
 * (the folder returned by {@link Context#getFilesDir()}).
 *
 * @author YOUR NAME
 * @version 1.0
 */
public final class ImageStorage {

    /** Utility class; not meant to be instantiated. */
    private ImageStorage() {
    }

    /**
     * Saves a bitmap as a JPEG file.
     *
     * @param context  any context
     * @param fileName name of the file to create (no folders)
     * @param bitmap   the picture to save
     * @return true if the file was written
     */
    public static boolean save(@NonNull Context context, @NonNull String fileName,
                               @NonNull Bitmap bitmap) {
        try (FileOutputStream out = context.openFileOutput(fileName, Context.MODE_PRIVATE)) {
            return bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Loads a saved image, scaled down so neither side is much larger than {@code maxSize}.
     * Scaling keeps memory use low when showing thumbnails in the list.
     *
     * @param context  any context
     * @param fileName name of the saved file
     * @param maxSize  largest width/height wanted, in pixels
     * @return the bitmap, or null if the file does not exist
     */
    @Nullable
    public static Bitmap load(@NonNull Context context, @Nullable String fileName, int maxSize) {
        if (fileName == null) {
            return null;
        }
        File file = new File(context.getFilesDir(), fileName);
        if (!file.exists()) {
            return null;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getAbsolutePath(), options);
        options.inSampleSize = calculateSampleSize(options.outWidth, options.outHeight, maxSize);
        options.inJustDecodeBounds = false;
        return BitmapFactory.decodeFile(file.getAbsolutePath(), options);
    }

    /**
     * Deletes a saved image file.
     *
     * @param context  any context
     * @param fileName name of the file
     * @return true if the file was deleted
     */
    public static boolean delete(@NonNull Context context, @Nullable String fileName) {
        return fileName != null && context.deleteFile(fileName);
    }

    /**
     * Works out how much to shrink an image while decoding it.
     *
     * @param width   original width
     * @param height  original height
     * @param maxSize target size
     * @return a power of two to pass as {@link BitmapFactory.Options#inSampleSize}
     */
    public static int calculateSampleSize(int width, int height, int maxSize) {
        int sample = 1;
        while (width / (sample * 2) >= maxSize || height / (sample * 2) >= maxSize) {
            sample *= 2;
        }
        return sample;
    }
}
