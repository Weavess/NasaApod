package com.example.nasaapod;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.nasaapod.adapter.NasaImageAdapter;
import com.example.nasaapod.business.FavouritesManager;
import com.example.nasaapod.fragments.ImageDetailsFragment;
import com.example.nasaapod.model.NasaImage;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/**
 * Favourites screen: a ListView of every saved image, loaded from the database.
 * <p>
 * Tapping an item shows its details in {@link ImageDetailsFragment}. On a phone the fragment
 * opens in {@link DetailsActivity}; on a tablet (layout-sw600dp) it appears beside the list.
 * Long-pressing an item, or pressing Delete in the details, removes it after confirmation.
 *
 * @author YOUR NAME
 * @version 1.0
 */
public class FavouritesActivity extends BaseActivity
        implements ImageDetailsFragment.OnDeleteRequestedListener {

    private static final String DETAILS_TAG = "details";

    private ListView listView;
    private TextView summaryText;
    private NasaImageAdapter adapter;
    private FavouritesManager favourites;
    /** True when the layout has room for the details beside the list. */
    private boolean isTablet;

    /**
     * Builds the screen.
     *
     * @param savedInstanceState saved state, or null
     */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favourites);
        setupNavigation();

        favourites = new FavouritesManager(this);
        isTablet = findViewById(R.id.details_frame) != null;

        listView = findViewById(R.id.favourites_list);
        summaryText = findViewById(R.id.summary_text);
        listView.setEmptyView(findViewById(R.id.empty_text));
        adapter = new NasaImageAdapter(this);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) ->
                showDetails(adapter.getItem(position)));
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            onDeleteRequested(adapter.getItem(position));
            return true;
        });
    }

    /** Reloads the list from the database each time the screen is shown. */
    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    /** Loads favourites from the database and updates the summary line. */
    private void refreshList() {
        List<NasaImage> images = favourites.getAll();
        adapter.setImages(images);
        summaryText.setText(buildSummary(images));
    }

    /**
     * Summarizes the saved collection: how many images and the range of dates they cover.
     * The list is sorted newest first, so the first item is the latest date.
     *
     * @param images saved images, newest first
     * @return the summary text
     */
    private String buildSummary(@NonNull List<NasaImage> images) {
        int count = images.size();
        String countText = getResources().getQuantityString(
                R.plurals.saved_images_count, count, count);
        if (count < 2) {
            return countText;
        }
        String newest = images.get(0).getDate();
        String oldest = images.get(count - 1).getDate();
        return countText + " · " + getString(R.string.date_range_format, oldest, newest);
    }

    /**
     * Shows the details of an image, beside the list on tablets or in a new screen on phones.
     *
     * @param image the image to show
     */
    private void showDetails(@NonNull NasaImage image) {
        if (isTablet) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.details_frame, ImageDetailsFragment.newInstance(image),
                            DETAILS_TAG)
                    .commit();
        } else {
            Intent intent = new Intent(this, DetailsActivity.class);
            intent.putExtras(image.toBundle());
            startActivity(intent);
        }
    }

    /**
     * Asks the user to confirm, then deletes the image.
     *
     * @param image the image to delete
     */
    @Override
    public void onDeleteRequested(@NonNull NasaImage image) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_confirm, image.getTitle()))
                .setPositiveButton(R.string.delete, (d, w) -> deleteImage(image))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /**
     * Deletes an image, removes its details panel if open, and confirms with a Snackbar.
     *
     * @param image the image to delete
     */
    private void deleteImage(@NonNull NasaImage image) {
        favourites.delete(image);
        Fragment details = getSupportFragmentManager().findFragmentByTag(DETAILS_TAG);
        if (details != null) {
            getSupportFragmentManager().beginTransaction().remove(details).commit();
        }
        refreshList();
        Snackbar.make(listView, getString(R.string.deleted_format, image.getTitle()),
                Snackbar.LENGTH_LONG).show();
    }

    /** @return the help text for this screen */
    @Override
    protected int getHelpMessage() {
        return R.string.help_favourites;
    }
}
