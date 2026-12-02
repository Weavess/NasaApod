package com.example.nasaapod;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.nasaapod.business.FavouritesManager;
import com.example.nasaapod.util.Links;
import com.example.nasaapod.util.Prefs;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

/**
 * Settings screen: lets the user enter their own NASA API key (saved in SharedPreferences),
 * open the page where keys are issued, and delete every saved image.
 *
 * @author YOUR NAME
 * @version 1.0
 */
public class SettingsActivity extends BaseActivity {

    private static final String API_SIGNUP_URL = "https://api.nasa.gov/";

    private EditText apiKeyInput;
    private SharedPreferences prefs;

    /**
     * Builds the screen and shows the stored API key.
     *
     * @param savedInstanceState saved state, or null
     */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        setupNavigation();

        prefs = getSharedPreferences(Prefs.FILE, MODE_PRIVATE);
        apiKeyInput = findViewById(R.id.api_key_input);
        apiKeyInput.setText(prefs.getString(Prefs.KEY_API_KEY, ""));

        Button saveKeyButton = findViewById(R.id.save_key_button);
        Button getKeyButton = findViewById(R.id.get_key_button);
        Button clearAllButton = findViewById(R.id.clear_all_button);

        saveKeyButton.setOnClickListener(v -> saveApiKey());
        getKeyButton.setOnClickListener(v -> Links.open(this, API_SIGNUP_URL));
        clearAllButton.setOnClickListener(v -> confirmClearAll());
    }

    /** Saves the typed key; an empty box means "go back to the default key". */
    private void saveApiKey() {
        String key = apiKeyInput.getText().toString().trim();
        if (key.isEmpty()) {
            prefs.edit().remove(Prefs.KEY_API_KEY).apply();
            Toast.makeText(this, R.string.api_key_reset, Toast.LENGTH_SHORT).show();
        } else {
            prefs.edit().putString(Prefs.KEY_API_KEY, key).apply();
            Toast.makeText(this, R.string.api_key_saved, Toast.LENGTH_SHORT).show();
        }
    }

    /** Asks for confirmation, then deletes every favourite. */
    private void confirmClearAll() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.clear_all)
                .setMessage(R.string.clear_all_confirm)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    int deleted = new FavouritesManager(this).deleteAll();
                    Snackbar.make(apiKeyInput, getResources().getQuantityString(
                                    R.plurals.deleted_count, deleted, deleted),
                            Snackbar.LENGTH_LONG).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /** @return the help text for this screen */
    @Override
    protected int getHelpMessage() {
        return R.string.help_settings;
    }
}
