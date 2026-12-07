package com.example.myapplication;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.myapplication.data.remote.SyncManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private MaterialToolbar toolbarMain;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        toolbarMain = findViewById(R.id.toolbar_main);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        setupToolbarSyncAction();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            Fragment selectedFragment = null;
            if (itemId == R.id.navigation_overview) {
                selectedFragment = new OverviewFragment();
            } else if (itemId == R.id.navigation_classes) {
                selectedFragment = new ClassesFragment();
            } else if (itemId == R.id.navigation_assignments) {
                selectedFragment = new AssignmentsFragment();
            } else if (itemId == R.id.navigation_exams) {
                selectedFragment = new ExamsFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
                return true;
            }
            return false;
        });

        // Tetapkan layar awal (Ringkasan) saat pertama kali dibuka
        if (savedInstanceState == null) {
            bottomNavigationView.setSelectedItemId(R.id.navigation_overview);
        }

        // Tangani tombol Back: kembali ke Ringkasan jika sedang di tab lain agar tidak langsung menutup aplikasi
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (bottomNavigationView.getSelectedItemId() != R.id.navigation_overview) {
                    bottomNavigationView.setSelectedItemId(R.id.navigation_overview);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void setupToolbarSyncAction() {
        toolbarMain.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_sync) {
                triggerSync();
                return true;
            }
            return false;
        });
    }

    private void triggerSync() {
        SyncManager syncManager = SyncManager.getInstance();
        if (syncManager.isSyncing()) {
            return;
        }
        Toast.makeText(this, R.string.sync_in_progress, Toast.LENGTH_SHORT).show();
        syncManager.syncNow(this, new SyncManager.SyncCallback() {
            @Override
            public void onSuccess(String message) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                refreshActiveFragment();
            }

            @Override
            public void onError(String errorMessage) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                Toast.makeText(MainActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void refreshActiveFragment() {
        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
        if (currentFragment instanceof OverviewFragment) {
            ((OverviewFragment) currentFragment).loadOverviewItems();
        } else if (currentFragment instanceof ClassesFragment) {
            ((ClassesFragment) currentFragment).loadClasses();
        } else if (currentFragment instanceof AssignmentsFragment) {
            ((AssignmentsFragment) currentFragment).loadAssignments();
        } else if (currentFragment instanceof ExamsFragment) {
            ((ExamsFragment) currentFragment).loadExams();
        }
    }
}
