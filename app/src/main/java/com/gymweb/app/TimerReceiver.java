package com.gymweb.app;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.PowerManager;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.content.res.AssetFileDescriptor;
public class TimerReceiver extends BroadcastReceiver {
    private static final String PREF="gym_timer_alarm", END="end", LABEL="label", TOTAL="total_seconds", FINISHED="finished";
    private static PendingIntent pending(Context c) { Intent i=new Intent(c,TimerReceiver.class).setAction("com.gymweb.app.TIMER"); return PendingIntent.getBroadcast(c,77,i,PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0)); }
    public static void schedule(Context c,int seconds,String label) {
        long end=System.currentTimeMillis()+seconds*1000L;
        c.getSharedPreferences(PREF,0).edit().putLong(END,end).putString(LABEL,label).putInt(TOTAL,seconds).putBoolean(FINISHED,false).commit();
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        if(Build.VERSION.SDK_INT>=23) { if(Build.VERSION.SDK_INT<31 || am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,end,pending(c)); else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,end,pending(c)); }
        else am.setExact(AlarmManager.RTC_WAKEUP,end,pending(c));
    }
    public static int remainingSeconds(Context c) { long end=c.getSharedPreferences(PREF,0).getLong(END,0); return end>System.currentTimeMillis()?(int)Math.ceil((end-System.currentTimeMillis())/1000.0):0; }
    public static int durationSeconds(Context c) { return c.getSharedPreferences(PREF,0).getInt(TOTAL,0); }
    public static String savedLabel(Context c) { return c.getSharedPreferences(PREF,0).getString(LABEL,""); }
    public static boolean isFinished(Context c) { android.content.SharedPreferences p=c.getSharedPreferences(PREF,0); long end=p.getLong(END,0); return p.getBoolean(FINISHED,false)||(end>0&&end<=System.currentTimeMillis()); }
    public static void cancel(Context c) { ((AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).cancel(pending(c)); c.getSharedPreferences(PREF,0).edit().clear().apply(); }
    public static void restore(Context c) {
        long end=c.getSharedPreferences(PREF,0).getLong(END,0);
        if(end>System.currentTimeMillis()) { AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE); if(Build.VERSION.SDK_INT>=23) { if(Build.VERSION.SDK_INT<31 || am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,end,pending(c)); else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,end,pending(c)); } else am.setExact(AlarmManager.RTC_WAKEUP,end,pending(c)); }
    }
    @Override public void onReceive(Context c,Intent intent) {
        if("android.intent.action.BOOT_COMPLETED".equals(intent.getAction())) { restore(c); return; }
        long end=c.getSharedPreferences(PREF,0).getLong(END,0);
        if(end<=0)return;
        if(end>System.currentTimeMillis()){restore(c);return;}
        String label=c.getSharedPreferences(PREF,0).getString(LABEL,"Descanso");
        Intent open=new Intent(c,MainActivity.class); PendingIntent pi=PendingIntent.getActivity(c,78,open,PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0));
        boolean sound=c.getSharedPreferences(PREF,0).getBoolean("sound_enabled",true);
        String channel=sound?"gym_timer_direct_v4":"gym_timer_silent_v4";
        Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,channel):new Notification.Builder(c);
        if(!sound && Build.VERSION.SDK_INT<26) { b.setSound(null).setVibrate(new long[0]); }
        b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("\u00a1Descanso terminado!").setContentText(label+" \u00b7 El descanso termino. Vuelve a tu rutina").setAutoCancel(true).setContentIntent(pi).setCategory(Notification.CATEGORY_ALARM).setPriority(Notification.PRIORITY_HIGH).setVibrate(new long[]{0,250,120,250});
        ((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).notify(1,b.build());
        if(sound)playFinishSound(c);
        c.getSharedPreferences(PREF,0).edit().putLong(END,0).putBoolean(FINISHED,true).putString(LABEL,"\u00a1Descanso terminado!").commit();
    }
    private void playFinishSound(Context c) {
        final PendingResult result=goAsync();
        final PowerManager.WakeLock lock=((PowerManager)c.getSystemService(Context.POWER_SERVICE)).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"GymWeb:rest-finished-sound");
        try { lock.acquire(10000L); } catch(Exception ignored) {}
        new Thread(() -> {
            MediaPlayer player=null;
            try {
                player=new MediaPlayer();
                player.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
                try(AssetFileDescriptor soundFile=c.getResources().openRawResourceFd(R.raw.gym_chime)){
                    player.setDataSource(soundFile.getFileDescriptor(),soundFile.getStartOffset(),soundFile.getLength());
                }
                player.prepare();
                player.setVolume(1f,1f);
                player.start();
                Thread.sleep(6100L);
            } catch(Exception ignored) {
            } finally {
                if(player!=null)try{player.release();}catch(Exception ignored){}
                try{if(lock.isHeld())lock.release();}catch(Exception ignored){}
                result.finish();
            }
        },"gymweb-finish-sound").start();
    }

}

