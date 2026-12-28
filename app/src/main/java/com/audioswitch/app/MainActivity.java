package com.audioswitch.app;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.media.*;
import android.provider.Settings;
import android.view.View;
import android.widget.*;
public class MainActivity extends Activity {
 AudioManager audio; TextView status; boolean active=false; int oldMode;
 AudioDeviceCallback callback=new AudioDeviceCallback(){
 public void onAudioDevicesAdded(AudioDeviceInfo[] d){refresh();}
 public void onAudioDevicesRemoved(AudioDeviceInfo[] d){refresh();}
 };
 public void onCreate(Bundle b){super.onCreate(b); audio=(AudioManager)getSystemService(AUDIO_SERVICE);
 LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setPadding(32,48,32,24);
 TextView title=new TextView(this); title.setText("AudioSwitch"); title.setTextSize(30); l.addView(title);
 status=new TextView(this); status.setTextSize(18); l.addView(status);
 add(l,"Speaker (communication audio)",v->{try{if(!active) oldMode=audio.getMode(); audio.setMode(AudioManager.MODE_IN_COMMUNICATION); audio.setSpeakerphoneOn(true); active=true; refresh();}catch(Exception e){Toast.makeText(this,"Routing unavailable",0).show();}});
 add(l,"Restore audio routing",v->{restore();refresh();});
 add(l,"Refresh devices",v->refresh());
 add(l,"Sound settings",v->startActivity(new Intent(Settings.ACTION_SOUND_SETTINGS)));
 add(l,"Bluetooth settings",v->startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)));
 TextView note=new TextView(this); note.setText("Speaker selection applies to communication audio only. Android may still route music to a detected headset. A stuck jack may require repair."); l.addView(note); setContentView(l);
 audio.registerAudioDeviceCallback(callback,null); refresh();
 }
 void add(LinearLayout l,String s,View.OnClickListener c){Button b=new Button(this);b.setText(s);b.setOnClickListener(c);l.addView(b);}
 void refresh(){if(status==null)return; StringBuilder s=new StringBuilder("Output devices:\\n"); for(AudioDeviceInfo d:audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS)){s.append("• ").append(d.getProductName()).append(" (").append(d.getType()).append(")\\n");} s.append("Communication speaker: ").append(audio.isSpeakerphoneOn()?"on":"off");status.setText(s.toString().replace("\\n","\n"));}
 void restore(){if(active){audio.setSpeakerphoneOn(false);audio.setMode(oldMode);active=false;}}
 protected void onDestroy(){restore();audio.unregisterAudioDeviceCallback(callback);super.onDestroy();}
}