package com.example.nasaapod.network;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.nasaapod.model.NasaImage;
import com.example.nasaapod.util.ImageStorage;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Downloads one APOD entry from the NASA API on a background thread, as the assignment
 * requires (AsyncTask).
 * <p>
 * The primary endpoint is the current science.nasa.gov WordPress API
 * (https://science.nasa.gov/wp-json/wp/v2/apod-basic/YYMMDD). The legacy
 * api.nasa.gov endpoint was taken offline on 1 December 2026.
 * <p>
 * Steps in {@link #doInBackground(String...)}:
 * <ol>
 *     <li>Call the API URL and read the JSON response.</li>
 *     <li>Turn the JSON into a {@link NasaImage}. If the API is down, read the same day from
 *     the APOD website with {@link ApodPageParser} instead.</li>
 *     <li>Download the picture itself (or the video thumbnail on video days).</li>
 * </ol>
 * Progress is reported with {@link #publishProgress(Object[])} so the screen's ProgressBar
 * moves, and the result is handed back to the screen through {@link Listener}.
 *
 * @author YOUR NAME
 * @version 1.0
 */
@SuppressWarnings("deprecation") // AsyncTask is required by the assignment.
public class ApodFetchTask extends AsyncTask<String, Integer, NasaImage> {

    /** Largest picture side to keep in memory, in pixels. */
    private static final int MAX_IMAGE_SIZE = 2048;
    /** Network timeout in milliseconds. */
    private static final int TIMEOUT_MS = 15000;

    /**
     * Callback implemented by the screen that started the task. All methods run on the
     * UI thread.
     */
    public interface Listener {
        /**
         * @param percent progress from 0 to 100
         */
        void onFetchProgress(int percent);

        /**
         * @param image  the downloaded details
         * @param bitmap the picture, or null if it could not be downloaded
         */
        void onFetchSuccess(@NonNull NasaImage image, @Nullable Bitmap bitmap);

        /**
         * @param message description of what went wrong
         */
        void onFetchFailed(@NonNull String message);
    }

    @Nullable
    private Listener listener;
    @Nullable
    private Bitmap bitmap;
    @NonNull
    private String errorMessage = "";

    /**
     * @param listener the screen to notify
     */
    public ApodFetchTask(@NonNull Listener listener) {
        this.listener = listener;
    }

    /**
     * Stops sending results to the screen. Call this when the Activity is destroyed so the
     * task does not keep it in memory.
     */
    public void detach() {
        listener = null;
    }

    /**
     * Runs on a background thread. Calls the NASA API first. If the API is down or refuses
     * the request (anything but a bad date), the same day is read from the APOD website.
     *
     * @param params params[0] is the full API URL including the date and API key;
     *               params[1] is the date in yyyy-MM-dd format, used for the fallback
     * @return the image, or null on failure (see {@link #errorMessage})
     */
    @Override
    protected NasaImage doInBackground(String... params) {
        String apiUrl = params[0];
        String date = params.length > 1 ? params[1] : null;
        String apiError = null;
        try {
            publishProgress(10);
            NasaImage image;
            String pictureUrl;
            try {
                JSONObject json = fetchApiJson(apiUrl);
                image = NasaImage.fromJson(json);
                // Prefer HD URL for the picture (new API puts the image in hdurl; old API put it in url).
                // Video days may have a thumbnail_url.
                if (image.hasHdUrl()) {
                    pictureUrl = image.getHdUrl();
                } else if (image.isImage()) {
                    pictureUrl = image.getUrl();
                } else {
                    pictureUrl = json.optString("thumbnail_url", "");
                }
            } catch (ApiException | IOException e) {
                boolean badDate = e instanceof ApiException
                        && ((ApiException) e).code == HttpURLConnection.HTTP_BAD_REQUEST;
                if (badDate || date == null) {
                    errorMessage = describe(e);
                    return null;
                }
                apiError = describe(e);
                image = ApodPageParser.parse(readText(ApodPageParser.pageUrl(date)), date);
                pictureUrl = image.isImage() ? image.getUrl() : "";
            }
            publishProgress(60);

            if (!pictureUrl.isEmpty() && !isCancelled()) {
                bitmap = downloadBitmap(pictureUrl);
            }
            publishProgress(100);
            return image;
        } catch (IOException | JSONException | RuntimeException e) {
            // If the website fallback failed too, the API's error is the more useful one.
            errorMessage = apiError != null ? apiError : describe(e);
            return null;
        }
    }

    /**
     * Calls the NASA API and returns its JSON.
     *
     * @param apiUrl full API URL
     * @return the parsed response
     * @throws ApiException  if NASA answers with an error status
     * @throws IOException   on network errors
     * @throws JSONException if a successful response isn't valid JSON
     */
    @NonNull
    private JSONObject fetchApiJson(@NonNull String apiUrl)
            throws ApiException, IOException, JSONException {
        HttpURLConnection connection = open(apiUrl);
        try {
            int code = connection.getResponseCode();
            InputStream stream = code >= 400 ? connection.getErrorStream()
                    : connection.getInputStream();
            String body = stream == null ? ""
                    : new String(readAll(stream), StandardCharsets.UTF_8);
            publishProgress(40);
            if (code != HttpURLConnection.HTTP_OK) {
                throw new ApiException(code, parseError(body, code));
            }
            return new JSONObject(body);
        } finally {
            connection.disconnect();
        }
    }

    /**
     * Downloads a web page as text.
     *
     * @param address page URL
     * @return the page's HTML
     * @throws IOException on network errors or an error status
     */
    @NonNull
    private static String readText(@NonNull String address) throws IOException {
        HttpURLConnection connection = open(address);
        try (InputStream in = connection.getInputStream()) {
            return new String(readAll(in), StandardCharsets.UTF_8);
        } finally {
            connection.disconnect();
        }
    }

    /**
     * Opens a connection with the app's timeouts.
     *
     * @param address URL to open
     * @return the connection
     * @throws IOException if the URL can't be opened
     */
    @NonNull
    private static HttpURLConnection open(@NonNull String address) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        return connection;
    }

    /**
     * @param e an exception
     * @return its message, or its class name when it has no message
     */
    @NonNull
    private static String describe(@NonNull Exception e) {
        return e.getLocalizedMessage() == null ? e.toString() : e.getLocalizedMessage();
    }

    /** An error status returned by the NASA API. */
    private static class ApiException extends Exception {
        private static final long serialVersionUID = 1L;
        /** HTTP status code. */
        final int code;

        /**
         * @param code    HTTP status code
         * @param message message to show the user
         */
        ApiException(int code, String message) {
            super(message);
            this.code = code;
        }
    }

    /**
     * Runs on the UI thread whenever {@link #publishProgress(Object[])} is called.
     *
     * @param values values[0] is the percentage
     */
    @Override
    protected void onProgressUpdate(Integer... values) {
        if (listener != null) {
            listener.onFetchProgress(values[0]);
        }
    }

    /**
     * Runs on the UI thread after the download finishes.
     *
     * @param image the result of doInBackground
     */
    @Override
    protected void onPostExecute(NasaImage image) {
        if (listener == null) {
            return;
        }
        if (image == null) {
            listener.onFetchFailed(errorMessage);
        } else {
            listener.onFetchSuccess(image, bitmap);
        }
    }

    /**
     * Downloads and decodes a picture, shrinking very large ones.
     *
     * @param address picture URL
     * @return the bitmap, or null if it couldn't be decoded
     * @throws IOException on network errors
     */
    @Nullable
    private Bitmap downloadBitmap(@NonNull String address) throws IOException {
        HttpURLConnection connection = open(address);
        try (InputStream in = connection.getInputStream()) {
            byte[] data = readAll(in);
            publishProgress(85);
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(data, 0, data.length, options);
            options.inSampleSize = ImageStorage.calculateSampleSize(
                    options.outWidth, options.outHeight, MAX_IMAGE_SIZE);
            options.inJustDecodeBounds = false;
            return BitmapFactory.decodeByteArray(data, 0, data.length, options);
        } finally {
            connection.disconnect();
        }
    }

    /**
     * Pulls a readable message out of an error response. NASA uses two formats:
     * {"code":400,"msg":"..."} and {"error":{"code":"...","message":"..."}}.
     *
     * @param body response body
     * @param code HTTP status code
     * @return a message to show the user
     */
    @NonNull
    private static String parseError(@NonNull String body, int code) {
        try {
            JSONObject json = new JSONObject(body);
            String msg = json.optString("msg", "");
            if (msg.isEmpty() && json.has("error")) {
                msg = json.getJSONObject("error").optString("message", "");
            }
            if (!msg.isEmpty()) {
                return msg;
            }
        } catch (JSONException ignored) {
            // Not JSON; fall through to the HTTP code.
        }
        return "HTTP " + code;
    }

    /**
     * Reads a stream to the end.
     *
     * @param in the stream
     * @return all bytes read
     * @throws IOException on read errors
     */
    @NonNull
    private static byte[] readAll(@NonNull InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }
}
