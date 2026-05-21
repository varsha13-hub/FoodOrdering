package com.canteengo.db;

import android.content.Context;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * AppDatabase provides access to Firebase Realtime Database and Firestore.
 */
public class AppDatabase {

    private static volatile AppDatabase INSTANCE;
    private final FirebaseDatabase mDatabase;
    private final FirebaseFirestore mFirestore;
    // Updated to the correct Europe region URL
    private static final String DB_URL = "https://foodordering-cf2bd-default-rtdb.europe-west1.firebasedatabase.app";

    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    private AppDatabase() {
        mDatabase = FirebaseDatabase.getInstance(DB_URL);
        mFirestore = FirebaseFirestore.getInstance();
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

    // --- Realtime DB References (Legacy, can be removed after migration) ---
    public DatabaseReference menuRefRtdb() {
        return mDatabase.getReference("menu_items");
    }

    // --- Firestore References ---
    public FirebaseFirestore getFirestore() {
        return mFirestore;
    }

    public CollectionReference menuRef() {
        return mFirestore.collection("menu");
    }

    public CollectionReference cartRef(String studentId) {
        return mFirestore.collection("users").document(studentId).collection("carts");
    }

    public CollectionReference orderRef() {
        return mFirestore.collection("orders");
    }
    
    public CollectionReference userRef() {
        return mFirestore.collection("users");
    }
}
