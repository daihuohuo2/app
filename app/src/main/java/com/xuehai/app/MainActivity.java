package com.xuehai.app;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.xuehai.app.fragment.BagFragment;
import com.xuehai.app.fragment.GachaFragment;
import com.xuehai.app.fragment.HomeFragment;
import com.xuehai.app.fragment.ProfileFragment;
import com.xuehai.app.fragment.StudyFragment;
import com.xuehai.app.util.SharedPreferencesHelper;
import com.xuehai.app.util.TreeHoleHelper;

/** Main container activity that hosts the five bottom navigation fragments. */
public class MainActivity extends AppCompatActivity {
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        new SharedPreferencesHelper(this).performDailyResetIfNeeded();
        initBottomNavigation();
        promptMonthlySummaryIfNeeded();
        if (savedInstanceState == null) {
            switchTab(R.id.nav_home);
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
        }
    }

    /** Initializes the bottom navigation and tab switching behavior. */
    private void initBottomNavigation() {
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            switchTab(item.getItemId());
            return true;
        });
    }

    /** Replaces the main container with the selected fragment. */
    public void switchTab(int itemId) {
        Fragment fragment;
        if (itemId == R.id.nav_study) {
            fragment = new StudyFragment();
        } else if (itemId == R.id.nav_gacha) {
            fragment = new GachaFragment();
        } else if (itemId == R.id.nav_bag) {
            fragment = new BagFragment();
        } else if (itemId == R.id.nav_profile) {
            fragment = new ProfileFragment();
        } else {
            fragment = new HomeFragment();
        }
        getSupportFragmentManager().beginTransaction().replace(R.id.main_container, fragment).commit();
    }

    /** Shows the monthly summary reminder when the first day conditions are met. */
    private void promptMonthlySummaryIfNeeded() {
        if (TreeHoleHelper.shouldPromptMonthlySummary(this)) {
            Toast.makeText(this, "上月树洞总结已生成", Toast.LENGTH_LONG).show();
        }
    }
}
