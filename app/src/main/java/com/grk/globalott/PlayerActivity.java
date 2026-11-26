package com.grk.globalott;
import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import android.graphics.Color;
import android.view.WindowManager;
import androidx.media3.common.*;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import androidx.media3.common.util.UnstableApi;
@androidx.annotation.OptIn(markerClass=UnstableApi.class)
public class PlayerActivity extends Activity {
 private ExoPlayer player;private PlayerView view;private TextView status,audio;private String url;private long position;private boolean play=true;private int mode=0,channels=-1;private final GrkDsp dsp=new GrkDsp();
 @Override public void onCreate(Bundle b){super.onCreate(b);url=getIntent().getStringExtra("url");if(!Catalogue.safeUrl(url)){finish();return;}if(b!=null){position=b.getLong("position");play=b.getBoolean("play",true);}mode=getSharedPreferences("audio",0).getInt("mode",0);if(mode<0||mode>=GrkDsp.MODES.length)mode=0;getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
 LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Color.BLACK);root.setOnApplyWindowInsetsListener((v,insets)->{v.setPadding(0,insets.getSystemWindowInsetTop(),0,insets.getSystemWindowInsetBottom());return insets;});
 Button back=new Button(this);back.setText("Back · "+getIntent().getStringExtra("title"));back.setOnClickListener(v->finish());root.addView(back);
 view=new PlayerView(this);view.setUseController(true);view.setFocusable(true);root.addView(view,new LinearLayout.LayoutParams(-1,0,1));
 status=new TextView(this);status.setTextColor(Color.WHITE);root.addView(status);audio=new TextView(this);audio.setTextColor(Color.LTGRAY);root.addView(audio);
 Button effects=new Button(this);effects.setText("GRK DSP: "+GrkDsp.MODES[mode]);effects.setOnClickListener(v->new android.app.AlertDialog.Builder(this).setTitle("GRK DSP / surround").setSingleChoiceItems(GrkDsp.MODES,mode,(d,which)->{mode=which;getSharedPreferences("audio",0).edit().putInt("mode",mode).apply();effects.setText("GRK DSP: "+GrkDsp.MODES[mode]);updateAudio();d.dismiss();}).setNegativeButton("Cancel",null).show());
 Button retry=new Button(this);retry.setText("Retry playback");retry.setOnClickListener(v->{if(player!=null){player.prepare();player.play();}});LinearLayout controls=new LinearLayout(this);controls.addView(effects,new LinearLayout.LayoutParams(0,-2,1));controls.addView(retry,new LinearLayout.LayoutParams(0,-2,1));root.addView(controls);
 TextView credits=new TextView(this);credits.setTextColor(Color.LTGRAY);credits.setMaxLines(2);credits.setText(getIntent().getStringExtra("credits"));root.addView(credits);setContentView(root);view.requestFocus();}
 void updateAudio(){if(player==null)return;String source=channels==6?"6-channel source (5.1 typical)":channels>0?channels+"-channel source":"Audio channels unknown";audio.setText(source+" • "+dsp.attach(player.getAudioSessionId(),mode));}
 @Override protected void onStart(){super.onStart();if(view==null)return;player=new ExoPlayer.Builder(this).build();player.setAudioAttributes(new AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(),true);view.setPlayer(player);player.addListener(new Player.Listener(){
 @Override public void onAudioSessionIdChanged(int id){updateAudio();}
 @Override public void onTracksChanged(Tracks tracks){channels=-1;for(Tracks.Group g:tracks.getGroups())if(g.getType()==C.TRACK_TYPE_AUDIO)for(int i=0;i<g.length;i++)if(g.isTrackSelected(i))channels=Math.max(channels,g.getTrackFormat(i).channelCount);updateAudio();}
 @Override public void onPlaybackStateChanged(int state){status.setText(state==Player.STATE_BUFFERING?"Buffering…":state==Player.STATE_READY?"Ready":state==Player.STATE_ENDED?"Movie ended":"Loading…");}
 @Override public void onPlayerError(PlaybackException e){status.setText("Playback failed: "+e.getErrorCodeName()+". Check internet or retry.");}});
 player.setMediaItem(MediaItem.fromUri(url));player.seekTo(position);player.setPlayWhenReady(play);player.prepare();updateAudio();}
 @Override protected void onStop(){dsp.close();if(player!=null){position=player.getCurrentPosition();play=player.getPlayWhenReady();view.setPlayer(null);player.release();player=null;}super.onStop();}
 @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putLong("position",player==null?position:player.getCurrentPosition());b.putBoolean("play",player==null?play:player.getPlayWhenReady());}
}