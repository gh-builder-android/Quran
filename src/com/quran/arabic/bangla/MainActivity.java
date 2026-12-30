package com.quran.arabic.bangla;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity implements Player.Listener {
    private static final int GREEN = 0xFF0E5A46, GOLD = 0xFFD4A84B;

    private SharedPreferences prefs;
    private Typeface arabic;
    private Player player;
    private boolean dark, reading, destroyed;
    private volatile boolean downloading;
    private int bg, card, fg, sub, tab, surahId, searchRun;
    private ListView list;
    private BaseAdapter adapter;
    private TextView playButton;
    private String query = "";

    private static final class Row {
        String badge, title, subtitle, arabic;
        int surah, ayah;
        Row(String badge, String title, String subtitle, String arabic, int surah, int ayah) {
            this.badge = badge; this.title = title; this.subtitle = subtitle;
            this.arabic = arabic; this.surah = surah; this.ayah = ayah;
        }
    }

    @Override
    protected void onCreate(final Bundle state) {
        prefs = getSharedPreferences("quran", MODE_PRIVATE);
        dark = prefs.getBoolean("dark", false);
        setTheme(dark ? R.style.Dark : R.style.Light);
        super.onCreate(state);
        bg = dark ? 0xFF0F1614 : 0xFFF7F4EC;
        card = dark ? 0xFF1A2421 : 0xFFFFFFFF;
        fg = dark ? 0xFFF1EFE8 : 0xFF17211E;
        sub = dark ? 0xFFA7B4AF : 0xFF5E6B66;
        arabic = Typeface.createFromAsset(getAssets(), "amiri_quran.ttf");
        player = new Player(this, this);

        TextView loading = text("لا إله إلا الله\n\nলোড হচ্ছে…", 22, fg);
        loading.setGravity(Gravity.CENTER);
        loading.setBackgroundColor(bg);
        setContentView(loading);
        new Thread() {
            @Override
            public void run() {
                try {
                    Data.load(getApplicationContext());
                } catch (final Exception e) {
                    runOnUiThread(new Runnable() {
                        public void run() { toast("ডাটা লোড হয়নি: " + e.getMessage()); }
                    });
                    return;
                }
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (destroyed) return;
                        if (state != null && state.getInt("surah") > 0) {
                            openSurah(state.getInt("surah"), state.getInt("ayah"));
                        } else {
                            showHome();
                        }
                    }
                });
            }
        }.start();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (reading) {
            out.putInt("surah", surahId);
            out.putInt("ayah", currentAyah());
        }
    }

    // ---------- views ----------

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private TextView text(String s, float size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private GradientDrawable round(int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView button(String label, int color, View.OnClickListener l) {
        TextView t = text(label, 15, color);
        t.setGravity(Gravity.CENTER);
        t.setMinWidth(dp(48));
        t.setMinHeight(dp(48));
        t.setPadding(dp(10), 0, dp(10), 0);
        t.setOnClickListener(l);
        return t;
    }

    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private static LinearLayout.LayoutParams weight() {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
    }

    /** Green outer frame keeps content clear of the system bars. */
    private LinearLayout screen() {
        LinearLayout outer = column();
        outer.setFitsSystemWindows(true);
        outer.setBackgroundColor(GREEN);
        LinearLayout inner = column();
        inner.setBackgroundColor(bg);
        inner.setFocusableInTouchMode(true);
        outer.addView(inner, new LinearLayout.LayoutParams(-1, -1));
        setContentView(outer);
        return inner;
    }

    private ListView newList() {
        ListView v = new ListView(this);
        v.setDivider(null);
        v.setSelector(android.R.color.transparent);
        v.setClipToPadding(false);
        v.setPadding(0, dp(6), 0, dp(6));
        return v;
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    // ---------- home ----------

    private void showHome() {
        reading = false;
        if (player.active()) player.stop(null);
        LinearLayout root = screen();

        LinearLayout header = row();
        header.setBackgroundColor(GREEN);
        header.setPadding(dp(16), dp(8), dp(4), dp(8));
        TextView title = text("Quran", 24, 0xFFFFFFFF);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, weight());
        header.addView(button("সেটিংস", GOLD, new View.OnClickListener() {
            public void onClick(View v) { settings(); }
        }));
        root.addView(header);

        final int last = prefs.getInt("lastSurah", 0);
        if (last > 0) {
            final int a = prefs.getInt("lastAyah", 1);
            TextView resume = text("শেষ পড়া: সূরা " + Data.surahs.get(last - 1).bn + ", আয়াত " + Data.bnNum(a) + "  ›", 16, 0xFFFFFFFF);
            resume.setBackground(round(0xFF17735B, 14));
            resume.setPadding(dp(16), dp(14), dp(16), dp(14));
            resume.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { openSurah(last, a); }
            });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
            p.setMargins(dp(12), dp(10), dp(12), 0);
            root.addView(resume, p);
        }

        EditText search = new EditText(this);
        search.setHint("সূরা, আয়াত (২:২৫৫) বা শব্দ খুঁজুন");
        search.setSingleLine(true);
        search.setTextColor(fg);
        search.setHintTextColor(sub);
        search.setText(query);
        root.addView(search, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout tabs = row();
        final String[] names = {"সূরা", "পারা", "বুকমার্ক"};
        final TextView[] views = new TextView[3];
        for (int i = 0; i < 3; i++) {
            final int index = i;
            views[i] = button(names[i], fg, new View.OnClickListener() {
                public void onClick(View v) {
                    tab = index;
                    showHome();
                }
            });
            if (i == tab) {
                views[i].setBackground(round(GREEN, 24));
                views[i].setTextColor(0xFFFFFFFF);
            }
            LinearLayout.LayoutParams p = weight();
            p.setMargins(dp(6), 0, dp(6), 0);
            tabs.addView(views[i], p);
        }
        root.addView(tabs);

        list = newList();
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable s) {
                query = s.toString().trim();
                fillHome();
            }
        });
        fillHome();
    }

    private Row surahRow(Data.Surah s) {
        return new Row(Data.bnNum(s.id), s.bn,
                (s.meccan ? "মাক্কী" : "মাদানী") + " · " + Data.bnNum(s.count) + " আয়াত · " + s.meaning,
                s.ar, s.id, 1);
    }

    private Row ayahRow(Data.Ayah a, String subtitle) {
        return new Row(Data.bnNum(a.num), Data.surahs.get(a.surah - 1).bn + " " + Data.bnNum(a.surah) + ":" + Data.bnNum(a.num),
                subtitle, null, a.surah, a.num);
    }

    private void fillHome() {
        final int run = ++searchRun;
        List<Row> rows = new ArrayList<Row>();
        if (query.length() > 0) {
            search(run, query);
            return;
        }
        if (tab == 0) {
            for (Data.Surah s : Data.surahs) rows.add(surahRow(s));
        } else if (tab == 1) {
            for (int i = 0; i < 30; i++) {
                int[] j = Data.JUZ[i];
                rows.add(new Row(Data.bnNum(i + 1), "পারা " + Data.bnNum(i + 1),
                        "শুরু: সূরা " + Data.surahs.get(j[0] - 1).bn + ", আয়াত " + Data.bnNum(j[1]), null, j[0], j[1]));
            }
        } else {
            for (Data.Surah s : Data.surahs) {
                for (Data.Ayah a : s.ayahs) {
                    if (bookmarked(a)) rows.add(ayahRow(a, a.bn));
                }
            }
            if (rows.isEmpty()) rows.add(new Row("", "কোনো বুকমার্ক নেই", "আয়াতের নিচে বুকমার্ক চাপুন", null, 0, 0));
        }
        show(rows);
    }

    private static String latinDigits(String s) {
        StringBuilder b = new StringBuilder(s);
        for (int i = 0; i < b.length(); i++) {
            char c = b.charAt(i);
            if (c >= '\u09E6' && c <= '\u09EF') b.setCharAt(i, (char) ('0' + c - '\u09E6'));
        }
        return b.toString();
    }

    private void search(final int run, final String q) {
        new Thread() {
            @Override
            public void run() {
                final List<Row> rows = new ArrayList<Row>();
                String n = latinDigits(q).toLowerCase(Locale.US);
                if (n.matches("\\d{1,3}(\\s*[:ঃ]\\s*\\d{1,3})?")) {
                    String[] p = n.split("\\s*[:ঃ]\\s*");
                    int s = Integer.parseInt(p[0]);
                    if (s >= 1 && s <= 114) {
                        Data.Surah x = Data.surahs.get(s - 1);
                        if (p.length == 1) rows.add(surahRow(x));
                        else {
                            int a = Integer.parseInt(p[1]);
                            if (a >= 1 && a <= x.count) rows.add(ayahRow(x.ayahs.get(a - 1), x.ayahs.get(a - 1).bn));
                        }
                    }
                } else {
                    for (Data.Surah s : Data.surahs) {
                        if (s.bn.contains(q) || s.en.toLowerCase(Locale.US).contains(n) || s.ar.contains(q)) rows.add(surahRow(s));
                    }
                    if (q.length() >= 2) {
                        boolean isArabic = q.charAt(0) >= '\u0600' && q.charAt(0) <= '\u06FF';
                        String plain = Data.plain(q);
                        for (Data.Surah s : Data.surahs) {
                            for (Data.Ayah a : s.ayahs) {
                                if (run != searchRun || rows.size() >= 300) break;
                                boolean hit;
                                if (isArabic) {
                                    if (a.plain == null) a.plain = Data.plain(a.ar);
                                    hit = plain.length() > 0 && a.plain.contains(plain);
                                } else {
                                    hit = a.bn.contains(q) || a.en.toLowerCase(Locale.US).contains(n);
                                }
                                if (hit) rows.add(ayahRow(a, a.bn));
                            }
                        }
                    }
                }
                if (rows.isEmpty()) rows.add(new Row("", "কিছু পাওয়া যায়নি", "", null, 0, 0));
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (run == searchRun && !reading && !destroyed) show(rows);
                    }
                });
            }
        }.start();
    }

    private void show(final List<Row> rows) {
        list.setAdapter(new BaseAdapter() {
            public int getCount() { return rows.size(); }
            public Object getItem(int i) { return rows.get(i); }
            public long getItemId(int i) { return i; }
            public View getView(int i, View old, ViewGroup parent) {
                final Row r = rows.get(i);
                LinearLayout outer = column();
                outer.setPadding(dp(12), dp(4), dp(12), dp(4));
                LinearLayout box = row();
                box.setBackground(round(card, 14));
                box.setPadding(dp(12), dp(12), dp(14), dp(12));
                if (r.badge.length() > 0) {
                    TextView badge = text(r.badge, 14, GREEN);
                    badge.setGravity(Gravity.CENTER);
                    badge.setBackground(round(0x33D4A84B, 20));
                    if (dark) badge.setTextColor(GOLD);
                    box.addView(badge, new LinearLayout.LayoutParams(dp(40), dp(40)));
                }
                LinearLayout mid = column();
                mid.setPadding(dp(12), 0, dp(8), 0);
                TextView t = text(r.title, 17, fg);
                t.setTypeface(Typeface.DEFAULT_BOLD);
                mid.addView(t);
                TextView s = text(r.subtitle, 13, sub);
                s.setMaxLines(2);
                mid.addView(s);
                box.addView(mid, weight());
                if (r.arabic != null) {
                    TextView ar = text(r.arabic, 22, dark ? GOLD : GREEN);
                    ar.setTypeface(arabic);
                    box.addView(ar);
                }
                if (r.surah > 0) {
                    box.setOnClickListener(new View.OnClickListener() {
                        public void onClick(View v) { openSurah(r.surah, r.ayah); }
                    });
                }
                outer.addView(box);
                return outer;
            }
        });
    }

    // ---------- reader ----------

    private void openSurah(int id, int ayah) {
        if (player.active()) player.stop(null);
        InputMethodManager im = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (getCurrentFocus() != null) im.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        searchRun++;
        reading = true;
        surahId = id;
        final Data.Surah s = Data.surahs.get(id - 1);
        LinearLayout root = screen();

        LinearLayout header = row();
        header.setBackgroundColor(GREEN);
        header.addView(button("‹ ফিরুন", 0xFFFFFFFF, new View.OnClickListener() {
            public void onClick(View v) { showHome(); }
        }));
        TextView title = text(s.bn, 18, 0xFFFFFFFF);
        title.setGravity(Gravity.CENTER);
        title.setSingleLine(true);
        header.addView(title, weight());
        playButton = button("▶ শুনুন", GOLD, new View.OnClickListener() {
            public void onClick(View v) {
                if (player.active()) player.stop(null);
                else play(currentAyah());
            }
        });
        header.addView(playButton);
        header.addView(button("⋮", 0xFFFFFFFF, new View.OnClickListener() {
            public void onClick(View v) { readerMenu(); }
        }));
        root.addView(header);

        list = newList();
        adapter = new BaseAdapter() {
            public int getCount() { return s.count + 2; }
            public Object getItem(int i) { return i; }
            public long getItemId(int i) { return i; }
            @Override public int getViewTypeCount() { return 3; }
            @Override public int getItemViewType(int i) { return i == 0 ? 0 : i <= s.count ? 1 : 2; }
            public View getView(int i, View old, ViewGroup parent) {
                if (i == 0) return top(s);
                if (i <= s.count) return ayahView(s, s.ayahs.get(i - 1));
                return bottom(s);
            }
        };
        list.setAdapter(adapter);
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        list.setSelection(ayah <= 1 ? 0 : ayah);
        saveLast(Math.max(1, ayah));
        list.setOnScrollListener(new AbsListView.OnScrollListener() {
            public void onScrollStateChanged(AbsListView v, int state) {
                if (state == SCROLL_STATE_IDLE && reading) saveLast(currentAyah());
            }
            public void onScroll(AbsListView v, int a, int b, int c) {}
        });
    }

    private int currentAyah() {
        int i = list.getFirstVisiblePosition();
        View first = list.getChildAt(0);
        if (first != null && first.getBottom() < dp(80)) i++;
        return Math.max(1, Math.min(i, Data.surahs.get(surahId - 1).count));
    }

    private void saveLast(int ayah) {
        prefs.edit().putInt("lastSurah", surahId).putInt("lastAyah", ayah).apply();
    }

    private View top(Data.Surah s) {
        LinearLayout box = column();
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(16), dp(12), dp(16), dp(8));
        TextView name = text(s.ar, 34, dark ? GOLD : GREEN);
        name.setTypeface(arabic);
        name.setGravity(Gravity.CENTER);
        box.addView(name);
        TextView info = text(s.bn + " · " + s.meaning + " · " + Data.bnNum(s.count) + " আয়াত", 14, sub);
        info.setGravity(Gravity.CENTER);
        box.addView(info);
        if (s.id != 1 && s.id != 9) {
            TextView b = text(Data.surahs.get(0).ayahs.get(0).ar, prefs.getInt("arSize", 28), fg);
            b.setTypeface(arabic);
            b.setGravity(Gravity.CENTER);
            box.addView(b);
        }
        return box;
    }

    private View bottom(final Data.Surah s) {
        LinearLayout nav = row();
        nav.setPadding(dp(12), dp(12), dp(12), dp(24));
        if (s.id > 1) {
            nav.addView(button("‹ আগের সূরা", fg, new View.OnClickListener() {
                public void onClick(View v) { openSurah(s.id - 1, 1); }
            }), weight());
        }
        if (s.id < 114) {
            nav.addView(button("পরের সূরা ›", fg, new View.OnClickListener() {
                public void onClick(View v) { openSurah(s.id + 1, 1); }
            }), weight());
        }
        return nav;
    }

    private View ayahView(final Data.Surah s, final Data.Ayah a) {
        LinearLayout outer = column();
        outer.setPadding(dp(10), dp(5), dp(10), dp(5));
        LinearLayout box = column();
        boolean playing = player.active() && player.surah == a.surah && player.ayah == a.num;
        box.setBackground(round(playing ? (dark ? 0xFF2E4A3F : 0xFFE4F1E6) : card, 16));
        box.setPadding(dp(16), dp(8), dp(16), dp(2));

        box.addView(text(Data.bnNum(a.surah) + ":" + Data.bnNum(a.num), 13, sub));
        TextView ar = text(a.ar, prefs.getInt("arSize", 28), fg);
        ar.setTypeface(arabic);
        ar.setTextDirection(View.TEXT_DIRECTION_RTL);
        ar.setGravity(Gravity.RIGHT);
        ar.setLineSpacing(0, 1.15f);
        box.addView(ar, new LinearLayout.LayoutParams(-1, -2));
        int size = prefs.getInt("textSize", 17);
        if (prefs.getBoolean("bn", true)) {
            TextView t = text(a.bn, size, fg);
            t.setPadding(0, dp(10), 0, 0);
            box.addView(t);
        }
        if (prefs.getBoolean("en", false)) {
            TextView t = text(a.en, size - 2, sub);
            t.setPadding(0, dp(8), 0, 0);
            box.addView(t);
        }

        LinearLayout actions = row();
        int accent = dark ? GOLD : GREEN;
        actions.addView(button("▶ শুনুন", accent, new View.OnClickListener() {
            public void onClick(View v) { play(a.num); }
        }), weight());
        actions.addView(button(bookmarked(a) ? "★ বুকমার্ক" : "☆ বুকমার্ক", accent, new View.OnClickListener() {
            public void onClick(View v) {
                prefs.edit().putBoolean("b" + a.surah + ":" + a.num, !bookmarked(a)).apply();
                adapter.notifyDataSetChanged();
            }
        }), weight());
        actions.addView(button("কপি", accent, new View.OnClickListener() {
            public void onClick(View v) {
                ClipboardManager c = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                c.setPrimaryClip(ClipData.newPlainText("ayah", shareText(s, a)));
                toast("কপি হয়েছে");
            }
        }), weight());
        actions.addView(button("শেয়ার", accent, new View.OnClickListener() {
            public void onClick(View v) {
                Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, shareText(s, a));
                startActivity(Intent.createChooser(i, "শেয়ার"));
            }
        }), weight());
        box.addView(actions);
        outer.addView(box);
        return outer;
    }

    private String shareText(Data.Surah s, Data.Ayah a) {
        return a.ar + "\n\n" + a.bn + "\n\n(সূরা " + s.bn + " " + Data.bnNum(a.surah) + ":" + Data.bnNum(a.num) + ")";
    }

    private boolean bookmarked(Data.Ayah a) {
        return prefs.getBoolean("b" + a.surah + ":" + a.num, false);
    }

    // ---------- audio ----------

    private void play(int ayah) {
        player.play(surahId, ayah, Data.surahs.get(surahId - 1).count);
    }

    public void onAyah(int surah, int ayah) {
        if (!reading) return;
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        playButton.setText("■ থামান");
        list.setSelection(ayah);
        saveLast(ayah);
        adapter.notifyDataSetChanged();
    }

    public void onStopped(String error) {
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (error != null) toast(error);
        if (!reading || destroyed) return;
        playButton.setText("▶ শুনুন");
        adapter.notifyDataSetChanged();
    }

    private void download() {
        if (downloading) {
            toast("ডাউনলোড চলছে");
            return;
        }
        downloading = true;
        final Data.Surah s = Data.surahs.get(surahId - 1);
        toast("সূরা " + s.bn + " ডাউনলোড শুরু হলো");
        new Thread() {
            @Override
            public void run() {
                String result = "সূরা " + s.bn + " অফলাইনে প্রস্তুত";
                try {
                    for (int a = 1; a <= s.count; a++) Player.download(getApplicationContext(), s.id, a);
                } catch (Exception e) {
                    result = "ডাউনলোড সম্পূর্ণ হয়নি। আবার চেষ্টা করুন।";
                }
                downloading = false;
                final String message = result;
                runOnUiThread(new Runnable() {
                    public void run() { toast(message); }
                });
            }
        }.start();
    }

    // ---------- menus ----------

    private void readerMenu() {
        final String[] items = {"আয়াতে যান", "এই সূরার অডিও ডাউনলোড", "সেটিংস"};
        new AlertDialog.Builder(this).setItems(items, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface d, int which) {
                if (which == 0) jump();
                else if (which == 1) download();
                else settings();
            }
        }).show();
    }

    private void jump() {
        final EditText input = new EditText(this);
        final int count = Data.surahs.get(surahId - 1).count;
        input.setHint("১ থেকে " + Data.bnNum(count));
        input.setSingleLine(true);
        new AlertDialog.Builder(this).setTitle("আয়াত নম্বর").setView(input)
                .setPositiveButton("যান", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        String s = latinDigits(input.getText().toString().trim());
                        if (s.matches("\\d{1,3}")) {
                            int a = Integer.parseInt(s);
                            if (a >= 1 && a <= count) {
                                list.setSelection(a);
                                saveLast(a);
                                return;
                            }
                        }
                        toast("সঠিক আয়াত নম্বর দিন");
                    }
                }).show();
    }

    private void slider(LinearLayout box, final String label, final String key, int def, final int min, int max) {
        final TextView t = text(label + ": " + Data.bnNum(prefs.getInt(key, def)), 15, fg);
        SeekBar bar = new SeekBar(this);
        bar.setMax(max - min);
        bar.setProgress(prefs.getInt(key, def) - min);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int p, boolean user) {
                prefs.edit().putInt(key, p + min).apply();
                t.setText(label + ": " + Data.bnNum(p + min));
            }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {}
        });
        box.addView(t);
        box.addView(bar);
    }

    private CheckBox check(LinearLayout box, String label, String key, boolean def) {
        CheckBox c = new CheckBox(this);
        c.setText(label);
        c.setChecked(prefs.getBoolean(key, def));
        box.addView(c);
        return c;
    }

    private void settings() {
        LinearLayout box = column();
        box.setPadding(dp(20), dp(12), dp(20), 0);
        slider(box, "আরবি ফন্ট", "arSize", 28, 22, 48);
        slider(box, "অনুবাদের ফন্ট", "textSize", 17, 13, 28);
        final CheckBox bn = check(box, "বাংলা অনুবাদ", "bn", true);
        final CheckBox en = check(box, "English translation", "en", false);
        final CheckBox night = check(box, "ডার্ক মোড", "dark", false);
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.addView(box);
        new AlertDialog.Builder(this).setTitle("সেটিংস").setView(scroll)
                .setNeutralButton("তথ্যসূত্র", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) { sources(); }
                })
                .setPositiveButton("ঠিক আছে", null)
                .setOnDismissListener(new DialogInterface.OnDismissListener() {
                    public void onDismiss(DialogInterface d) {
                        boolean changed = night.isChecked() != dark;
                        prefs.edit().putBoolean("bn", bn.isChecked()).putBoolean("en", en.isChecked())
                                .putBoolean("dark", night.isChecked()).apply();
                        if (changed) recreate();
                        else if (reading) adapter.notifyDataSetChanged();
                    }
                }).show();
    }

    private void sources() {
        String s;
        try {
            java.util.Scanner in = new java.util.Scanner(getAssets().open("licenses.txt"), "UTF-8");
            s = in.useDelimiter("\\A").next();
            in.close();
        } catch (Exception e) {
            s = "";
        }
        new AlertDialog.Builder(this).setTitle("তথ্যসূত্র ও লাইসেন্স").setMessage(s).setPositiveButton("বন্ধ", null).show();
    }

    // ---------- lifecycle ----------

    @Override
    public void onBackPressed() {
        if (reading) showHome();
        else super.onBackPressed();
    }

    @Override
    protected void onStop() {
        if (reading) saveLast(currentAyah());
        if (player.active()) player.stop(null);
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        destroyed = true;
        super.onDestroy();
    }
}
