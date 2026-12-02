package com.example.nasaapod;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.nasaapod.business.FavouritesManager;
import com.example.nasaapod.fragments.ImageDetailsFragment;
import com.example.nasaapod.model.NasaImage;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Phone-only screen that hosts {@link ImageDetailsFragment} for one saved image.
 * The image is passed in the Intent extras (see {@link NasaImage#toBundle()}).
 *
 * @author YOUR NAME
 * @version 1.0
 */
public class DetailsActivity extends BaseActivity
        implements ImageDetailsFragment.OnDeleteRequestedListener {

    /**
     * Builds the screen and adds the fragment the first time.
     *
     * @param savedInstanceState saved state, or null
     */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);
        setupNavigation();

        Bundle extras = getIntent().getExtras();
        if (savedInstanceState == null && extras != null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.details_frame,
                            ImageDetailsFragment.newInstance(NasaImage.fromBundle(extras)))
                    .commit();
        }
    }

    /**
     * Confirms, deletes the image and returns to the favourites list.
     *
     * @param image the image to delete
     */
    @Override
    public void onDeleteRequested(@NonNull NasaImage image) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_confirm, image.getTitle()))
                .setPositiveButton(R.string.delete, (d, w) -> {
                    new FavouritesManager(this).delete(image);
                    Toast.makeText(this, getString(R.string.deleted_format, image.getTitle()),
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /** @return the help text for this screen */
    @Override
    protected int getHelpMessage() {
        return R.string.help_details;
    }
}
