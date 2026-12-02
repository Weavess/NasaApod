package com.example.nasaapod.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.NonNull;

/**
 * Data layer: creates and upgrades the SQLite database that stores saved NASA images.
 * <p>
 * A single shared instance is used ({@link #getInstance(Context)}) so the whole app works
 * with one database connection.
 *
 * @author YOUR NAME
 * @version 1.0
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    /** File name of the database. */
    public static final String DATABASE_NAME = "NasaImagesDB";
    /** Increase this number whenever the table structure changes. */
    public static final int DATABASE_VERSION = 1;

    /** Table holding one row per saved APOD image. */
    public static final String TABLE_IMAGES = "SavedImages";
    /** Primary key column. */
    public static final String COL_ID = "_id";
    /** Date column (yyyy-MM-dd). Unique so the same day can't be saved twice. */
    public static final String COL_DATE = "date";
    /** Title column. */
    public static final String COL_TITLE = "title";
    /** Explanation column. */
    public static final String COL_EXPLANATION = "explanation";
    /** Normal resolution URL column. */
    public static final String COL_URL = "url";
    /** HD URL column. */
    public static final String COL_HD_URL = "hd_url";
    /** Media type column ("image" or "video"). */
    public static final String COL_MEDIA_TYPE = "media_type";
    /** Name of the image file saved on the device. */
    public static final String COL_FILE_NAME = "file_name";

    private static DatabaseHelper instance;

    /**
     * Private constructor; use {@link #getInstance(Context)}.
     *
     * @param context application context
     */
    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * Returns the shared database helper, creating it the first time.
     *
     * @param context any context; the application context is kept to avoid leaks
     * @return the shared helper
     */
    public static synchronized DatabaseHelper getInstance(@NonNull Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    /**
     * Creates the images table the first time the database is opened.
     *
     * @param db the database
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_IMAGES + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_DATE + " TEXT NOT NULL UNIQUE, "
                + COL_TITLE + " TEXT, "
                + COL_EXPLANATION + " TEXT, "
                + COL_URL + " TEXT, "
                + COL_HD_URL + " TEXT, "
                + COL_MEDIA_TYPE + " TEXT, "
                + COL_FILE_NAME + " TEXT)");
    }

    /**
     * Rebuilds the table when the version number increases.
     *
     * @param db         the database
     * @param oldVersion previous version
     * @param newVersion new version
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_IMAGES);
        onCreate(db);
    }
}
