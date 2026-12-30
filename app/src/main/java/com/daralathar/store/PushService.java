package com.daralathar.store;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

/** إشعارات Firebase والتطبيق مفتوح (وهو في الخلفية يعرضها النظام بنفسه) */
public class PushService extends FirebaseMessagingService {
    @Override
    public void onMessageReceived(RemoteMessage message) {
        RemoteMessage.Notification n = message.getNotification();
        if (n == null) return;
        String url = message.getData().get("url");
        Notify.show(this, "offers", "العروض والإصدارات الجديدة",
            (int) System.currentTimeMillis(), n.getTitle(), n.getBody(), url == null ? "" : url);
    }
}
