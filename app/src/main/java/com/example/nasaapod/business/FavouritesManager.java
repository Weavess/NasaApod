package com.example.nasaapod.business;

import android.content.Context;
import android.graphics.Bitmap;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.nasaapod.data.NasaImageDao;
import com.example.nasaapod.model.NasaImage;
import com.example.nasaapod.util.ImageStorage;

import java.util.List;

/**
 * Business layer: the rules for saving and deleting favourite images.
 * <p>
 * A favourite is made of two parts that must stay in sync: a database row
 * ({@link NasaImageDao}) and an image file on the device ({@link ImageStorage}).
 * Activities only talk to this class, never to the database directly.
 *
 * @author YOUR NAME
 * @version 1.0
 */
public class FavouritesManager {

    private final Context appContext;
    private final NasaImageDao dao;

    /**
     * @param context any context
     */
    public FavouritesManager(@NonNull Context context) {
        appContext = context.getApplicationContext();
        dao = new NasaImageDao(appContext);
    }

    /**
     * @return every saved image, newest first
     */
    @NonNull
    public List<NasaImage> getAll() {
        return dao.getAll();
    }

    /**
     * @param date date in yyyy-MM-dd format
     * @return true if the picture for that date is already a favourite
     */
    public boolean isSaved(@NonNull String date) {
        return dao.existsForDate(date);
    }

    /**
     * @return number of saved favourites
     */
    public long count() {
        return dao.count();
    }

    /**
     * Saves an image: writes the picture to the device, then stores its details in the database.
     *
     * @param image  the image details
     * @param bitmap the downloaded picture, or null for video days
     * @return true if it was saved, false if that date was already saved
     */
    public boolean save(@NonNull NasaImage image, @Nullable Bitmap bitmap) {
        if (isSaved(image.getDate())) {
            return false;
        }
        if (bitmap != null) {
            String fileName = "apod_" + image.getDate() + ".jpg";
            if (ImageStorage.save(appContext, fileName, bitmap)) {
                image.setFileName(fileName);
            }
        }
        long id = dao.insert(image);
        image.setId(id);
        return id != -1;
    }

    /**
     * Deletes a favourite: removes the database row and the image file.
     *
     * @param image the image to delete
     * @return true if a row was deleted
     */
    public boolean delete(@NonNull NasaImage image) {
        ImageStorage.delete(appContext, image.getFileName());
        return dao.delete(image.getId()) > 0;
    }

    /**
     * Deletes every favourite and its file.
     *
     * @return number of favourites deleted
     */
    public int deleteAll() {
        for (NasaImage image : dao.getAll()) {
            ImageStorage.delete(appContext, image.getFileName());
        }
        return dao.deleteAll();
    }
}
