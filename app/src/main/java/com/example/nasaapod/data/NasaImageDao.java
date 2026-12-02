package com.example.nasaapod.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.NonNull;

import com.example.nasaapod.model.NasaImage;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (data layer). This is the only class that runs SQL against the
 * SavedImages table; the rest of the app goes through it.
 *
 * @author YOUR NAME
 * @version 1.0
 */
public class NasaImageDao {

    private final DatabaseHelper helper;

    /**
     * @param context any context
     */
    public NasaImageDao(@NonNull Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    /**
     * Inserts an image row.
     *
     * @param image the image to store
     * @return the new row id, or -1 if a row for that date already exists
     */
    public long insert(@NonNull NasaImage image) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_DATE, image.getDate());
        values.put(DatabaseHelper.COL_TITLE, image.getTitle());
        values.put(DatabaseHelper.COL_EXPLANATION, image.getExplanation());
        values.put(DatabaseHelper.COL_URL, image.getUrl());
        values.put(DatabaseHelper.COL_HD_URL, image.getHdUrl());
        values.put(DatabaseHelper.COL_MEDIA_TYPE, image.getMediaType());
        values.put(DatabaseHelper.COL_FILE_NAME, image.getFileName());
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.insertWithOnConflict(DatabaseHelper.TABLE_IMAGES, null, values,
                SQLiteDatabase.CONFLICT_IGNORE);
    }

    /**
     * Loads every saved image, newest date first.
     *
     * @return list of saved images (never null)
     */
    @NonNull
    public List<NasaImage> getAll() {
        List<NasaImage> images = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor c = db.query(DatabaseHelper.TABLE_IMAGES, null, null, null, null, null,
                DatabaseHelper.COL_DATE + " DESC")) {
            int idCol = c.getColumnIndexOrThrow(DatabaseHelper.COL_ID);
            int dateCol = c.getColumnIndexOrThrow(DatabaseHelper.COL_DATE);
            int titleCol = c.getColumnIndexOrThrow(DatabaseHelper.COL_TITLE);
            int explCol = c.getColumnIndexOrThrow(DatabaseHelper.COL_EXPLANATION);
            int urlCol = c.getColumnIndexOrThrow(DatabaseHelper.COL_URL);
            int hdCol = c.getColumnIndexOrThrow(DatabaseHelper.COL_HD_URL);
            int mediaCol = c.getColumnIndexOrThrow(DatabaseHelper.COL_MEDIA_TYPE);
            int fileCol = c.getColumnIndexOrThrow(DatabaseHelper.COL_FILE_NAME);
            while (c.moveToNext()) {
                images.add(new NasaImage(
                        c.getLong(idCol),
                        c.getString(dateCol),
                        c.getString(titleCol),
                        c.getString(explCol),
                        c.getString(urlCol),
                        c.getString(hdCol),
                        c.getString(mediaCol),
                        c.getString(fileCol)));
            }
        }
        return images;
    }

    /**
     * Checks whether an image for the given date is already saved.
     *
     * @param date date in yyyy-MM-dd format
     * @return true if a row exists for that date
     */
    public boolean existsForDate(@NonNull String date) {
        SQLiteDatabase db = helper.getReadableDatabase();
        long count = DatabaseUtils.queryNumEntries(db, DatabaseHelper.TABLE_IMAGES,
                DatabaseHelper.COL_DATE + " = ?", new String[]{date});
        return count > 0;
    }

    /**
     * @return the number of saved images
     */
    public long count() {
        return DatabaseUtils.queryNumEntries(helper.getReadableDatabase(),
                DatabaseHelper.TABLE_IMAGES);
    }

    /**
     * Deletes one image row.
     *
     * @param id row id
     * @return number of rows deleted (0 or 1)
     */
    public int delete(long id) {
        return helper.getWritableDatabase().delete(DatabaseHelper.TABLE_IMAGES,
                DatabaseHelper.COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    /**
     * Deletes every image row.
     *
     * @return number of rows deleted
     */
    public int deleteAll() {
        return helper.getWritableDatabase().delete(DatabaseHelper.TABLE_IMAGES, null, null);
    }
}
