package com.liquid.notch;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.net.Uri;
import android.os.Build;
import android.widget.Toast;

/** Call reminders and the update installer's answer. */
public final class Receivers {
    private Receivers() {}
    static final String CH = "liquid_notch", CH_REMIND = "liquid_notch_remind";

    static void channels(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(CH, "Updates and messages", NotificationManager.IMPORTANCE_DEFAULT));
        nm.createNotificationChannel(new NotificationChannel(CH_REMIND, "Call reminders", NotificationManager.IMPORTANCE_HIGH));
    }

    /** "Remind me to call back" */
    public static class Reminder extends BroadcastReceiver {
        @Override public void onReceive(Context c, Intent i) {
            channels(c);
            String who = i.getStringExtra("who"), num = i.getStringExtra("num");
            Intent dial = new Intent(Intent.ACTION_DIAL, num == null || num.isEmpty() ? null : Uri.parse("tel:" + Uri.encode(num))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            PendingIntent pi = PendingIntent.getActivity(c, 7, dial, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Notification n = new Notification.Builder(c, CH_REMIND).setSmallIcon(android.R.drawable.stat_sys_phone_call)
                    .setContentTitle("Call back " + (who != null && !who.isEmpty() ? who : num != null && !num.isEmpty() ? num : "your caller")).setContentText("Your reminder from Liquid Notch. Tap to call.")
                    .setContentIntent(pi).setAutoCancel(true).setCategory(Notification.CATEGORY_REMINDER).build();
            try { c.getSystemService(NotificationManager.class).notify((int) (System.currentTimeMillis() % 100000), n); } catch (SecurityException ignored) { }
        }
    }

    /** the system installer's result: asks you to confirm, or says what went wrong */
    public static class Install extends BroadcastReceiver {
        @Override public void onReceive(Context c, Intent i) {
            int st = i.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
            if (st == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                Intent confirm = Build.VERSION.SDK_INT >= 33 ? i.getParcelableExtra(Intent.EXTRA_INTENT, Intent.class) : i.getParcelableExtra(Intent.EXTRA_INTENT);
                if (confirm != null) { confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); try { c.startActivity(confirm); } catch (Throwable ignored) { } }
            } else if (st != PackageInstaller.STATUS_SUCCESS) {
                String msg = i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
                Toast.makeText(c, "Update not installed" + (msg == null ? "" : ": " + msg), Toast.LENGTH_LONG).show();
            }
        }
    }
}
