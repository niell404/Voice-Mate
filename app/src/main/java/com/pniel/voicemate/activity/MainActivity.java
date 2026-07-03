package com.pniel.voicemate.activity;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.pniel.voicemate.R;
import com.pniel.voicemate.fragment.HomeFragment;
import com.pniel.voicemate.fragment.NotesFragment;
import com.pniel.voicemate.fragment.ProfileFragment;
import com.pniel.voicemate.fragment.ScheduleFragment;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNavigation = findViewById(R.id.bottomNavigation);

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.menu_home) {

                loadFragment(new HomeFragment());
                return true;

            } else if (id == R.id.menu_notes) {

                loadFragment(new NotesFragment());
                return true;

            } else if (id == R.id.menu_schedule) {

                loadFragment(new ScheduleFragment());
                return true;

            } else if (id == R.id.menu_profile) {

                loadFragment(new ProfileFragment());
                return true;

            }

            return false;

        });

    }

    private void loadFragment(Fragment fragment) {

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frameContainer, fragment)
                .commit();

    }

    public void openNotes() {

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frameContainer, new com.pniel.voicemate.fragment.NotesFragment())
                .commit();

        bottomNavigation.setSelectedItemId(R.id.menu_notes);

    }

    public void openSchedule() {

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frameContainer, new com.pniel.voicemate.fragment.ScheduleFragment())
                .commit();

        bottomNavigation.setSelectedItemId(R.id.menu_schedule);

    }

    public void openProfile() {

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frameContainer, new com.pniel.voicemate.fragment.ProfileFragment())
                .commit();

        bottomNavigation.setSelectedItemId(R.id.menu_profile);

    }

}