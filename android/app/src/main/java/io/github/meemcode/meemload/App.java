package io.github.meemcode.meemload;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import java.util.Locale;

public class App extends Application {
    static final String PROGRESS = "progress", DONE = "done";

    @Override public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= 26) {
            Context c = localized(this);
            NotificationManager m = getSystemService(NotificationManager.class);
            m.createNotificationChannel(new NotificationChannel(PROGRESS, c.getString(R.string.channel_progress), NotificationManager.IMPORTANCE_LOW));
            m.createNotificationChannel(new NotificationChannel(DONE, c.getString(R.string.channel_done), NotificationManager.IMPORTANCE_DEFAULT));
        }
    }

    /** "ar" or "en": the language picked in the app, or else the phone's. */
    static String language(Context c) {
        String saved = c.getSharedPreferences("settings", MODE_PRIVATE).getString("language", null);
        if (saved != null) return saved;
        return android.content.res.Resources.getSystem().getConfiguration().locale.getLanguage().equals("ar") ? "ar" : "en";
    }

    static Context localized(Context c) {
        Configuration k = new Configuration(c.getResources().getConfiguration());
        // Western digits, as on the website
        Locale l = Locale.forLanguageTag(language(c).equals("ar") ? "ar-u-nu-latn" : "en");
        k.setLocale(l);
        k.setLayoutDirection(l);
        return c.createConfigurationContext(k);
    }
}
