package com.canteengo.db;

import android.content.Context;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * AppDatabase now provides access to Firebase Realtime Database.
 * Note: You will need to add Firebase dependencies to your build.gradle and
 * add the google-services.json file for this to work.
 */
public class AppDatabase {

    private static volatile AppDatabase INSTANCE;
    private final FirebaseDatabase mDatabase;

    // Maintaining the executor for compatibility with existing Repository background tasks
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    private AppDatabase() {
        mDatabase = FirebaseDatabase.getInstance();
        // Enable offline persistence to behave similarly to a local database
        try {
            mDatabase.setPersistenceEnabled(true);
        } catch (Exception e) {
            // persistence must be set before any other usage of the database
        }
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

    /**
     * Get reference to the 'menu_items' node in Firebase
     */
    public DatabaseReference menuRef() {
        return mDatabase.getReference("menu_items");
    }

    /**
     * Get reference to the 'carts' node in Firebase
     */
    public DatabaseReference cartRef() {
        return mDatabase.getReference("carts");
    }

    /**
     * Get reference to the 'orders' node in Firebase
     */
    public DatabaseReference orderRef() {
        return mDatabase.getReference("orders");
    }
}
