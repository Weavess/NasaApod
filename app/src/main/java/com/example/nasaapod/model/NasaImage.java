package com.example.nasaapod.model;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import org.json.JSONException;
import org.json.JSONObject;

public class NasaImage {

    public static final String MEDIA_IMAGE = "image";

    private static final String KEY_ID = "id";
    private static final String KEY_DATE = "date";
    private static final String KEY_TITLE = "title";
    private static final String KEY_EXPLANATION = "explanation";
    private static final String KEY_URL = "url";
    private static final String KEY_HD_URL = "hdurl";
    private static final String KEY_MEDIA_TYPE = "media_type";
    private static final String KEY_FILE_NAME = "file_name";

    private long id = -1;
    private String date;
    private String title;
    private String explanation;
    private String url;
    private String hdUrl;
    private String mediaType;
    private String fileName;

    public NasaImage() {}

    public NasaImage(long id, String date, String title, String explanation, String url,
                     String hdUrl, String mediaType, String fileName) {
        this.id = id;
        this.date = date;
        this.title = title;
        this.explanation = explanation;
        this.url = url;
        this.hdUrl = hdUrl;
        this.mediaType = mediaType;
        this.fileName = fileName;
    }

    public static NasaImage fromJson(JSONObject json) throws JSONException {
        NasaImage image = new NasaImage();
        image.date = json.getString("date");
        image.title = json.optString("title", "");
        image.explanation = stripHtml(json.optString("explanation", ""));
        image.url = json.optString("url", "");
        image.hdUrl = json.optString("hdurl", "");
        image.mediaType = json.optString("media_type", MEDIA_IMAGE);
        return image;
    }

    private static String stripHtml(String html) {
        if (html == null || html.isEmpty()) {
            return "";
        }
        String text = html.replaceAll("<[^>]+>", " ");
        text = text.replace("&nbsp;", " ");
        text = text.replace("&quot;", "\"");
        text = text.replace("&#39;", "'");
        text = text.replace("&lt;", "<");
        text = text.replace("&gt;", ">");
        text = text.replace("&amp;", "&");
        return text.replaceAll("\\s+", " ").trim();
    }


    public Bundle toBundle() {
        Bundle bundle = new Bundle();
        bundle.putLong(KEY_ID, id);
        bundle.putString(KEY_DATE, date);
        bundle.putString(KEY_TITLE, title);
        bundle.putString(KEY_EXPLANATION, explanation);
        bundle.putString(KEY_URL, url);
        bundle.putString(KEY_HD_URL, hdUrl);
        bundle.putString(KEY_MEDIA_TYPE, mediaType);
        bundle.putString(KEY_FILE_NAME, fileName);
        return bundle;
    }

    public static NasaImage fromBundle(Bundle bundle) {
        return new NasaImage(
                bundle.getLong(KEY_ID, -1),
                bundle.getString(KEY_DATE, ""),
                bundle.getString(KEY_TITLE, ""),
                bundle.getString(KEY_EXPLANATION, ""),
                bundle.getString(KEY_URL, ""),
                bundle.getString(KEY_HD_URL, ""),
                bundle.getString(KEY_MEDIA_TYPE, MEDIA_IMAGE),
                bundle.getString(KEY_FILE_NAME));
    }

    public boolean isImage() { return MEDIA_IMAGE.equals(mediaType); }
    public boolean hasHdUrl() { return hdUrl != null && !hdUrl.isEmpty(); }
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getDate() { return date; }
    public String getTitle() { return title; }
    public String getExplanation() { return explanation; }
    public String getUrl() { return url; }
    public String getHdUrl() { return hdUrl; }
    public String getMediaType() { return mediaType; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
}
