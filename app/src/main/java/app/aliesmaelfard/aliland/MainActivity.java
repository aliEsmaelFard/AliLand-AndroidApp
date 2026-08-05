package app.aliesmaelfard.aliland;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;

import app.aliesmaelfard.aliland.Api.AdUrlRetrofitClient;
import app.aliesmaelfard.aliland.Fragments.ArticlesFragment;
import app.aliesmaelfard.aliland.Fragments.FavoriteArticlesFragment;
import app.aliesmaelfard.aliland.Fragments.AboutUsFragment;
import app.aliesmaelfard.aliland.Models.AdUrlModel;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNavigationView = findViewById(R.id.bottomNavigation);

        // Check internet at start
        if (!isInternetAvailable()) {
            showNoInternetMessage();
        }

        // Open first page when app starts
        loadFragment(new ArticlesFragment());

        bottomNavigationView.setOnItemSelectedListener(item -> {
            // Optional: block navigation if no internet
            if (!isInternetAvailable()) {
                showNoInternetMessage();
                return false;
            }

            Fragment selectedFragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_articles) {
                selectedFragment = new ArticlesFragment();
            } else if (id == R.id.nav_favorites) {
                selectedFragment = new FavoriteArticlesFragment();
            } else if (id == R.id.nav_browser) {
                selectedFragment = new AboutUsFragment();
            }

            if (selectedFragment != null) {
                animateNavigation(item);
                loadFragment(selectedFragment);
                return true;
            }
            return false;
        });



    }

    private boolean isInternetAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        NetworkCapabilities capabilities = cm.getNetworkCapabilities(cm.getActiveNetwork());
        if (capabilities == null) return false;

        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    private void showNoInternetMessage() {
        // Simple Toast
        // Toast.makeText(this, "اتصال اینترنت برقرار نیست", Toast.LENGTH_LONG).show();

        // Better: Snackbar
        View root = findViewById(android.R.id.content);
        Snackbar.make(root, "اتصال به اینترنت برقرار نیست", Snackbar.LENGTH_INDEFINITE)
                .setAction("تلاش مجدد", v -> {
                    if (isInternetAvailable()) {
                        loadFragment(new ArticlesFragment());
                    } else {
                        showNoInternetMessage();
                    }
                })
                .show();
    }

    private void animateNavigation(MenuItem item) {
        View view = findViewById(R.id.bottomNavigation);
        if (view != null) {
            view.animate()
                    .scaleX(1.1f)
                    .scaleY(1.1f)
                    .setDuration(120)
                    .withEndAction(() -> {
                        view.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(120);
                    });
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}