package io.github.meemcode.meemload;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowManager;

/** The sheet that opens from another app's share menu: Video or Audio. */
public class ShareActivity extends BaseActivity {
    private String link;
    private boolean audio;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        CharSequence text = getIntent().getCharSequenceExtra(Intent.EXTRA_TEXT);
        link = findLink(text);
        if (link == null) { toast(getString(R.string.no_link)); finish(); return; }
        setContentView(R.layout.share);
        getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        getWindow().setGravity(Gravity.BOTTOM);
        ((android.widget.TextView) findViewById(R.id.owner)).setText("\u200E© 2026 " + MainActivity.OWNER);
        findViewById(R.id.video).setOnClickListener(v -> start(false));
        findViewById(R.id.audio).setOnClickListener(v -> start(true));
    }

    private void start(boolean wantAudio) {
        audio = wantAudio;
        if (!askPermissions()) return;
        go();
    }

    private void go() {
        download(link, audio);
        toast(getString(R.string.started));
        if (android.os.Build.VERSION.SDK_INT < 33 || checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == 0) finish();
    }

    @Override public void onRequestPermissionsResult(int code, String[] p, int[] r) {
        if (code == 1 && r.length > 0) { if (r[0] == 0) go(); else toast(getString(R.string.need_storage)); }
        if (code == 2) finish();
    }
}
