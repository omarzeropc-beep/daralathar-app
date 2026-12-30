package com.daralathar.store;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** مواعيد الإشعارات اليومية، وأيضًا إعادة الجدولة بعد تشغيل الجهاز أو تحديث التطبيق */
public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction() == null) Notify.onAlarm(context, intent.getIntExtra("slot", 0));
        Notify.schedule(context);
    }
}
