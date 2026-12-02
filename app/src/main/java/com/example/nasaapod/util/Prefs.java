package com.example.nasaapod.util;

/**
 * Names used with SharedPreferences, kept in one place so every screen uses the same keys.
 *
 * @author YOUR NAME
 * @version 1.0
 */
public final class Prefs {

    /** Name of the SharedPreferences file. */
    public static final String FILE = "NasaApodPrefs";
    /** The user's name, shown on the home screen. */
    public static final String KEY_USER_NAME = "user_name";
    /** Last date picked on the search screen (yyyy-MM-dd). */
    public static final String KEY_LAST_DATE = "last_date";
    /** The user's own NASA API key. */
    public static final String KEY_API_KEY = "api_key";
    /** Key supplied with the assignment, used until the user enters their own. */
    public static final String DEFAULT_API_KEY = "DgPLcIlnmN0Cwrzcg3e9NraFaYLIDI68Ysc6Zh3d";

    /** Constants only; not meant to be instantiated. */
    private Prefs() {
    }
}
