package com.gymweb.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.AtomicFile;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private WebView webView;
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager manager=getSystemService(NotificationManager.class);
            manager.createNotificationChannel(createTimerChannel());
            manager.createNotificationChannel(createSilentChannel());
        }
        webView=new WebView(this);
        WebSettings settings=webView.getSettings();
        settings.setJavaScriptEnabled(true); settings.setDomStorageEnabled(true); settings.setDatabaseEnabled(true); settings.setAllowFileAccess(true); settings.setLoadsImagesAutomatically(true);
        webView.setWebViewClient(new WebViewClient()); webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new TimerBridge(this),"AndroidTimer");
        webView.addJavascriptInterface(new LocalStore(this),"AndroidStore");
        setContentView(webView); webView.loadUrl("file:///android_asset/index.html");
        if (Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},200);
    }
    private NotificationChannel createTimerChannel() {
        NotificationChannel channel=new NotificationChannel("gym_timer_direct_v4","Fin de descanso: tono futurista",NotificationManager.IMPORTANCE_HIGH);
        channel.setSound(null,null); channel.enableVibration(true); return channel;
    }
    private NotificationChannel createSilentChannel() {
        NotificationChannel channel=new NotificationChannel("gym_timer_silent_v4","Fin de descanso: silencioso",NotificationManager.IMPORTANCE_HIGH);
        channel.setSound(null,null); channel.enableVibration(false); return channel;
    }
    @Override protected void onResume() { super.onResume(); TimerReceiver.restore(this); }
    @Override public void onBackPressed() { if(webView!=null&&webView.canGoBack())webView.goBack();else super.onBackPressed(); }
    public static class TimerBridge {
        private final Context context;
        TimerBridge(Context c){context=c;}
        @JavascriptInterface public void schedule(int seconds,String label,boolean sound){
            context.getSharedPreferences("gym_timer_alarm",0).edit().putBoolean("sound_enabled",sound).apply();
            if(Build.VERSION.SDK_INT>=31){AlarmManager am=(AlarmManager)context.getSystemService(ALARM_SERVICE);if(!am.canScheduleExactAlarms()){((Activity)context).runOnUiThread(()->{AlarmManager current=(AlarmManager)context.getSystemService(ALARM_SERVICE);if(!current.canScheduleExactAlarms()){Intent i=new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+context.getPackageName()));i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);context.startActivity(i);}});}}
            TimerReceiver.schedule(context,Math.max(1,seconds),label);
        }
        @JavascriptInterface public int remainingSeconds(){return TimerReceiver.remainingSeconds(context);}
        @JavascriptInterface public int durationSeconds(){return TimerReceiver.durationSeconds(context);}
        @JavascriptInterface public String savedLabel(){return TimerReceiver.savedLabel(context);}
        @JavascriptInterface public boolean notificationsEnabled(){return ((NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE)).areNotificationsEnabled();}
        @JavascriptInterface public boolean isFinished(){return TimerReceiver.isFinished(context);}
        @JavascriptInterface public void cancel(){TimerReceiver.cancel(context);}
    }
    public static class LocalStore {
        private final AtomicFile file;
        LocalStore(Context context){file=new AtomicFile(new File(context.getFilesDir(),"gymweb-records.json"));}
        @JavascriptInterface public synchronized String load(){
            try(FileInputStream in=file.openRead();ByteArrayOutputStream out=new ByteArrayOutputStream()){
                byte[] buffer=new byte[8192];int count;while((count=in.read(buffer))!=-1)out.write(buffer,0,count);return out.toString("UTF-8");
            }catch(IOException e){return "";}
        }
        @JavascriptInterface public synchronized boolean save(String json){
            if(json==null||json.length()>2_000_000)return false;
            FileOutputStream out=null;
            try{out=file.startWrite();out.write(json.getBytes(StandardCharsets.UTF_8));file.finishWrite(out);return true;}
            catch(IOException e){if(out!=null)file.failWrite(out);return false;}
        }
        @JavascriptInterface public synchronized boolean clear(){try{file.delete();return true;}catch(Exception e){return false;}}
    }
}
