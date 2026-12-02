package com.example.nasaapod.fragments;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.nasaapod.R;
import com.example.nasaapod.model.NasaImage;
import com.example.nasaapod.util.ImageStorage;
import com.example.nasaapod.util.Links;

/**
 * Fragment showing everything about one saved image: the picture loaded from the device,
 * title, date, explanation, a link to the image and a link to the HD version.
 * <p>
 * It is reused in two places: beside the list on tablets ({@code FavouritesActivity}) and
 * full-screen on phones ({@code DetailsActivity}). The host Activity must implement
 * {@link OnDeleteRequestedListener} to handle the Delete button.
 *
 * @author YOUR NAME
 * @version 1.0
 */
public class ImageDetailsFragment extends Fragment {

    /** Largest side, in pixels, when loading the saved picture. */
    private static final int DETAIL_IMAGE_SIZE = 1600;

    /** Implemented by the Activity hosting this fragment. */
    public interface OnDeleteRequestedListener {
        /**
         * Called when the user presses Delete.
         *
         * @param image the image being shown
         */
        void onDeleteRequested(@NonNull NasaImage image);
    }

    /**
     * Creates a fragment for the given image.
     *
     * @param image the image to show
     * @return the fragment, with the image stored in its arguments
     */
    @NonNull
    public static ImageDetailsFragment newInstance(@NonNull NasaImage image) {
        ImageDetailsFragment fragment = new ImageDetailsFragment();
        fragment.setArguments(image.toBundle());
        return fragment;
    }

    /**
     * Inflates the layout and fills it with the image's details.
     *
     * @param inflater           layout inflater
     * @param container          parent view
     * @param savedInstanceState saved state, or null
     * @return the fragment's view
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_image_details, container, false);
        NasaImage image = NasaImage.fromBundle(requireArguments());

        ImageView imageView = view.findViewById(R.id.detail_image);
        TextView noImageText = view.findViewById(R.id.detail_no_image);
        TextView title = view.findViewById(R.id.detail_title);
        TextView date = view.findViewById(R.id.detail_date);
        TextView explanation = view.findViewById(R.id.detail_explanation);
        TextView url = view.findViewById(R.id.detail_url);
        TextView hdUrl = view.findViewById(R.id.detail_hd_url);
        Button deleteButton = view.findViewById(R.id.detail_delete_button);

        Bitmap bitmap = ImageStorage.load(requireContext(), image.getFileName(),
                DETAIL_IMAGE_SIZE);
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap);
        } else {
            imageView.setVisibility(View.GONE);
            noImageText.setVisibility(View.VISIBLE);
        }

        title.setText(image.getTitle());
        date.setText(getString(R.string.date_format, image.getDate()));
        explanation.setText(image.getExplanation());
        url.setText(image.getUrl());
        Links.styleAsLink(url);
        Links.styleAsLink(hdUrl);
        url.setOnClickListener(v -> Links.open(requireContext(), image.getUrl()));
        hdUrl.setVisibility(image.hasHdUrl() ? View.VISIBLE : View.GONE);
        hdUrl.setOnClickListener(v -> Links.open(requireContext(), image.getHdUrl()));

        deleteButton.setOnClickListener(v -> {
            if (getActivity() instanceof OnDeleteRequestedListener) {
                ((OnDeleteRequestedListener) getActivity()).onDeleteRequested(image);
            }
        });
        return view;
    }
}
