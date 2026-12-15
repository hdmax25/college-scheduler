package com.example.myapplication;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.myapplication.data.remote.SyncManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_OPEN_TAB = "extra_open_tab";

    private MaterialToolbar toolbarMain;
    private BottomNavigationView bottomNavigationView;

    private final ActivityResultLauncher<String> notificationPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            granted -> {
                if (!granted && !isFinishing() && !isDestroyed()) {
                    Toast.makeText(this, R.string.permission_notification_denied, Toast.LENGTH_LONG).show();
                }
            }
    );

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

        // Tetapkan layar awal (Ringkasan) atau tab tujuan dari notifikasi saat pertama kali dibuka
        if (savedInstanceState == null) {
            int initialTab = getIntent() != null
                    ? getIntent().getIntExtra(EXTRA_OPEN_TAB, R.id.navigation_overview)
                    : R.id.navigation_overview;
            bottomNavigationView.setSelectedItemId(initialTab);
        }

        requestNotificationPermissionIfNeeded();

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

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null && bottomNavigationView != null) {
            int targetTab = intent.getIntExtra(EXTRA_OPEN_TAB, -1);
            if (targetTab != -1) {
                bottomNavigationView.setSelectedItemId(targetTab);
            }
        }
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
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
