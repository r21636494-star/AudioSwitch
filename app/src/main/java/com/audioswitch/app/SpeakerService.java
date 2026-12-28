package com.audioswitch.app;
import android.app.*;
import android.content.*;
import android.media.AudioManager;
import android.os.IBinder;
import android.util.Log;

public class SpeakerService extends Service {
 private AudioManager audio;
 private int oldMode;
 private boolean active;
 public static volatile boolean running=false;
 private static final String CHANNEL="speaker";
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent i,int flags,int id){
  if(i!=null && "OFF".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}
  if(i==null){stopSelf();return START_NOT_STICKY;}
  NotificationManager nm=getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel(CHANNEL,"Speaker control",NotificationManager.IMPORTANCE_LOW));
  PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  PendingIntent off=PendingIntent.getService(this,1,new Intent(this,SpeakerService.class).setAction("OFF"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Notification n=new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_lock_silent_mode_off).setContentTitle("AudioSwitch speaker active").setContentText("Tap to open controls or turn off.").setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(null,"Turn off",off).build()).build();
  startForeground(1,n);
  try{
   if(!active){audio=getSystemService(AudioManager.class);oldMode=audio.getMode();active=true;}
   audio.setMode(AudioManager.MODE_IN_COMMUNICATION);
   audio.setSpeakerphoneOn(true);
   running=true;
  }catch(Exception e){Log.e("AudioSwitch","Routing failed",e);stopSelf();}
  return START_NOT_STICKY;
 }
 public void onDestroy(){
  if(active && audio!=null){try{audio.setSpeakerphoneOn(false);audio.setMode(oldMode);}catch(Exception e){Log.e("AudioSwitch","Restore failed",e);}active=false;}
  running=false;
  stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();
 }
}
