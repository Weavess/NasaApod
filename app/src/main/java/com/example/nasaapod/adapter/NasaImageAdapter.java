package com.example.nasaapod.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.LruCache;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.nasaapod.R;
import com.example.nasaapod.model.NasaImage;
import com.example.nasaapod.util.ImageStorage;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter that turns the list of saved images into rows for the ListView: a thumbnail,
 * the title and the date. Thumbnails are cached so scrolling stays smooth.
 *
 * @author YOUR NAME
 * @version 1.0
 */
public class NasaImageAdapter extends BaseAdapter {

    /** Thumbnail size in pixels. */
    private static final int THUMB_SIZE = 160;

    private final Context context;
    private final LayoutInflater inflater;
    private final List<NasaImage> images = new ArrayList<>();
    private final LruCache<String, Bitmap> thumbnails = new LruCache<>(30);

    /**
     * @param context the Activity showing the list
     */
    public NasaImageAdapter(@NonNull Context context) {
        this.context = context;
        this.inflater = LayoutInflater.from(context);
    }

    /**
     * Replaces the rows shown and redraws the list.
     *
     * @param newImages the images to show
     */
    public void setImages(@NonNull List<NasaImage> newImages) {
        images.clear();
        images.addAll(newImages);
        notifyDataSetChanged();
    }

    /** @return number of rows */
    @Override
    public int getCount() {
        return images.size();
    }

    /**
     * @param position row number
     * @return the image in that row
     */
    @Override
    public NasaImage getItem(int position) {
        return images.get(position);
    }

    /**
     * @param position row number
     * @return the database id of that row
     */
    @Override
    public long getItemId(int position) {
        return images.get(position).getId();
    }

    /**
     * Builds (or reuses) the view for one row.
     *
     * @param position    row number
     * @param convertView an old row to reuse, or null
     * @param parent      the ListView
     * @return the row view
     */
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.list_item_image, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        NasaImage image = getItem(position);
        holder.title.setText(image.getTitle());
        holder.date.setText(image.getDate());

        Bitmap thumb = null;
        String fileName = image.getFileName();
        if (fileName != null) {
            thumb = thumbnails.get(fileName);
            if (thumb == null) {
                thumb = ImageStorage.load(context, fileName, THUMB_SIZE);
                if (thumb != null) {
                    thumbnails.put(fileName, thumb);
                }
            }
        }
        if (thumb != null) {
            holder.thumbnail.setImageBitmap(thumb);
        } else {
            holder.thumbnail.setImageResource(R.drawable.ic_image_placeholder);
        }
        return convertView;
    }

    /** Holds the views of one row so findViewById runs only once per row. */
    private static class ViewHolder {
        final ImageView thumbnail;
        final TextView title;
        final TextView date;

        /**
         * @param row the inflated row
         */
        ViewHolder(View row) {
            thumbnail = row.findViewById(R.id.item_thumbnail);
            title = row.findViewById(R.id.item_title);
            date = row.findViewById(R.id.item_date);
        }
    }
}
