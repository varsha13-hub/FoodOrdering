package com.canteengo.db;

import android.content.Context;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * AppDatabase provides access to Firebase Realtime Database.
 */
public class AppDatabase {

    private static volatile AppDatabase INSTANCE;
    private final FirebaseDatabase mDatabase;
    // Updated to the correct Europe region URL
    private static final String DB_URL = "https://foodordering-cf2bd-default-rtdb.europe-west1.firebasedatabase.app";

    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    private AppDatabase() {
        mDatabase = FirebaseDatabase.getInstance(DB_URL);
    }

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = new AppDatabase();
                }
            }
        }
        return INSTANCE;
    }

    // --- Database References ---
    public DatabaseReference menuRef() {
        return mDatabase.getReference("menu_items");
    }

    public DatabaseReference cartRef(String studentId) {
        return mDatabase.getReference("users").child(studentId).child("carts");
    }

    public DatabaseReference orderRef() {
        return mDatabase.getReference("orders");
    }
    
    public DatabaseReference userRef() {
        return mDatabase.getReference("users");
    }
}
