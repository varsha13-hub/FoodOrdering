package com.canteengo.service;

import android.util.Log;
import com.canteengo.util.NotificationHelper;
import com.canteengo.util.SessionManager;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG = "FCMService";
    private static final String DB_URL = "https://foodordering-cf2bd-default-rtdb.europe-west1.firebasedatabase.app";

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        Log.d(TAG, "From: " + remoteMessage.getFrom());

        if (remoteMessage.getNotification() != null) {
            String title = remoteMessage.getNotification().getTitle();
            String body = remoteMessage.getNotification().getBody();
            String orderId = null;
            if (remoteMessage.getData() != null && remoteMessage.getData().containsKey("orderId")) {
                orderId = remoteMessage.getData().get("orderId");
            }

            NotificationHelper.showOrderNotification(this, title, body, orderId);
        }
    }

    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        Log.d(TAG, "Refreshed token: " + token);
        
        SessionManager sessionManager = new SessionManager(this);
        String studentId = sessionManager.getStudentId();
        if (!studentId.equals("anonymous")) {
            FirebaseDatabase.getInstance(DB_URL).getReference("users").child(studentId)
                    .child("fcmToken").setValue(token)
                    .addOnFailureListener(e -> Log.e(TAG, "Failed to update token in RTDB", e));
        }
    }
}
