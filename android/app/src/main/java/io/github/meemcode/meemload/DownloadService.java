package io.github.meemcode.meemload;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import com.chaquo.python.PyException;
import com.chaquo.python.PyObject;
import com.chaquo.python.Python;
import com.chaquo.python.android.AndroidPlatform;
import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/** Downloads the links it is given, one after another, and saves each file. */
public class DownloadService extends Service {
    /** What the main screen shows. */
    static final int IDLE = 0, RUNNING = 1, SAVED = 2, FAILED = 3;
    static volatile int state = IDLE, percent;
    static volatile boolean savedAudio;
    static volatile String error;
    static volatile Uri saved;
    static volatile Runnable listener;

    private static final String CANCEL = "cancel";
    private static volatile boolean cancelled;
    private final ExecutorService queue = Executors.newSingleThreadExecutor();
    private final AtomicInteger waiting = new AtomicInteger();
    private final Handler main = new Handler(Looper.getMainLooper());
    private Context text;
    private NotificationManager notes;

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        text = App.localized(this);
        notes = getSystemService(NotificationManager.class);
    }

    @Override public int onStartCommand(Intent i, int flags, int id) {
        if (i != null && CANCEL.equals(i.getAction())) { cancelled = true; return START_NOT_STICKY; }
        Notification n = progress(0);
        if (Build.VERSION.SDK_INT >= 29) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC); else startForeground(1, n);
        if (i == null) { stopSelf(); return START_NOT_STICKY; }
        String link = i.getStringExtra("link");
        boolean audio = i.getBooleanExtra("audio", false);
        waiting.incrementAndGet();
        queue.execute(() -> {
            run(link, audio);
            main.post(() -> { if (waiting.decrementAndGet() == 0) { stopForeground(true); stopSelf(); } });
        });
        return START_NOT_STICKY;
    }

    @Override public void onDestroy() { queue.shutdown(); }

    private void run(String link, boolean audio) {
        cancelled = false;
        File work = new File(getCacheDir(), "download"), updates = new File(getFilesDir(), "yt-dlp");
        work.mkdirs();
        PyObject module = null;
        try {
            set(RUNNING, 0);
            if (!Python.isStarted()) Python.start(new AndroidPlatform(getApplicationContext()));
            module = Python.getInstance().getModule("meemload");
            String path = module.callAttr("download", link, audio ? "audio" : "video", work.getPath(), updates.getPath(), new Progress()).toString();
            if (path.isEmpty()) { set(IDLE, 0); return; }
            File file = new File(path);
            if (audio) file = Media.audioOnly(file, new File(work, "audio.m4a"));
            saved = Media.save(this, file, audio);
            savedAudio = audio;
            set(SAVED, 100);
            finished(text.getString(audio ? R.string.saved_audio : R.string.saved_video), saved, audio);
        } catch (PyException e) {
            fail(e.getMessage() == null ? "" : e.getMessage().replaceFirst("^\\w+: ", ""));
        } catch (Exception e) {
            fail(e.getMessage() == null ? e.toString() : e.getMessage());
        } finally {
            File[] left = work.listFiles();
            if (left != null) for (File f : left) f.delete();
        }
        updateDownloader(module, updates);
    }

    /** Looks for a newer yt-dlp once a day, or at once after a failure. Sites change often. */
    private void updateDownloader(PyObject module, File folder) {
        if (module == null) return;
        android.content.SharedPreferences p = getSharedPreferences("settings", MODE_PRIVATE);
        long now = System.currentTimeMillis();
        if (now - p.getLong("checked", 0) < (state == FAILED ? 3600_000L : 86400_000L)) return;
        try {
            module.callAttr("update", folder.getPath());
            p.edit().putLong("checked", now).apply();
        } catch (Exception ignored) { /* tried again with the next download */ }
    }

    /** Called from Python. */
    public class Progress {
        public boolean onProgress(int value) {
            if (value != percent) { set(RUNNING, value); notes.notify(1, progress(value)); }
            return !cancelled;
        }
    }

    private void set(int s, int p) {
        state = s; percent = p;
        main.post(() -> { Runnable l = listener; if (l != null) l.run(); });
    }

    private void fail(String reason) {
        error = reason.length() > 300 ? reason.substring(0, 300) : reason;
        set(FAILED, 0);
        notes.notify(3, note(App.DONE).setContentTitle(text.getString(R.string.failed)).setContentText(error)
                .setStyle(new Notification.BigTextStyle().bigText(error)).setContentIntent(app()).setAutoCancel(true).build());
    }

    private void finished(String title, Uri uri, boolean audio) {
        Intent view = Media.view(uri, audio);
        notes.notify((int) (System.currentTimeMillis() & 0xffffff) + 10, note(App.DONE).setContentTitle(title).setContentText(text.getString(R.string.tap_to_open))
                .setContentIntent(PendingIntent.getActivity(this, uri.hashCode(), view, PendingIntent.FLAG_IMMUTABLE)).setAutoCancel(true).build());
    }

    private PendingIntent app() { return PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE); }

    private Notification progress(int value) {
        PendingIntent stop = PendingIntent.getService(this, 1, new Intent(this, DownloadService.class).setAction(CANCEL), PendingIntent.FLAG_IMMUTABLE);
        return note(App.PROGRESS).setContentTitle(text.getString(R.string.downloading)).setProgress(100, value, value == 0).setOngoing(true)
                .setOnlyAlertOnce(true).setContentIntent(app())
                .addAction(new Notification.Action.Builder(null, text.getString(R.string.cancel), stop).build()).build();
    }

    @SuppressWarnings("deprecation")
    private Notification.Builder note(String channel) {
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, channel) : new Notification.Builder(this);
        return b.setSmallIcon(R.drawable.ic_note).setColor(0xff2338e0);
    }

    static void cancel() { cancelled = true; }
}
