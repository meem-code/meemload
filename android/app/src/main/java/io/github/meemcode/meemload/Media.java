package io.github.meemcode.meemload;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

final class Media {
    private Media() {}

    /** Copies the AAC sound of a file into an .m4a file, without encoding it again. */
    static File audioOnly(File in, File out) throws IOException {
        MediaExtractor x = new MediaExtractor();
        try {
            x.setDataSource(in.getPath());
            for (int t = 0; t < x.getTrackCount(); t++) {
                MediaFormat f = x.getTrackFormat(t);
                if (!MediaFormat.MIMETYPE_AUDIO_AAC.equals(f.getString(MediaFormat.KEY_MIME))) continue;
                x.selectTrack(t);
                MediaMuxer m = new MediaMuxer(out.getPath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
                try {
                    int track = m.addTrack(f);
                    m.start();
                    ByteBuffer b = ByteBuffer.allocate(1 << 20);
                    MediaCodec.BufferInfo i = new MediaCodec.BufferInfo();
                    while ((i.size = x.readSampleData(b, 0)) >= 0) {
                        i.presentationTimeUs = x.getSampleTime();
                        i.flags = (x.getSampleFlags() & MediaExtractor.SAMPLE_FLAG_SYNC) != 0 ? MediaCodec.BUFFER_FLAG_KEY_FRAME : 0;
                        m.writeSampleData(track, b, i);
                        x.advance();
                    }
                    m.stop();
                } finally { m.release(); }
                return out;
            }
        } finally { x.release(); }
        throw new IOException("This video has no sound that can be saved");
    }

    /** Puts the file in Movies/MeemLoad or Music/MeemLoad, where the gallery and music apps find it. */
    static Uri save(Context c, File file, boolean audio) throws IOException {
        String ext = file.getName().substring(file.getName().lastIndexOf('.') + 1);
        String name = "MeemLoad-" + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date()) + "." + ext;
        String dir = audio ? Environment.DIRECTORY_MUSIC : Environment.DIRECTORY_MOVIES;
        String type = audio ? "audio/mp4" : ext.equals("webm") ? "video/webm" : "video/mp4";
        Uri table = audio ? MediaStore.Audio.Media.EXTERNAL_CONTENT_URI : MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
        ContentResolver r = c.getContentResolver();
        ContentValues v = new ContentValues();
        v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        v.put(MediaStore.MediaColumns.MIME_TYPE, type);
        if (Build.VERSION.SDK_INT >= 29) {
            v.put(MediaStore.MediaColumns.RELATIVE_PATH, dir + "/MeemLoad");
            v.put(MediaStore.MediaColumns.IS_PENDING, 1);
            Uri u = r.insert(table, v);
            if (u == null) throw new IOException("The file could not be saved");
            try (OutputStream o = r.openOutputStream(u)) { copy(file, o); }
            catch (IOException e) { r.delete(u, null, null); throw e; }
            v.clear();
            v.put(MediaStore.MediaColumns.IS_PENDING, 0);
            r.update(u, v, null, null);
            return u;
        }
        File folder = new File(Environment.getExternalStoragePublicDirectory(dir), "MeemLoad"), target = new File(folder, name);
        folder.mkdirs();
        try (OutputStream o = new FileOutputStream(target)) { copy(file, o); }
        v.put(MediaStore.MediaColumns.DATA, target.getPath());
        return r.insert(table, v);
    }

    static Intent view(Uri u, boolean audio) {
        return new Intent(Intent.ACTION_VIEW).setDataAndType(u, audio ? "audio/mp4" : "video/mp4").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
    }

    private static void copy(File from, OutputStream to) throws IOException {
        try (InputStream in = new FileInputStream(from)) {
            byte[] b = new byte[1 << 16];
            for (int n; (n = in.read(b)) > 0; ) to.write(b, 0, n);
        }
    }
}
