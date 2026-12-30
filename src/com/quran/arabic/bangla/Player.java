package com.quran.arabic.bangla;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

/** Plays one surah ayah by ayah. */
final class Player implements AudioManager.OnAudioFocusChangeListener {
    interface Listener {
        void onAyah(int surah, int ayah);
        void onStopped(String error);
    }

    private static final String BASE = "https://everyayah.com/data/Alafasy_128kbps/";
    private final Context context;
    private final Listener listener;
    private final AudioManager audio;
    private MediaPlayer mp;
    int surah, ayah;
    private int last;

    Player(Context c, Listener l) {
        context = c.getApplicationContext();
        listener = l;
        audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
    }

    static String fileName(int s, int a) {
        return String.format(Locale.US, "%03d%03d.mp3", s, a);
    }

    static File file(Context c, int s, int a) {
        return new File(new File(c.getFilesDir(), "audio"), fileName(s, a));
    }

    boolean active() {
        return mp != null;
    }

    @SuppressWarnings("deprecation")
    void play(int s, int a, int count) {
        release();
        surah = s; ayah = a; last = count;
        audio.requestAudioFocus(this, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
        mp = new MediaPlayer();
        mp.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
        mp.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            public void onPrepared(MediaPlayer m) { m.start(); }
        });
        mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            public void onCompletion(MediaPlayer m) {
                if (ayah < last) play(surah, ayah + 1, last);
                else stop(null);
            }
        });
        mp.setOnErrorListener(new MediaPlayer.OnErrorListener() {
            public boolean onError(MediaPlayer m, int what, int extra) {
                stop("অডিও চালানো যায়নি। ইন্টারনেট সংযোগ দেখুন।");
                return true;
            }
        });
        try {
            File f = file(context, s, a);
            mp.setDataSource(f.exists() ? f.getAbsolutePath() : BASE + fileName(s, a));
            mp.prepareAsync();
            listener.onAyah(s, a);
        } catch (IOException e) {
            stop("অডিও চালানো যায়নি।");
        }
    }

    void stop(String error) {
        release();
        audio.abandonAudioFocus(this);
        listener.onStopped(error);
    }

    private void release() {
        if (mp != null) {
            mp.release();
            mp = null;
        }
    }

    public void onAudioFocusChange(int change) {
        if (change < 0 && mp != null) stop(null);
    }

    static void download(Context c, int s, int a) throws IOException {
        File target = file(c, s, a);
        if (target.exists()) return;
        target.getParentFile().mkdirs();
        File part = new File(target.getPath() + ".part");
        HttpURLConnection h = (HttpURLConnection) new URL(BASE + fileName(s, a)).openConnection();
        h.setConnectTimeout(20000);
        h.setReadTimeout(30000);
        try {
            if (h.getResponseCode() != 200) throw new IOException("HTTP " + h.getResponseCode());
            long expected = h.getContentLength();
            long got = 0;
            InputStream in = h.getInputStream();
            OutputStream out = new FileOutputStream(part);
            try {
                byte[] buf = new byte[16384];
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                    got += n;
                }
            } finally {
                out.close();
                in.close();
            }
            if (expected >= 0 && got != expected) throw new IOException("Incomplete download");
            if (!part.renameTo(target)) throw new IOException("Cannot save file");
        } finally {
            part.delete();
            h.disconnect();
        }
    }
}
