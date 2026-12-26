package io.github.meemcode.meemload;

import android.app.AlertDialog;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

public class MainActivity extends BaseActivity {
    // Owner details: change only these.
    static final String OWNER = "Meem Code", FACEBOOK = "https://www.facebook.com/meem.code/", WHATSAPP = "9647818944664",
            CODE = "https://github.com/meem-code/meemload";

    private EditText link;
    private Button video, audio, go;
    private View result, open, share;
    private ProgressBar bar;
    private TextView status;
    private boolean wantAudio;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.main);
        link = findViewById(R.id.link);
        video = findViewById(R.id.video);
        audio = findViewById(R.id.audio);
        go = findViewById(R.id.go);
        result = findViewById(R.id.result);
        bar = findViewById(R.id.bar);
        status = findViewById(R.id.status);
        open = findViewById(R.id.open);
        share = findViewById(R.id.share);
        choose(b != null && b.getBoolean("audio"));
        video.setOnClickListener(v -> choose(false));
        audio.setOnClickListener(v -> choose(true));
        findViewById(R.id.paste).setOnClickListener(v -> paste());
        go.setOnClickListener(v -> start());
        findViewById(R.id.rights).setOnClickListener(v -> about());
        ((TextView) findViewById(R.id.owner)).setText(getString(R.string.made_by, OWNER));
        findViewById(R.id.facebook).setOnClickListener(v -> open(FACEBOOK));
        findViewById(R.id.whatsapp).setOnClickListener(v -> open(whatsapp()));
        findViewById(R.id.language).setOnClickListener(v -> {
            getSharedPreferences("settings", MODE_PRIVATE).edit().putString("language", App.language(this).equals("ar") ? "en" : "ar").apply();
            recreate();
        });
        open.setOnClickListener(v -> { try { startActivity(Media.view(DownloadService.saved, DownloadService.savedAudio)); } catch (Exception e) { toast(getString(R.string.no_app)); } });
        share.setOnClickListener(v -> startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType(DownloadService.savedAudio ? "audio/mp4" : "video/mp4")
                .putExtra(Intent.EXTRA_STREAM, DownloadService.saved).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION), null)));
    }

    @Override protected void onSaveInstanceState(Bundle b) { super.onSaveInstanceState(b); b.putBoolean("audio", wantAudio); }
    @Override protected void onResume() { super.onResume(); DownloadService.listener = this::show; show(); }
    @Override protected void onPause() { DownloadService.listener = null; super.onPause(); }

    private void choose(boolean a) {
        wantAudio = a;
        video.setSelected(!a);
        audio.setSelected(a);
    }

    private void paste() {
        ClipboardManager c = getSystemService(ClipboardManager.class);
        CharSequence t = c.hasPrimaryClip() && c.getPrimaryClip().getItemCount() > 0 ? c.getPrimaryClip().getItemAt(0).coerceToText(this) : "";
        String l = findLink(t);
        if (l == null) toast(getString(R.string.no_link)); else link.setText(l);
    }

    private void start() {
        if (DownloadService.state == DownloadService.RUNNING) { DownloadService.cancel(); return; }
        String l = findLink(link.getText());
        if (l == null) { link.setError(getString(R.string.bad_link)); link.requestFocus(); return; }
        getSystemService(InputMethodManager.class).hideSoftInputFromWindow(link.getWindowToken(), 0);
        if (askPermissions()) download(l, wantAudio);
    }

    @Override public void onRequestPermissionsResult(int code, String[] p, int[] r) {
        if (code == 1 && r.length > 0) { if (r[0] == 0) start(); else toast(getString(R.string.need_storage)); }
    }

    private void show() {
        int s = DownloadService.state;
        result.setVisibility(s == DownloadService.IDLE ? View.GONE : View.VISIBLE);
        go.setText(s == DownloadService.RUNNING ? R.string.cancel : R.string.download);
        bar.setVisibility(s == DownloadService.RUNNING ? View.VISIBLE : View.GONE);
        bar.setIndeterminate(DownloadService.percent == 0);
        bar.setProgress(DownloadService.percent);
        int done = s == DownloadService.SAVED && DownloadService.saved != null ? View.VISIBLE : View.GONE;
        open.setVisibility(done);
        share.setVisibility(done);
        if (s == DownloadService.RUNNING) status.setText(DownloadService.percent == 0 ? getString(R.string.preparing) : getString(R.string.percent, DownloadService.percent));
        if (s == DownloadService.SAVED) status.setText(DownloadService.savedAudio ? R.string.saved_audio : R.string.saved_video);
        if (s == DownloadService.FAILED) status.setText(getString(R.string.failed) + "\n" + DownloadService.error);
    }

    private String whatsapp() { return "https://wa.me/" + WHATSAPP + "?text=" + android.net.Uri.encode(getString(R.string.order)); }

    private void about() {
        String[] items = {getString(R.string.facebook), getString(R.string.whatsapp, WHATSAPP), getString(R.string.code)};
        String[] urls = {FACEBOOK, whatsapp(), CODE};
        String version = "";
        try { version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName; } catch (Exception ignored) { }
        new AlertDialog.Builder(this).setTitle("\u200E© 2026 " + OWNER + " · " + version).setItems(items, (d, i) -> open(urls[i])).setPositiveButton(R.string.close, null).show();
    }
}
