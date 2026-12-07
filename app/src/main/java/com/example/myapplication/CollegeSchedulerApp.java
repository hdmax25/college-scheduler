package com.example.myapplication;

import android.app.Application;

import com.example.myapplication.data.InMemoryRepository;

/**
 * Kelas Application kustom untuk menginisialisasi {@link InMemoryRepository}
 * dengan Application Context sebelum Activity atau Fragment mana pun dibuat.
 */
public class CollegeSchedulerApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        InMemoryRepository.init(this);
    }
}
