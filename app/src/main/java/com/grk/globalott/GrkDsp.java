package com.grk.globalott;
import android.media.audiofx.Equalizer;
import android.media.audiofx.BassBoost;
final class GrkDsp {
 static final String[] MODES={"Original / surround","Cinema EQ","Dialogue clarity","Bass enhancement"};
 private Equalizer eq;private BassBoost bass;private int session=-1,mode=0;
 String attach(int id,int selection){if(id!=session){close();session=id;}mode=selection;
 if(mode==0){close();session=id;return "Original audio • native surround when supported";}if(id<=0)return "Waiting for audio session";
 int applied=0;try{if(eq==null)eq=new Equalizer(0,id);short[] bounds=eq.getBandLevelRange();for(short b=0;b<eq.getNumberOfBands();b++){int hz=eq.getCenterFreq(b)/1000;int level=mode==1?(hz<180?250:hz<500?-100:hz>2500?150:50):mode==2?(hz<250?-300:hz>700&&hz<4500?300:0):(hz<180?300:hz<500?100:0);eq.setBandLevel(b,(short)Math.max(bounds[0],Math.min(bounds[1],level)));}if(eq.setEnabled(true)==0&&eq.getEnabled())applied++;}catch(RuntimeException ignored){}
 try{if(bass==null)bass=new BassBoost(0,id);if(bass.getStrengthSupported())bass.setStrength((short)(mode==3?450:mode==1?180:0));if(bass.setEnabled(mode==3||mode==1)==0&&bass.getEnabled())applied++;}catch(RuntimeException ignored){}
 return applied==0?"DSP unavailable on this audio route":MODES[mode]+" • "+applied+" effect(s) enabled; output hardware dependent";}
 void close(){if(eq!=null){try{eq.release();}catch(RuntimeException ignored){}eq=null;}if(bass!=null){try{bass.release();}catch(RuntimeException ignored){}bass=null;}session=-1;}
}