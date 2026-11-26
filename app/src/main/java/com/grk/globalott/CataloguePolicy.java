package com.grk.globalott;
import java.net.URI;
import java.util.Locale;
final class CataloguePolicy {
 static boolean safeUrl(String s){try{URI u=new URI(s);if(!"https".equals(u.getScheme())||u.getUserInfo()!=null||u.getPort()!=-1)return false;String p=u.getPath();return ("storage.googleapis.com".equals(u.getHost())&&p.startsWith("/gtv-videos-bucket/sample/")&&p.endsWith(".mp4"))||("upload.wikimedia.org".equals(u.getHost())&&p.startsWith("/wikipedia/commons/")&&(p.toLowerCase(Locale.ROOT).endsWith(".webm")||p.toLowerCase(Locale.ROOT).endsWith(".mp4")||p.toLowerCase(Locale.ROOT).endsWith(".ogv")));}catch(Exception e){return false;}}
 static boolean licenseAllowed(String license){return license.matches("(?i)CC BY(?:-SA)? (?:2\\.0|2\\.5|3\\.0|4\\.0)")||license.equalsIgnoreCase("CC0")||license.equalsIgnoreCase("CC0 1.0")||license.equalsIgnoreCase("Public domain")||license.equalsIgnoreCase("PDM");}
}