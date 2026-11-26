package com.grk.globalott;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.*;
import android.text.*;
import java.util.Locale;
public class MainActivity extends Activity {
 private final int bg=0xff10131d,panel=0xff202635,gold=0xffffc264,muted=0xffc5cbd7;
 private LinearLayout results;private EditText search;private String mode="Free films";
 private java.util.List<Catalogue.Film> films;private TextView catalogueStatus;private boolean refreshing,tv;
 private static final String[][] PROVIDERS={
 {"YouTube","Official free movies and channels","https://www.youtube.com/"},
 {"Waves OTT","Official public broadcaster platform","https://www.wavespb.com/"},
 {"Plex","Ad-supported movies, where available","https://watch.plex.tv/"},
 {"JioHotstar","Check current free and paid availability","https://www.jiohotstar.com/"},
 {"Prime Video","Check current free and paid availability","https://www.primevideo.com/"},
 {"ZEE5","Check current free and paid availability","https://www.zee5.com/"},
 {"SonyLIV","Check current free and paid availability","https://www.sonyliv.com/"},
 {"Aha","Check current free and paid availability","https://www.aha.video/"},
 {"Netflix","Subscription may be required","https://www.netflix.com/"},
 {"Apple TV","Subscription may be required","https://tv.apple.com/"},
 {"Blender Studio","Official open film catalogue","https://studio.blender.org/films/"}};
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 GradientDrawable shape(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(15));return d;}
 TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
 Button button(String s,Runnable action){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setFocusable(true);b.setMinHeight(dp(tv?56:44));android.graphics.drawable.StateListDrawable states=new android.graphics.drawable.StateListDrawable();states.addState(new int[]{android.R.attr.state_focused},shape(0xff946321));states.addState(new int[]{},shape(0xff30394b));b.setBackground(states);b.setTextColor(Color.WHITE);b.setOnClickListener(v->action.run());return b;}
 void add(LinearLayout parent,View v){parent.addView(v,new LinearLayout.LayoutParams(-1,-2));}
 void link(String url){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){Toast.makeText(this,"No browser available",Toast.LENGTH_LONG).show();}}
 @Override public void onCreate(Bundle b){super.onCreate(b);tv=(getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_TYPE_MASK)==android.content.res.Configuration.UI_MODE_TYPE_TELEVISION;films=Catalogue.cached(this);for(Catalogue.Film f:Catalogue.seeds()){if(getPreferences(0).contains(f.title)){getPreferences(0).edit().putBoolean(f.url,getPreferences(0).getBoolean(f.title,false)).remove(f.title).apply();}}LinearLayout root=vertical();root.setPadding(dp(tv?48:18),dp(tv?28:20),dp(tv?48:18),dp(12));root.setBackgroundColor(bg);
 root.setOnApplyWindowInsetsListener((v,insets)->{v.setPadding(dp(tv?48:18),dp(tv?28:20)+insets.getSystemWindowInsetTop(),dp(tv?48:18),dp(12)+insets.getSystemWindowInsetBottom());return insets;});
 TextView title=text("GRK GLOBAL OTT",27,gold);title.setTypeface(null,Typeface.BOLD);add(root,title);add(root,text("OPEN CINEMA / GLOBAL DISCOVERY",12,muted));
 search=new EditText(this);search.setSingleLine(true);search.setHint("Search this catalogue");search.setTextColor(Color.WHITE);search.setHintTextColor(muted);add(root,search);
 HorizontalScrollView hs=new HorizontalScrollView(this);LinearLayout tabs=new LinearLayout(this);for(String tab:new String[]{"Free films","Watchlist","OTT providers"}){tabs.addView(button(tab,()->{mode=tab;render();}));}hs.addView(tabs);add(root,hs);catalogueStatus=text("Catalogue: "+films.size()+" titles / videos",13,muted);add(root,catalogueStatus);Button refresh=button("Refresh open catalogue",()->refresh());add(root,refresh);
 ScrollView scroll=new ScrollView(this);results=vertical();scroll.addView(results);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));add(root,text("No GRK subscription • Provider charges may apply",12,muted));setContentView(root);
 search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){render();}public void afterTextChanged(Editable e){}});render();if(tv)refresh.requestFocus();if(!Catalogue.fresh(this))refresh();}
 void refresh(){if(refreshing)return;refreshing=true;catalogueStatus.setText("Updating open catalogue…");new Thread(()->{String msg;try{Catalogue.refresh(getApplicationContext());msg="Updated open catalogue";}catch(Exception e){msg="Refresh unavailable • using saved catalogue";}final String status=msg;runOnUiThread(()->{if(isFinishing()||isDestroyed())return;refreshing=false;films=Catalogue.cached(this);catalogueStatus.setText(status+" • "+films.size()+" titles / videos");render();});},"grk-catalogue").start();}
 boolean saved(String title){return getPreferences(0).getBoolean(title,false);}
 void render(){results.removeAllViews();String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);int count=0;
 if(mode.equals("OTT providers")){add(results,text("Official websites • Availability depends on region and provider.",14,muted));for(String[] p:PROVIDERS){if(!(p[0]+" "+p[1]).toLowerCase(Locale.ROOT).contains(q))continue;LinearLayout c=card(p[0],p[1]);add(c,button("Open official provider",()->link(p[2])));count++;}}
 else{add(results,text(mode.equals("Watchlist")?"Your saved films":"Free open films and videos • No account required",14,muted));for(Catalogue.Film f:films){if(mode.equals("Watchlist")&&!saved(f.url))continue;if(!(f.title+" "+f.desc).toLowerCase(Locale.ROOT).contains(q))continue;LinearLayout c=card(f.title,f.desc);add(c,text(f.credits,12,muted));add(c,button("Play movie",()->{Intent i=new Intent(this,PlayerActivity.class);i.putExtra("title",f.title);i.putExtra("url",f.url);i.putExtra("credits",f.credits);startActivity(i);}));add(c,button(saved(f.url)?"Remove from watchlist":"Add to watchlist",()->{getPreferences(0).edit().putBoolean(f.url,!saved(f.url)).apply();render();}));add(c,button("Official film / credits",()->link(f.source)));count++;}}
 if(count==0)add(results,text("No results. Try another search or tab.",16,muted));}
 LinearLayout card(String title,String desc){LinearLayout c=vertical();c.setPadding(dp(14),dp(12),dp(14),dp(12));c.setBackground(shape(panel));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(10),0,dp(2));results.addView(c,p);TextView t=text(title,21,Color.WHITE);t.setTypeface(null,Typeface.BOLD);add(c,t);add(c,text(desc,14,muted));return c;}
}