package com.canteengo;

import android.app.Application;
import com.google.firebase.database.FirebaseDatabase;

public class FoodOrderingApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Updated to the correct Europe region URL
        FirebaseDatabase database = FirebaseDatabase.getInstance("https://foodordering-cf2bd-default-rtdb.europe-west1.firebasedatabase.app");
        database.setPersistenceEnabled(true);
    }
}
