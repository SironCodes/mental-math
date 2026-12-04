package com.mentalmath.app;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

/** Daily reminder: fires at the time saved by the page, and stays quiet if today's set is already done. */
public class Reminder extends BroadcastReceiver {
    private static final String CHANNEL = "daily";

    static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences("mentalmath", Context.MODE_PRIVATE);
    }

    private static JSONObject state(Context ctx) {
        try {
            return new JSONObject(prefs(ctx).getString("state", "{}"));
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    /** (Re)schedules the repeating alarm, or cancels it when reminders are off. Missing state means a fresh install: default 19:00. */
    static void schedule(Context ctx) {
        AlarmManager am = ctx.getSystemService(AlarmManager.class);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, 0, new Intent(ctx, Reminder.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.cancel(pi);

        String at = state(ctx).optString("remind", "19:00");
        if (at.isEmpty()) return;
        LocalTime time;
        try {
            time = LocalTime.parse(at);
        } catch (Exception e) {
            return;
        }
        LocalDateTime next = LocalDate.now().atTime(time);
        if (!next.isAfter(LocalDateTime.now())) next = next.plusDays(1);
        long millis = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        // shortcut: inexact alarm may arrive a bit late; switch to exact alarms if minute precision matters.
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, millis, AlarmManager.INTERVAL_DAY, pi);
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            schedule(ctx);
            return;
        }
        JSONObject s = state(ctx);
        if (LocalDate.now().toString().equals(s.optString("lastDay"))) return; // already practiced today

        NotificationManager nm = ctx.getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Daily reminder", NotificationManager.IMPORTANCE_DEFAULT));

        int streak = s.optInt("streak", 0);
        String text = streak > 0
                ? "Keep your " + streak + "-day streak alive. One set takes a few minutes."
                : "A few minutes of mental math starts a new streak.";
        PendingIntent open = PendingIntent.getActivity(ctx, 0, new Intent(ctx, MainActivity.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification n = new Notification.Builder(ctx, CHANNEL)
                .setSmallIcon(R.drawable.ic_notify)
                .setContentTitle(streak > 0 ? "🔥 Don't break your streak" : "Time to practice")
                .setContentText(text)
                .setContentIntent(open)
                .setAutoCancel(true)
                .build();
        nm.notify(1, n);
    }
}
