package com.example.nasaapod.network;

import androidx.annotation.NonNull;

import com.example.nasaapod.model.NasaImage;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads an APOD entry from the Astronomy Picture of the Day website
 * (https://apod.nasa.gov/apod/apYYMMDD.html).
 * <p>
 * The website is where NASA's API gets its data, and it stays up when api.nasa.gov is
 * overloaded. {@link ApodFetchTask} uses this class only when the API call fails.
 *
 * @author YOUR NAME
 * @version 1.0
 */
public final class ApodPageParser {

    /** Folder that holds every APOD page and image. */
    public static final String BASE_URL = "https://apod.nasa.gov/apod/";

    private static final int FLAGS = Pattern.CASE_INSENSITIVE | Pattern.DOTALL;
    /** Page title, e.g. "APOD: 2020 February 1 - Apollo 14 Heads for Home". */
    private static final Pattern TITLE =
            Pattern.compile("<title>\\s*APOD:[^-]*-\\s*(.*?)\\s*</title>", FLAGS);
    /** The full-size picture is linked from the image shown on the page. */
    private static final Pattern HD_LINK = Pattern.compile("<a\\s+href=\"(image/[^\"]+)\"", FLAGS);
    private static final Pattern IMAGE = Pattern.compile("<img\\s[^>]*?src=\"(image/[^\"]+)\"", FLAGS);
    /** Video days embed a player instead of an image. */
    private static final Pattern VIDEO = Pattern.compile("<iframe\\s[^>]*?src=\"([^\"]+)\"", FLAGS);
    private static final Pattern EXPLANATION =
            Pattern.compile("<b>\\s*Explanation:?\\s*</b>(.*?)(?:<p>|<center>)", FLAGS);

    /** Constants and static methods only; not meant to be instantiated. */
    private ApodPageParser() {
    }

    /**
     * Builds the page address for a date.
     *
     * @param date date in yyyy-MM-dd format
     * @return e.g. https://apod.nasa.gov/apod/ap200201.html for 2020-02-01
     */
    @NonNull
    public static String pageUrl(@NonNull String date) {
        String[] parts = date.split("-");
        return BASE_URL + "ap" + parts[0].substring(2) + parts[1] + parts[2] + ".html";
    }

    /**
     * Extracts the picture details from a downloaded APOD page.
     *
     * @param html the page's HTML
     * @param date the date the page belongs to, in yyyy-MM-dd format
     * @return the image details
     * @throws IllegalArgumentException if the page has neither an image nor a video
     */
    @NonNull
    public static NasaImage parse(@NonNull String html, @NonNull String date) {
        String title = clean(find(TITLE, html));
        String explanation = clean(find(EXPLANATION, html));

        String image = find(IMAGE, html);
        if (!image.isEmpty()) {
            String hd = find(HD_LINK, html);
            return new NasaImage(-1, date, title, explanation, BASE_URL + image,
                    hd.isEmpty() ? "" : BASE_URL + hd, NasaImage.MEDIA_IMAGE, null);
        }

        String video = find(VIDEO, html);
        if (!video.isEmpty()) {
            if (video.startsWith("//")) {
                video = "https:" + video;
            }
            return new NasaImage(-1, date, title, explanation, video, "", "video", null);
        }
        throw new IllegalArgumentException("No picture found on the APOD page for " + date);
    }

    /**
     * @param pattern pattern with one group
     * @param html    text to search
     * @return the first group of the first match, or "" if there is none
     */
    @NonNull
    private static String find(@NonNull Pattern pattern, @NonNull String html) {
        Matcher matcher = pattern.matcher(html);
        return matcher.find() ? matcher.group(1) : "";
    }

    /**
     * Turns an HTML fragment into plain text: removes tags, decodes the common entities and
     * collapses line breaks and repeated spaces.
     *
     * @param fragment HTML fragment
     * @return plain text
     */
    @NonNull
    static String clean(@NonNull String fragment) {
        String text = fragment.replaceAll("<[^>]+>", " ")
                .replace("&nbsp;", " ")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&");
        return text.replaceAll("\\s+", " ").trim();
    }
}
