package com.xuehai.app.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.xuehai.app.util.SharedPreferencesHelper;

/** Broadcast receiver that ensures daily counters reset after boot or date changes. */
public class DailyResetReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        new SharedPreferencesHelper(context).performDailyResetIfNeeded();
    }
}
