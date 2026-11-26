package com.grk.globalott;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.core.app.ActivityScenario;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class SmokeTest {
 @Test public void launch(){try(ActivityScenario<MainActivity> a=ActivityScenario.launch(MainActivity.class)){a.onActivity(x->assertNotNull(x.findViewById(android.R.id.content)));}}
 @Test public void urlAllowlist(){assertTrue(Catalogue.safeUrl(Catalogue.BASE+"Sintel.mp4"));assertFalse(Catalogue.safeUrl("https://upload.wikimedia.org.evil.example/wikipedia/commons/file.webm"));assertFalse(Catalogue.safeUrl("http://upload.wikimedia.org/wikipedia/commons/file.webm"));assertFalse(Catalogue.safeUrl(null));}
 @Test public void licenses(){assertTrue(Catalogue.licenseAllowed("CC BY-SA 4.0"));assertTrue(Catalogue.licenseAllowed("Public domain"));assertFalse(Catalogue.licenseAllowed("CC BY-NC 4.0"));assertFalse(Catalogue.licenseAllowed("All rights reserved"));}
 @Test public void parser() throws Exception {String fixture="{\"query\":{\"pages\":{\"1\":{\"title\":\"File:Test.webm\",\"imageinfo\":[{\"url\":\"https://upload.wikimedia.org/wikipedia/commons/a/ab/Test.webm\",\"descriptionurl\":\"https://commons.wikimedia.org/wiki/File:Test.webm\",\"mime\":\"video/webm\",\"extmetadata\":{\"LicenseShortName\":{\"value\":\"CC BY 4.0\"},\"Artist\":{\"value\":\"Example artist\"}}}]}}}}";assertEquals(1,Catalogue.parse(fixture).size());assertEquals(0,Catalogue.parse(fixture.replace("CC BY 4.0","CC BY-NC 4.0")).size());}
}