package com.daralathar.store;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** موعد اقتباس الصباح، وأيضًا إعادة الجدولة بعد تشغيل الجهاز أو تحديث التطبيق */
public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction() == null) Notify.showQuote(context);
        Notify.schedule(context);
    }
}
