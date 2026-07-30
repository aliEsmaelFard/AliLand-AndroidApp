package app.aliesmaelfard.aliland;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import app.aliesmaelfard.aliland.Fragments.ArticlesFragment;
import app.aliesmaelfard.aliland.Fragments.FavoriteArticlesFragment;
import app.aliesmaelfard.aliland.Fragments.WebViewFragment;


public class MainActivity extends AppCompatActivity {


    BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        bottomNavigationView = findViewById(R.id.bottomNavigation);


        // Open first page when app starts
        loadFragment(new ArticlesFragment());


        bottomNavigationView.setOnItemSelectedListener(item -> {

            Fragment selectedFragment = null;


            int id = item.getItemId();


            if(id == R.id.nav_articles){

                selectedFragment = new ArticlesFragment();

            }
            else if(id == R.id.nav_favorites){

                selectedFragment = new FavoriteArticlesFragment();

            }
            else if(id == R.id.nav_browser){

                selectedFragment = new WebViewFragment();

            }


            if(selectedFragment != null){

                animateNavigation(item);

                loadFragment(selectedFragment);

                return true;
            }


            return false;

        });

    }

    private void animateNavigation(MenuItem item){

        View view = findViewById(R.id.bottomNavigation);

        if(view != null){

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
    private void loadFragment(Fragment fragment){

        getSupportFragmentManager()
                .beginTransaction()
                .replace(
                        R.id.fragment_container,
                        fragment
                )
                .commit();

    }
}