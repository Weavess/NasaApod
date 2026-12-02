package com.example.nasaapod;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.nasaapod.business.FavouritesManager;
import com.example.nasaapod.util.Prefs;

/**
 * Home screen. Greets the user by name (saved with SharedPreferences), shows how many
 * images are saved, and links to the search screen.
 *
 * @author YOUR NAME
 * @version 1.0
 */
public class MainActivity extends BaseActivity {

    private EditText nameInput;
    private TextView welcomeText;
    private TextView savedCountText;
    private SharedPreferences prefs;
    private FavouritesManager favourites;

    /**
     * Builds the screen and restores the saved name.
     *
     * @param savedInstanceState saved state, or null
     */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setupNavigation();

        prefs = getSharedPreferences(Prefs.FILE, MODE_PRIVATE);
        favourites = new FavouritesManager(this);

        nameInput = findViewById(R.id.name_input);
        welcomeText = findViewById(R.id.welcome_text);
        savedCountText = findViewById(R.id.saved_count_text);
        Button saveNameButton = findViewById(R.id.save_name_button);
        Button searchButton = findViewById(R.id.go_search_button);
        Button favouritesButton = findViewById(R.id.go_favourites_button);

        String savedName = prefs.getString(Prefs.KEY_USER_NAME, "");
        nameInput.setText(savedName);
        updateWelcome(savedName);

        saveNameButton.setOnClickListener(v -> saveName());
        searchButton.setOnClickListener(v ->
                startActivity(new Intent(this, SearchActivity.class)));
        favouritesButton.setOnClickListener(v ->
                startActivity(new Intent(this, FavouritesActivity.class)));
    }

    /** Refreshes the saved-image count whenever the screen comes back into view. */
    @Override
    protected void onResume() {
        super.onResume();
        int count = (int) favourites.count();
        savedCountText.setText(getResources().getQuantityString(
                R.plurals.saved_images_count, count, count));
    }

    /** Validates and stores the name typed in the EditText, then confirms with a Toast. */
    private void saveName() {
        String name = nameInput.getText().toString().trim();
        if (name.isEmpty()) {
            nameInput.setError(getString(R.string.error_name_empty));
            return;
        }
        prefs.edit().putString(Prefs.KEY_USER_NAME, name).apply();
        updateWelcome(name);
        Toast.makeText(this, getString(R.string.name_saved, name), Toast.LENGTH_SHORT).show();
    }

    /**
     * Shows a greeting that includes the user's name if one is saved.
     *
     * @param name the user's name, possibly empty
     */
    private void updateWelcome(String name) {
        welcomeText.setText(name.isEmpty() ? getString(R.string.welcome_generic)
                : getString(R.string.welcome_named, name));
    }

    /** @return the help text for this screen */
    @Override
    protected int getHelpMessage() {
        return R.string.help_main;
    }
}
