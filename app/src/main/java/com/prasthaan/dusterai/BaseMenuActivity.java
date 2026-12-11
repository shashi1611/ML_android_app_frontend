package com.prasthaan.dusterai;

//public class BaseMenuActivity {
//
//}

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public abstract class BaseMenuActivity extends AppCompatActivity {

    protected BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        bottomNavigationView = findViewById(R.id.bottom_navigation);
    }

    /**
     * Edge-to-edge insets for every screen with the bottom bar: the screen root is padded for the
     * status bar, and the bottom inset is left to the BottomNavigationView so it extends behind
     * the gesture/navigation bar in its own surface color.
     */
    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        android.view.ViewGroup content = findViewById(android.R.id.content);
        if (content == null || content.getChildCount() == 0) return;
        android.view.View root = content.getChildAt(0);
        boolean hasBottomNav = findViewById(R.id.bottom_navigation) != null;
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            androidx.core.graphics.Insets bars = insets.getInsets(
                    androidx.core.view.WindowInsetsCompat.Type.systemBars()
                            | androidx.core.view.WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, hasBottomNav ? 0 : bars.bottom);
            return insets;
        });
        androidx.core.view.ViewCompat.requestApplyInsets(root);
    }

    @Override
    protected void onResume() {
        super.onResume();

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        if (bottomNavigationView != null) {
            if (this instanceof MainActivity) {
                bottomNavigationView.setSelectedItemId(R.id.nav_home);
            } else if (this instanceof HistoryPage) {
                bottomNavigationView.setSelectedItemId(R.id.nav_history);
            } else if (this instanceof ContactUsPage) {
                bottomNavigationView.setSelectedItemId(R.id.nav_contact);
            } else {
                // For pages like Processing, Result, etc. that are not in bottom nav
                bottomNavigationView.getMenu().setGroupCheckable(0, true, false);
                for (int i = 0; i < bottomNavigationView.getMenu().size(); i++) {
                    bottomNavigationView.getMenu().getItem(i).setChecked(false);
                }
                bottomNavigationView.getMenu().setGroupCheckable(0, true, true);
            }
        }
    }

    protected void setupBottomNavigation(BottomNavigationView bottomNavigationView, int selectedItemId) {

        bottomNavigationView.setSelectedItemId(selectedItemId);

        if (selectedItemId != -1 && bottomNavigationView.getSelectedItemId() != selectedItemId) {
            bottomNavigationView.setSelectedItemId(selectedItemId);
        }

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Context context = bottomNavigationView.getContext();
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                if (!(this instanceof MainActivity)) {
                    startActivity(new Intent(this, MainActivity.class));
//                    overridePendingTransition(0, 0);
                    finish();
                }
                return true;
            } else if (id == R.id.nav_contact) {
                if (!(this instanceof ContactUsPage)) {
                    startActivity(new Intent(this, ContactUsPage.class));
//                    overridePendingTransition(0, 0);
                    if (this instanceof HistoryPage) {
                        finish();
                    }
                }
                return true;
            } else if (id == R.id.nav_history) {
                if (!(this instanceof HistoryPage)) {
                    startActivity(new Intent(this, HistoryPage.class));
//                    overridePendingTransition(0, 0);
                    if (this instanceof ContactUsPage) {
                        finish();
                    }
                }
                return true;
            }
            return false;
        });
    }


}

