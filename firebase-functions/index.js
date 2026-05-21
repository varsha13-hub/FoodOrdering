const functions = require("firebase-functions");
const admin = require("firebase-admin");
admin.initializeApp();

exports.sendOrderStatusNotification = functions.firestore
  .document("orders/{orderId}")
  .onUpdate(async (change, context) => {
    const newValue = change.after.data();
    const previousValue = change.before.data();

    // Check if the status has changed
    if (newValue.status === previousValue.status) {
      return null;
    }

    const status = newValue.status;
    const studentId = newValue.studentId;

    let messageBody = "";
    if (status === "Accepted") {
      messageBody = "Your order has been accepted and will be prepared soon.";
    } else if (status === "Preparing") {
      messageBody = "Your order is now being prepared.";
    } else if (status === "Ready") {
      messageBody = "Your order is ready for pickup!";
    } else if (status === "Cancelled") {
      messageBody = "Unfortunately, your order has been cancelled.";
    } else {
      // Don't send notification for other status changes
      return null;
    }

    // Get the FCM token for the user from Firestore
    try {
      const userDoc = await admin.firestore().collection("users").doc(studentId).get();
      if (!userDoc.exists) {
        console.log(`No user document found for studentId: ${studentId}`);
        return null;
      }

      const userData = userDoc.data();
      const fcmToken = userData.fcmToken;

      if (!fcmToken) {
        console.log(`No FCM token available for user: ${studentId}`);
        return null;
      }

      const payload = {
        notification: {
          title: "Order Update",
          body: messageBody,
        },
        data: {
          orderId: context.params.orderId,
        }
      };

      const response = await admin.messaging().sendToDevice(fcmToken, payload);
      console.log("Successfully sent message:", response);
      return null;
    } catch (error) {
      console.error("Error sending notification:", error);
      return null;
    }
  });
