package com.example.nasaapod;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.nasaapod.business.FavouritesManager;
import com.example.nasaapod.model.NasaImage;
import com.example.nasaapod.network.ApodFetchTask;
import com.example.nasaapod.util.Links;
import com.example.nasaapod.util.Prefs;
import com.google.android.material.snackbar.Snackbar;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Search screen: the user picks a date with a DatePicker, the app downloads that day's
 * picture from NASA with an AsyncTask (showing a ProgressBar), and the user can save it.
 *
 * @author YOUR NAME
 * @version 1.0
 */
public class SearchActivity extends BaseActivity implements ApodFetchTask.Listener {

    /** NASA APOD API (new endpoint as of late 2026; old api.nasa.gov is offline after Dec 1, 2026).
     *  %1$s = YYMMDD date code (e.g. 260917 for 2026-09-17). No API key required. */
    private static final String API_URL =
            "https://science.nasa.gov/wp-json/wp/v2/apod-basic/%1$s";

    /** Date format the API expects. Locale.US so digits are never localized. */
    private final SimpleDateFormat apiFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    private final Calendar selectedDate = Calendar.getInstance();
    private SharedPreferences prefs;
    private FavouritesManager favourites;

    private TextView selectedDateText;
    private Button fetchButton;
    private ProgressBar progressBar;
    private View resultCard;
    private ImageView imageView;
    private TextView titleText;
    private TextView dateText;
    private TextView urlText;
    private TextView hdUrlText;
    private Button saveButton;

    @Nullable
    private ApodFetchTask task;
    @Nullable
    private NasaImage currentImage;
    @Nullable
    private Bitmap currentBitmap;

    /**
     * Builds the screen and restores the last date picked.
     *
     * @param savedInstanceState saved state, or null
     */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        setupNavigation();

        prefs = getSharedPreferences(Prefs.FILE, MODE_PRIVATE);
        favourites = new FavouritesManager(this);

        selectedDateText = findViewById(R.id.selected_date_text);
        fetchButton = findViewById(R.id.fetch_button);
        progressBar = findViewById(R.id.progress_bar);
        resultCard = findViewById(R.id.result_card);
        imageView = findViewById(R.id.apod_image);
        titleText = findViewById(R.id.apod_title);
        dateText = findViewById(R.id.apod_date);
        urlText = findViewById(R.id.apod_url);
        hdUrlText = findViewById(R.id.apod_hd_url);
        saveButton = findViewById(R.id.save_button);
        Button pickDateButton = findViewById(R.id.pick_date_button);

        Links.styleAsLink(urlText);
        Links.styleAsLink(hdUrlText);

        restoreLastDate();
        updateDateLabel();

        pickDateButton.setOnClickListener(v -> showDatePicker());
        fetchButton.setOnClickListener(v -> fetchImage());
        saveButton.setOnClickListener(v -> saveCurrentImage());
        urlText.setOnClickListener(v -> {
            if (currentImage != null) {
                Links.open(this, currentImage.getUrl());
            }
        });
        hdUrlText.setOnClickListener(v -> {
            if (currentImage != null) {
                Links.open(this, currentImage.getHdUrl());
            }
        });
    }

    /** Stops the download if the screen is closed, so the Activity isn't leaked. */
    @Override
    protected void onDestroy() {
        if (task != null) {
            task.detach();
            task.cancel(true);
        }
        super.onDestroy();
    }

    /** Loads the date saved in SharedPreferences the last time the app was used. */
    private void restoreLastDate() {
        String saved = prefs.getString(Prefs.KEY_LAST_DATE, null);
        if (saved == null) {
            return;
        }
        try {
            Date date = apiFormat.parse(saved);
            if (date != null) {
                selectedDate.setTime(date);
            }
        } catch (ParseException ignored) {
            // Keep today's date.
        }
    }

    /** Shows the chosen date in the user's language (e.g. "February 1, 2020" / "1 février 2020"). */
    private void updateDateLabel() {
        String formatted = DateFormat.getDateInstance(DateFormat.LONG)
                .format(selectedDate.getTime());
        selectedDateText.setText(getString(R.string.selected_date_format, formatted));
    }

    /**
     * Opens a DatePickerDialog. Dates are limited to the range NASA has pictures for:
     * June 16, 1995 to today.
     */
    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            selectedDate.set(year, month, day);
            updateDateLabel();
            prefs.edit().putString(Prefs.KEY_LAST_DATE,
                    apiFormat.format(selectedDate.getTime())).apply();
        }, selectedDate.get(Calendar.YEAR), selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH));

        Calendar firstApod = Calendar.getInstance();
        firstApod.set(1995, Calendar.JUNE, 16);
        dialog.getDatePicker().setMinDate(firstApod.getTimeInMillis());
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    /** Builds the API URL for the chosen date and starts the AsyncTask. */
    private void fetchImage() {
        String date = apiFormat.format(selectedDate.getTime());
        // Convert yyyy-MM-dd to YYMMDD for the new API path (e.g. 2026-09-17 -> 260917)
        String yymmdd = date.length() >= 10
                ? date.substring(2, 4) + date.substring(5, 7) + date.substring(8, 10)
                : date.replace("-", "");
        String url = String.format(Locale.US, API_URL, yymmdd);

        progressBar.setProgress(0);
        progressBar.setVisibility(View.VISIBLE);
        fetchButton.setEnabled(false);

        if (task != null) {
            task.detach();
            task.cancel(true);
        }
        task = new ApodFetchTask(this);
        task.execute(url, date);
    }

    /**
     * Moves the ProgressBar as the download advances.
     *
     * @param percent 0 to 100
     */
    @Override
    public void onFetchProgress(int percent) {
        progressBar.setProgress(percent);
    }

    /**
     * Shows the downloaded picture and its details.
     *
     * @param image  the details
     * @param bitmap the picture, or null
     */
    @Override
    public void onFetchSuccess(@NonNull NasaImage image, @Nullable Bitmap bitmap) {
        task = null;
        currentImage = image;
        currentBitmap = bitmap;
        progressBar.setVisibility(View.GONE);
        fetchButton.setEnabled(true);

        resultCard.setVisibility(View.VISIBLE);
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap);
        } else {
            imageView.setImageResource(R.drawable.ic_image_placeholder);
        }
        titleText.setText(image.getTitle());
        dateText.setText(getString(R.string.date_format, image.getDate()));
        urlText.setText(image.getUrl());
        hdUrlText.setVisibility(image.hasHdUrl() ? View.VISIBLE : View.GONE);
        if (!image.isImage()) {
            Toast.makeText(this, R.string.video_day, Toast.LENGTH_LONG).show();
        }
        updateSaveButton();
    }

    /**
     * Tells the user the download failed, with a Snackbar that can retry.
     *
     * @param message the error
     */
    @Override
    public void onFetchFailed(@NonNull String message) {
        task = null;
        progressBar.setVisibility(View.GONE);
        fetchButton.setEnabled(true);
        Snackbar.make(fetchButton, getString(R.string.fetch_failed, message),
                        Snackbar.LENGTH_LONG)
                .setAction(R.string.retry, v -> fetchImage())
                .show();
    }

    /** Disables the save button when the current picture is already a favourite. */
    private void updateSaveButton() {
        boolean saved = currentImage != null && favourites.isSaved(currentImage.getDate());
        saveButton.setEnabled(currentImage != null && !saved);
        saveButton.setText(saved ? R.string.already_saved : R.string.save_to_favourites);
    }

    /** Saves the current picture, then offers a Snackbar shortcut to the favourites list. */
    private void saveCurrentImage() {
        if (currentImage == null) {
            return;
        }
        if (favourites.save(currentImage, currentBitmap)) {
            Snackbar.make(saveButton, R.string.saved_snackbar, Snackbar.LENGTH_LONG)
                    .setAction(R.string.view, v ->
                            startActivity(new Intent(this, FavouritesActivity.class)))
                    .show();
        } else {
            Toast.makeText(this, R.string.already_saved, Toast.LENGTH_SHORT).show();
        }
        updateSaveButton();
    }

    /** @return the help text for this screen */
    @Override
    protected int getHelpMessage() {
        return R.string.help_search;
    }
}
