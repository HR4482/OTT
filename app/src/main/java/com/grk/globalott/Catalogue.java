package com.grk.globalott;
import android.content.Context;
import android.text.Html;
import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
public final class Catalogue {
 static final String BASE="https://storage.googleapis.com/gtv-videos-bucket/sample/";
 static final String[] CATEGORIES={"Blender movies","Blender Foundation Open Movie Projects","Public domain films"};
 static final class Film {final String title,desc,url,credits,source;Film(String t,String d,String u,String c,String s){title=t;desc=d;url=u;credits=c;source=s;}}
 static List<Film> seeds(){return new ArrayList<>(Arrays.asList(
 new Film("Big Buck Bunny","Animation • 2008 • 10 min",BASE+"BigBuckBunny.mp4","Blender Foundation • CC BY 3.0","https://peach.blender.org/about/"),
 new Film("Sintel","Fantasy • 2010 • 15 min",BASE+"Sintel.mp4","Blender Foundation • CC BY 3.0","https://studio.blender.org/films/sintel/"),
 new Film("Elephants Dream","Animation • 2006 • 11 min",BASE+"ElephantsDream.mp4","Blender Foundation • CC BY 2.5","https://studio.blender.org/films/elephants-dream/"),
 new Film("Tears of Steel","Science fiction • 2012 • 12 min",BASE+"TearsOfSteel.mp4","Blender Foundation • CC BY 3.0","https://studio.blender.org/films/tears-of-steel/")));}
 static boolean safeUrl(String s){return CataloguePolicy.safeUrl(s);}
 static boolean licenseAllowed(String s){return CataloguePolicy.licenseAllowed(s);}
 static String field(JSONObject o,String name){JSONObject a=o.optJSONObject(name);return a==null?"":Html.fromHtml(a.optString("value"),Html.FROM_HTML_MODE_LEGACY).toString().trim();}
 static List<Film> parse(String json)throws JSONException{
 List<Film> list=new ArrayList<>();JSONObject pages=new JSONObject(json).optJSONObject("query");if(pages==null)return list;pages=pages.optJSONObject("pages");if(pages==null)return list;
 Iterator<String> keys=pages.keys();while(keys.hasNext()){JSONObject p=pages.getJSONObject(keys.next());JSONArray a=p.optJSONArray("imageinfo");if(a==null||a.length()==0)continue;JSONObject i=a.getJSONObject(0);String url=i.optString("url"),source=i.optString("descriptionurl"),mime=i.optString("mime");JSONObject meta=i.optJSONObject("extmetadata");if(meta==null||!safeUrl(url)||!source.startsWith("https://commons.wikimedia.org/")||!mime.startsWith("video/"))continue;
 String license=field(meta,"LicenseShortName"),artist=field(meta,"Artist"),restrictions=field(meta,"Restrictions");if(!licenseAllowed(license)||!restrictions.isEmpty()||(artist.isEmpty()&&!license.equalsIgnoreCase("Public domain")&&!license.equalsIgnoreCase("PDM")))continue;
 String title=p.optString("title").replaceFirst("^File:","").replaceFirst("(?i)\\.(webm|ogv|mp4)$","");if(title.isEmpty())continue;list.add(new Film(title,"Open video • Wikimedia Commons",url,(artist.isEmpty()?"See source page":artist)+" • "+license,source));}return list;}
 static String request(String cat)throws Exception{
 String q="https://commons.wikimedia.org/w/api.php?action=query&format=json&generator=categorymembers&gcmtype=file&gcmlimit=50&prop=imageinfo&iiprop=url%7Cmime%7Cextmetadata&gcmtitle="+URLEncoder.encode("Category:"+cat,"UTF-8");
 HttpURLConnection c=(HttpURLConnection)new URL(q).openConnection();c.setConnectTimeout(8000);c.setReadTimeout(12000);c.setInstanceFollowRedirects(false);c.setRequestProperty("User-Agent","GRKGlobalOTT/2.0 (open cinema Android client)");
 try{if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode());try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){out.write(b,0,n);if(out.size()>6000000)throw new IOException("Response too large");}return new String(out.toByteArray(),StandardCharsets.UTF_8);}}finally{c.disconnect();}}
 static List<Film> cached(Context c){List<Film> all=seeds();try{JSONArray a=new JSONArray(c.getSharedPreferences("catalogue",0).getString("items","[]"));for(int n=0;n<a.length();n++){JSONObject i=a.getJSONObject(n);if(safeUrl(i.getString("url"))&&i.getString("source").startsWith("https://commons.wikimedia.org/"))all.add(new Film(i.getString("title"),i.getString("desc"),i.getString("url"),i.getString("credits"),i.getString("source")));}}catch(Exception ignored){}return all;}
 static boolean fresh(Context c){long age=System.currentTimeMillis()-c.getSharedPreferences("catalogue",0).getLong("updated",0);return age>=0&&age<3600000;}
 static int refresh(Context c)throws Exception{Map<String,Film> found=new LinkedHashMap<>();int success=0;for(String category:CATEGORIES){try{for(Film f:parse(request(category)))found.put(f.url,f);success++;}catch(Exception ignored){}}
 if(success!=CATEGORIES.length||found.isEmpty())throw new IOException("Catalogue source unavailable or returned no eligible videos");JSONArray a=new JSONArray();for(Film f:found.values()){JSONObject i=new JSONObject();i.put("title",f.title);i.put("desc",f.desc);i.put("url",f.url);i.put("credits",f.credits);i.put("source",f.source);a.put(i);}c.getSharedPreferences("catalogue",0).edit().putString("items",a.toString()).putLong("updated",System.currentTimeMillis()).apply();return found.size();}
}