package com.audioswitch.app;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.media.*;
import android.provider.Settings;
import android.widget.*;
import android.view.View;

public class MainActivity extends Activity {
 AudioManager audio;
 TextView status;
 Button toggle;
 final android.os.Handler handler=new android.os.Handler();
 final Runnable update=new Runnable(){public void run(){refresh();handler.postDelayed(this,1000);}};
 AudioDeviceCallback callback=new AudioDeviceCallback(){
  public void onAudioDevicesAdded(AudioDeviceInfo[] d){refresh();}
  public void onAudioDevicesRemoved(AudioDeviceInfo[] d){refresh();}
 };
 public void onCreate(Bundle b){super.onCreate(b);
  audio=getSystemService(AudioManager.class);
  LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(32,48,32,24);
  TextView title=new TextView(this);title.setText("AudioSwitch");title.setTextSize(30);l.addView(title);
  status=new TextView(this);status.setTextSize(18);l.addView(status);
  toggle=new Button(this);l.addView(toggle);
  toggle.setOnClickListener(v->{try{
   Intent service=new Intent(this,SpeakerService.class);
   if(SpeakerService.running) stopService(service); else startForegroundService(service);
   handler.postDelayed(()->refresh(),300);
  }catch(Exception e){Toast.makeText(this,"Routing unavailable",Toast.LENGTH_SHORT).show();}});
  add(l,"Refresh devices",v->refresh());
  add(l,"Sound settings",v->startActivity(new Intent(Settings.ACTION_SOUND_SETTINGS)));
  add(l,"Bluetooth settings",v->startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)));
  TextView note=new TextView(this);note.setText("Speaker control stays active until switched off or Android stops the service. This controls communication audio; music routing depends on the phone. A stuck headphone jack may require repair.");l.addView(note);
  setContentView(l);audio.registerAudioDeviceCallback(callback,null);refresh();
 }
 void add(LinearLayout l,String s,View.OnClickListener c){Button b=new Button(this);b.setText(s);b.setOnClickListener(c);l.addView(b);}
 void refresh(){if(status==null)return;
  toggle.setText(SpeakerService.running?"Turn speaker OFF":"Turn speaker ON");
  StringBuilder s=new StringBuilder("Speaker control: ").append(SpeakerService.running?"ON":"OFF").append("\nOutput devices:\n");
  for(AudioDeviceInfo d:audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS))s.append("• ").append(d.getProductName()).append(" (").append(d.getType()).append(")\n");
  s.append("Communication speaker: ").append(audio.isSpeakerphoneOn()?"on":"off");status.setText(s.toString());
 }
 protected void onResume(){super.onResume();handler.post(update);}
 protected void onPause(){handler.removeCallbacks(update);super.onPause();}
 protected void onDestroy(){audio.unregisterAudioDeviceCallback(callback);super.onDestroy();}
}
