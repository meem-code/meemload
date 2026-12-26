package io.github.meemcode.meemload;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.widget.Toast;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

abstract class BaseActivity extends Activity {
    private static final Pattern LINK = Pattern.compile("https?://\\S+", Pattern.CASE_INSENSITIVE);

    @Override protected void attachBaseContext(Context c) { super.attachBaseContext(App.localized(c)); }

    static String findLink(CharSequence text) {
        Matcher m = LINK.matcher(text == null ? "" : text);
        return m.find() ? m.group() : null;
    }

    /** Asks for what this Android version needs. Returns false when saving is impossible until the user answers. */
    boolean askPermissions() {
        if (Build.VERSION.SDK_INT <= 28 && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
            return false;
        }
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2);
        return true;
    }

    void download(String link, boolean audio) {
        Intent i = new Intent(this, DownloadService.class).putExtra("link", link).putExtra("audio", audio);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
    }

    void open(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (Exception e) { toast(url); }
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
}
