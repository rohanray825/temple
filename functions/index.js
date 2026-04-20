const admin = require("firebase-admin");
const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const { logger } = require("firebase-functions");

admin.initializeApp();

exports.sendPublishNotification = onDocumentCreated(
  {
    document: "notificationQueue/{notificationId}",
    region: "asia-south1"
  },
  async (event) => {
    const snapshot = event.data;
    if (!snapshot) {
      logger.warn("Notification queue trigger fired without data.");
      return;
    }

    const payload = snapshot.data();
    if (!payload || payload.processed === true) {
      return;
    }

    const contentType = payload.contentType || "updates";
    const topic = String(contentType);
    const title = payload.title || "Sri Gokul Dham";
    const body = payload.body || "A new temple update is available.";

    const message = {
      topic,
      data: {
        title,
        body,
        contentId: String(payload.contentId || ""),
        contentType: topic,
        destination: String(payload.destination || ""),
        imageUrl: String(payload.imageUrl || "")
      },
      android: {
        priority: "high"
      }
    };

    await admin.messaging().send(message);
    await snapshot.ref.set(
      {
        processed: true,
        processedAt: Date.now()
      },
      { merge: true }
    );

    logger.info("Publish notification sent.", {
      notificationId: snapshot.id,
      topic,
      contentId: payload.contentId
    });
  }
);
