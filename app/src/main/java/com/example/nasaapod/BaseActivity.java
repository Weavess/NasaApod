package com.example.nasaapod;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.SystemBarStyle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.navigation.NavigationView;

/**
 * Parent class of every screen in the app.
 * <p>
 * It holds the code every Activity needs, so it is written once instead of five times:
 * <ul>
 *     <li>the Toolbar with icons for each Activity and a Help item,</li>
 *     <li>the NavigationDrawer, whose header shows the Activity title and version number,</li>
 *     <li>the Help AlertDialog (each subclass supplies its own instructions).</li>
 * </ul>
 * Subclasses call {@link #setupNavigation()} right after {@code setContentView()} and
 * implement {@link #getHelpMessage()}.
 *
 * @author YOUR NAME
 * @version 1.0
 */
public abstract class BaseActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    /** The drawer that slides in from the left. */
    protected DrawerLayout drawerLayout;

    /**
     * Turns on edge-to-edge drawing with light status bar icons (they sit on the
     * coloured Toolbar).
     *
     * @param savedInstanceState saved state, or null
     */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        super.onCreate(savedInstanceState);
    }

    /**
     * Connects the Toolbar and NavigationDrawer in the current layout. The layout must
     * contain views with the ids toolbar, drawer_layout, nav_view and main_content.
     */
    protected void setupNavigation() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        String version = getString(R.string.version_format, getVersionName());
        if (getSupportActionBar() != null) {
            getSupportActionBar().setSubtitle(version);
        }

        drawerLayout = findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.open_drawer, R.string.close_drawer);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        NavigationView navView = findViewById(R.id.nav_view);
        navView.setNavigationItemSelectedListener(this);
        View header = navView.getHeaderView(0);
        ((TextView) header.findViewById(R.id.nav_header_title)).setText(getTitle());
        ((TextView) header.findViewById(R.id.nav_header_version)).setText(version);

        // The Back button closes the drawer first if it is open.
        OnBackPressedCallback closeDrawer = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                drawerLayout.closeDrawer(GravityCompat.START);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, closeDrawer);
        drawerLayout.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerOpened(@NonNull View drawerView) {
                closeDrawer.setEnabled(true);
            }

            @Override
            public void onDrawerClosed(@NonNull View drawerView) {
                closeDrawer.setEnabled(false);
            }
        });

        // Keep the Toolbar below the status bar and content above the navigation bar/keyboard.
        View content = findViewById(R.id.main_content);
        ViewCompat.setOnApplyWindowInsetsListener(content, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime());
            toolbar.setPadding(toolbar.getPaddingLeft(), bars.top,
                    toolbar.getPaddingRight(), toolbar.getPaddingBottom());
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            return insets;
        });
    }

    /**
     * Each Activity supplies the instructions shown in its Help dialog.
     *
     * @return string resource id of the help text
     */
    @StringRes
    protected abstract int getHelpMessage();

    /**
     * Adds the Toolbar icons.
     *
     * @param menu the Toolbar menu
     * @return true to show the menu
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
        return true;
    }

    /**
     * Handles a click on a Toolbar icon.
     *
     * @param item the clicked item
     * @return true if handled
     */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        return handleMenuItem(item.getItemId()) || super.onOptionsItemSelected(item);
    }

    /**
     * Handles a click on a NavigationDrawer item.
     *
     * @param item the clicked item
     * @return true if handled
     */
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        drawerLayout.closeDrawer(GravityCompat.START);
        return handleMenuItem(item.getItemId());
    }

    /**
     * Shared logic for Toolbar and drawer: open another Activity or show Help.
     * Uses if/else because resource ids are not final constants, so switch can't be used.
     *
     * @param id the menu item id
     * @return true if handled
     */
    private boolean handleMenuItem(int id) {
        Class<?> target;
        if (id == R.id.action_help) {
            showHelpDialog();
            return true;
        } else if (id == R.id.nav_home) {
            target = MainActivity.class;
        } else if (id == R.id.nav_search) {
            target = SearchActivity.class;
        } else if (id == R.id.nav_favourites) {
            target = FavouritesActivity.class;
        } else if (id == R.id.nav_settings) {
            target = SettingsActivity.class;
        } else {
            return false;
        }
        if (!target.equals(getClass())) {
            Intent intent = new Intent(this, target);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
        }
        return true;
    }

    /** Shows an AlertDialog explaining how to use the current screen. */
    protected void showHelpDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.help_title_format, getTitle()))
                .setMessage(getHelpMessage())
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    /**
     * Reads the version name from the app's build settings (versionName in build.gradle).
     *
     * @return the version name, e.g. "1.0"
     */
    @NonNull
    @SuppressWarnings("deprecation") // The non-deprecated overload needs API 33; minSdk is 28.
    protected String getVersionName() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            return info.versionName == null ? "1.0" : info.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "1.0";
        }
    }
}
