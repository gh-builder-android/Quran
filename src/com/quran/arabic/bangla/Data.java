package com.quran.arabic.bangla;

import android.content.Context;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

final class Data {
    static final class Ayah {
        int surah, num;
        String ar, bn, en, plain;
    }

    static final class Surah {
        int id, count;
        String ar, bn, en, meaning;
        boolean meccan;
        final List<Ayah> ayahs = new ArrayList<Ayah>();
    }

    /** First ayah of each of the 30 juz: {surah, ayah}. */
    static final int[][] JUZ = {
        {1,1},{2,142},{2,253},{3,93},{4,24},{4,148},{5,82},{6,111},{7,88},{8,41},
        {9,93},{11,6},{12,53},{15,1},{17,1},{18,75},{21,1},{23,1},{25,21},{27,56},
        {29,46},{33,31},{36,28},{39,32},{41,47},{46,1},{51,31},{58,1},{67,1},{78,1}};

    static volatile List<Surah> surahs;

    static synchronized void load(Context c) throws IOException {
        if (surahs != null) return;
        List<Surah> list = new ArrayList<Surah>();
        for (String[] f : rows(c, "surahs.tsv")) {
            Surah s = new Surah();
            s.id = Integer.parseInt(f[0]);
            s.ar = f[1]; s.bn = f[2]; s.en = f[3]; s.meaning = f[4];
            s.meccan = f[5].equals("meccan");
            s.count = Integer.parseInt(f[6]);
            list.add(s);
        }
        for (String[] f : rows(c, "quran.tsv")) {
            Ayah a = new Ayah();
            a.surah = Integer.parseInt(f[0]);
            a.num = Integer.parseInt(f[1]);
            a.ar = f[2]; a.bn = f[3]; a.en = f[4];
            list.get(a.surah - 1).ayahs.add(a);
        }
        int total = 0;
        for (Surah s : list) {
            if (s.ayahs.size() != s.count) throw new IOException("Broken data in surah " + s.id);
            total += s.count;
        }
        if (list.size() != 114 || total != 6236) throw new IOException("Quran data is incomplete");
        surahs = list;
    }

    private static List<String[]> rows(Context c, String name) throws IOException {
        List<String[]> out = new ArrayList<String[]>();
        BufferedReader r = new BufferedReader(new InputStreamReader(c.getAssets().open(name), "UTF-8"));
        try {
            String line;
            while ((line = r.readLine()) != null) out.add(line.split("\t", -1));
        } finally {
            r.close();
        }
        return out;
    }

    /** Arabic without vowel marks, for searching. */
    static String plain(String s) {
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (Character.getType(ch) == Character.NON_SPACING_MARK || ch == '\u0640'
                    || ch == '\u06E5' || ch == '\u06E6' || ch == '\u2009') continue;
            if (ch == '\u0671' || ch == '\u0623' || ch == '\u0625' || ch == '\u0622') ch = '\u0627';
            b.append(ch);
        }
        return b.toString();
    }

    static String bnNum(int n) {
        char[] c = Integer.toString(n).toCharArray();
        for (int i = 0; i < c.length; i++) c[i] = (char) ('\u09E6' + c[i] - '0');
        return new String(c);
    }

    private Data() {}
}
