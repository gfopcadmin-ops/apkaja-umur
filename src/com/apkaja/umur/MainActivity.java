package com.apkaja.umur;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;

/**
 * Kalkulator Umur & Tanggal - APK Aja (com.apkaja.umur)
 * 1) Umur lengkap + hitung mundur ulang tahun, 2) selisih dua tanggal, 3) tambah/kurang hari.
 * Validasi kalender Gregorian (tahun kabisat, tanggal mustahil). Tanpa iklan, tanpa izin.
 */
public class MainActivity extends Activity {

    private static final int BG = 0xFF110B26;
    private static final int CARD = 0xFF1E1740;
    private static final int ACCENT = 0xFF9B7BF7;
    private static final int GOLD = 0xFFF4C95D;
    private static final int TEXT = 0xFFF3F1FC;
    private static final int MUTED = 0xFFA9A2CB;
    private static final int DARK = 0xFF130A2E;

    private static final String[] HARI = {"Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"};
    private static final String[] BULAN = {"Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember"};

    private final DecimalFormat f0 = df("0");

    private SharedPreferences prefs;
    private EditText[] eLahir, eFrom, eTo, eAdd;
    private EditText eDays;
    private TextView tvUmurBig, tvUmur, tvDiff, tvAdd;

    private static DecimalFormat df(String pattern) {
        DecimalFormatSymbols s = new DecimalFormatSymbols(new Locale("id", "ID"));
        s.setGroupingSeparator('.');
        s.setDecimalSeparator(',');
        return new DecimalFormat(pattern, s);
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable round(int fill, int stroke, float r) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(dp(r));
        if (stroke != 0) g.setStroke(dp(1.2f), stroke);
        return g;
    }

    private TextView label(String s, int color, float size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(size);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private EditText num(String hint, String value, float weight) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setTextColor(TEXT);
        e.setHintTextColor(0xFF7C74A8);
        e.setTextSize(17);
        e.setGravity(Gravity.CENTER);
        e.setSingleLine(true);
        e.setBackground(round(0xFF160F33, 0x559B7BF7, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(50), weight);
        lp.leftMargin = dp(3);
        lp.rightMargin = dp(3);
        e.setLayoutParams(lp);
        return e;
    }

    private EditText[] dateRow(LinearLayout parent, String dd, String mm, String yyyy, float[] weights) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(8);
        parent.addView(row, rlp);
        EditText d = num("HH", dd, weights[0]);
        EditText m = num("BB", mm, weights[1]);
        EditText y = num("TTTT", yyyy, weights[2]);
        row.addView(d);
        row.addView(m);
        row.addView(y);
        return new EditText[]{d, m, y};
    }

    private void cardTitle(LinearLayout card, String s, int top) {
        TextView t = label(s, TEXT, 15, true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(top);
        card.addView(t, lp);
    }

    private LinearLayout card(LinearLayout root, int topMargin) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(round(CARD, 0, 22));
        c.setPadding(dp(16), dp(16), dp(16), dp(18));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(topMargin);
        root.addView(c, lp);
        return c;
    }

    private TextView button(LinearLayout parent, String text) {
        TextView b = label(text, DARK, 17, true);
        b.setGravity(Gravity.CENTER);
        b.setBackground(round(ACCENT, 0, 16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54));
        lp.topMargin = dp(16);
        parent.addView(b, lp);
        return b;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("umur", MODE_PRIVATE);

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(24));
        sv.addView(root);

        root.addView(label("Kalkulator Umur & Tanggal", GOLD, 23, true));
        root.addView(label("Umur lengkap \u2022 ulang tahun \u2022 selisih tanggal \u2022 tambah hari", MUTED, 12, false));

        // ---- Kartu 1: umur ----
        LinearLayout c1 = card(root, 18);
        cardTitle(c1, "Tanggal lahir (hari / bulan / tahun)", 0);
        eLahir = dateRow(c1, prefs.getString("bd", ""), prefs.getString("bm", ""), prefs.getString("by", ""), new float[]{1f, 1f, 1.4f});
        TextView b1 = button(c1, "Hitung Umur");
        b1.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { hitungUmur(); } });

        LinearLayout res = new LinearLayout(this);
        res.setOrientation(LinearLayout.VERTICAL);
        res.setBackground(round(0xFF160F33, 0x559B7BF7, 22));
        res.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams reslp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        reslp.topMargin = dp(14);
        root.addView(res, reslp);
        res.addView(label("Umur", GOLD, 12, true));
        tvUmurBig = label("\u2014", TEXT, 20, true);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(4);
        res.addView(tvUmurBig, tlp);
        tvUmur = label("Isi tanggal lahir lalu tekan Hitung Umur.", MUTED, 14, false);
        tvUmur.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams t2lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        t2lp.topMargin = dp(8);
        res.addView(tvUmur, t2lp);

        // ---- Kartu 2: selisih dua tanggal ----
        LinearLayout c2 = card(root, 14);
        cardTitle(c2, "Selisih dua tanggal", 0);
        TextView sub = label("Dari tanggal", MUTED, 12, false);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(10);
        c2.addView(sub, slp);
        eFrom = dateRow(c2, prefs.getString("fd", ""), prefs.getString("fm", ""), prefs.getString("fy", ""), new float[]{1f, 1f, 1.4f});
        TextView sub2 = label("Sampai tanggal", MUTED, 12, false);
        LinearLayout.LayoutParams slp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp2.topMargin = dp(10);
        c2.addView(sub2, slp2);
        eTo = dateRow(c2, prefs.getString("td", ""), prefs.getString("tm", ""), prefs.getString("ty", ""), new float[]{1f, 1f, 1.4f});
        TextView b2 = button(c2, "Hitung Selisih");
        b2.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { hitungSelisih(); } });
        tvDiff = label("", TEXT, 14, false);
        tvDiff.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams dflp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dflp.topMargin = dp(10);
        c2.addView(tvDiff, dflp);

        // ---- Kartu 3: tambah/kurang hari ----
        LinearLayout c3 = card(root, 14);
        cardTitle(c3, "Tambah / kurang hari dari tanggal", 0);
        eAdd = dateRow(c3, prefs.getString("ad", ""), prefs.getString("am", ""), prefs.getString("ay", ""), new float[]{1f, 1f, 1.4f});
        LinearLayout rowAdd = new LinearLayout(this);
        rowAdd.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams ralp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ralp.topMargin = dp(8);
        c3.addView(rowAdd, ralp);
        eDays = num("Jumlah hari, mis. 30 atau -7", prefs.getString("days", ""), 1f);
        eDays.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(50)));
        rowAdd.addView(eDays);
        TextView b3 = button(c3, "Hitung Tanggal");
        b3.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { hitungTambah(); } });
        tvAdd = label("", TEXT, 14, false);
        tvAdd.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams adlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        adlp.topMargin = dp(10);
        c3.addView(tvAdd, adlp);

        LinearLayout note = LinearLayout.class.cast(card(root, 14));
        note.addView(label("Catatan", TEXT, 14, true));
        TextView n1 = label("\u2022 Umur dihitung dalam tahun, bulan, dan hari penuh sampai hari ini (zona waktu perangkat).\n"
                + "\u2022 Tanggal yang mustahil (mis. 31 Februari atau 29 Februari di tahun bukan kabisat) ditolak.\n"
                + "\u2022 Selisih dan tambah/kurang hari memakai kalender Masehi Gregorian.", MUTED, 13, false);
        n1.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams n1lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        n1lp.topMargin = dp(6);
        note.addView(n1, n1lp);

        TextView footer = label("APK Aja \u2022 apkaja.com \u2022 v1.0.0", 0xFF645C8C, 11, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = dp(18);
        root.addView(footer, flp);

        setContentView(sv);

        if (prefs.getString("by", "").length() > 0) hitungUmur();
    }

    /** @return [tahun, bulan(0-11), hari] atau null bila tidak valid */
    private static int[] parse(EditText[] es) {
        String ds = es[0].getText().toString().trim();
        String ms = es[1].getText().toString().trim();
        String ys = es[2].getText().toString().trim();
        if (ds.isEmpty() || ms.isEmpty() || ys.isEmpty()) return null;
        int d, m, y;
        try {
            d = Integer.parseInt(ds);
            m = Integer.parseInt(ms);
            y = Integer.parseInt(ys);
        } catch (NumberFormatException e) {
            return null;
        }
        if (y < 1900 || y > 2200 || m < 1 || m > 12 || d < 1 || d > 31) return null;
        GregorianCalendar c = new GregorianCalendar();
        c.setLenient(false);
        c.clear();
        c.set(y, m - 1, d);
        try {
            c.getTimeInMillis();
        } catch (IllegalArgumentException e) {
            return null;
        }
        return new int[]{y, m - 1, d};
    }

    private static Calendar cal(int[] ymd) {
        GregorianCalendar c = new GregorianCalendar();
        c.clear();
        c.set(ymd[0], ymd[1], ymd[2]);
        return c;
    }

    private static String format(Calendar c) {
        return HARI[c.get(Calendar.DAY_OF_WEEK) - 1] + ", " + c.get(Calendar.DAY_OF_MONTH) + " " + BULAN[c.get(Calendar.MONTH)] + " " + c.get(Calendar.YEAR);
    }

    private void hitungUmur() {
        int[] bd = parse(eLahir);
        if (bd == null) {
            tvUmurBig.setText("Tanggal tidak valid");
            tvUmur.setText("Isi hari (1\u201331), bulan (1\u201312), tahun (4 digit). Contoh: 17 / 8 / 2000. Pastikan tanggal ada di kalender.");
            return;
        }
        Calendar lahir = cal(bd);
        Calendar now = new GregorianCalendar();
        if (lahir.after(now)) {
            tvUmurBig.setText("Tanggal lahir di masa depan");
            tvUmur.setText("Tanggal lahir tidak boleh melewati hari ini.");
            return;
        }
        prefs.edit().putString("bd", eLahir[0].getText().toString().trim()).putString("bm", eLahir[1].getText().toString().trim()).putString("by", eLahir[2].getText().toString().trim()).apply();

        int y = now.get(Calendar.YEAR) - lahir.get(Calendar.YEAR);
        int m = now.get(Calendar.MONTH) - lahir.get(Calendar.MONTH);
        int d = now.get(Calendar.DAY_OF_MONTH) - lahir.get(Calendar.DAY_OF_MONTH);
        if (d < 0) {
            m--;
            Calendar prev = (Calendar) now.clone();
            prev.add(Calendar.MONTH, -1);
            d += prev.getActualMaximum(Calendar.DAY_OF_MONTH);
        }
        if (m < 0) { y--; m += 12; }
        if (y < 0) { y = 0; }

        Calendar a = (Calendar) lahir.clone();
        a.set(Calendar.HOUR_OF_DAY, 0); a.set(Calendar.MINUTE, 0); a.set(Calendar.SECOND, 0); a.set(Calendar.MILLISECOND, 0);
        Calendar t = (Calendar) now.clone();
        t.set(Calendar.HOUR_OF_DAY, 0); t.set(Calendar.MINUTE, 0); t.set(Calendar.SECOND, 0); t.set(Calendar.MILLISECOND, 0);
        long days = Math.round((t.getTimeInMillis() - a.getTimeInMillis()) / 86400000.0);

        // Ulang tahun berikutnya. Lahir 29 Feb: pada tahun non-kabisat dihitung 28 Feb (lihat clamping di bawah).
        Calendar next = (Calendar) lahir.clone();
        next.set(Calendar.YEAR, now.get(Calendar.YEAR));
        int maxDay = next.getActualMaximum(Calendar.DAY_OF_MONTH);
        if (next.get(Calendar.DAY_OF_MONTH) > maxDay) next.set(Calendar.DAY_OF_MONTH, maxDay);
        if (next.before(t)) {
            next.add(Calendar.YEAR, 1);
            maxDay = next.getActualMaximum(Calendar.DAY_OF_MONTH);
            if (next.get(Calendar.DAY_OF_MONTH) > maxDay) next.set(Calendar.DAY_OF_MONTH, maxDay);
        }
        if (next.getTimeInMillis() == t.getTimeInMillis()) {
            next.add(Calendar.YEAR, 1);
            maxDay = next.getActualMaximum(Calendar.DAY_OF_MONTH);
            if (next.get(Calendar.DAY_OF_MONTH) > maxDay) next.set(Calendar.DAY_OF_MONTH, maxDay);
        }
        long toNext = Math.round((next.getTimeInMillis() - t.getTimeInMillis()) / 86400000.0);

        tvUmurBig.setText(y + " tahun, " + m + " bulan, " + d + " hari");
        StringBuilder sb = new StringBuilder();
        sb.append("Lahir pada: ").append(format(lahir)).append("\n");
        sb.append("Total hari: ").append(f0.format(days)).append(" hari (").append(f0.format(days / 7)).append(" minggu)\n");
        sb.append("Sekitar: ").append(f0.format(days / 30.4375)).append(" bulan \u2022 ").append(f0.format(days * 24)).append(" jam \u2022 ").append(f0.format(days * 24 * 60)).append(" menit\n");
        sb.append("Ulang tahun berikutnya ke-").append(y + 1).append(": ").append(format(next)).append(" \u2014 ").append(f0.format(toNext)).append(" hari lagi");
        tvUmur.setText(sb.toString());
    }

    private void hitungSelisih() {
        int[] f = parse(eFrom);
        int[] tt = parse(eTo);
        if (f == null || tt == null) {
            tvDiff.setText("Tanggal tidak valid. Isi hari (1\u201331), bulan (1\u201312), tahun (4 digit) untuk kedua tanggal.");
            return;
        }
        prefs.edit().putString("fd", eFrom[0].getText().toString().trim()).putString("fm", eFrom[1].getText().toString().trim()).putString("fy", eFrom[2].getText().toString().trim())
                .putString("td", eTo[0].getText().toString().trim()).putString("tm", eTo[1].getText().toString().trim()).putString("ty", eTo[2].getText().toString().trim()).apply();
        Calendar a = cal(f);
        Calendar b = cal(tt);
        boolean neg = b.before(a);
        Calendar lo = neg ? b : a;
        Calendar hi = neg ? a : b;
        int y = hi.get(Calendar.YEAR) - lo.get(Calendar.YEAR);
        int m = hi.get(Calendar.MONTH) - lo.get(Calendar.MONTH);
        int d = hi.get(Calendar.DAY_OF_MONTH) - lo.get(Calendar.DAY_OF_MONTH);
        if (d < 0) {
            m--;
            Calendar prev = (Calendar) hi.clone();
            prev.add(Calendar.MONTH, -1);
            d += prev.getActualMaximum(Calendar.DAY_OF_MONTH);
        }
        if (m < 0) { y--; m += 12; }
        long days = Math.round((double) (b.getTimeInMillis() - a.getTimeInMillis()) / 86400000.0);
        long abs = Math.abs(days);
        String pos = neg ? "Terbalik: tanggal \u201csampai\u201d lebih awal. " : "";
        tvDiff.setText(pos + y + " tahun, " + m + " bulan, " + d + " hari\nTotal: " + f0.format(abs) + " hari \u2022 " + f0.format(abs / 7) + " minggu \u2022 " + f0.format(abs * 24) + " jam");
    }

    private void hitungTambah() {
        int[] a = parse(eAdd);
        if (a == null) {
            tvAdd.setText("Tanggal tidak valid. Isi hari (1\u201331), bulan (1\u201312), tahun (4 digit).");
            return;
        }
        long n;
        try {
            n = Long.parseLong(eDays.getText().toString().trim().replace("+", ""));
        } catch (Exception e) {
            tvAdd.setText("Jumlah hari harus angka bulat. Contoh: 30 atau -7.");
            return;
        }
        if (Math.abs(n) > 3650000L) {
            tvAdd.setText("Jumlah hari terlalu besar (maksimal \u00b13.650.000 hari).");
            return;
        }
        prefs.edit().putString("ad", eAdd[0].getText().toString().trim()).putString("am", eAdd[1].getText().toString().trim()).putString("ay", eAdd[2].getText().toString().trim()).putString("days", eDays.getText().toString().trim()).apply();
        Calendar c = cal(a);
        c.add(Calendar.DAY_OF_MONTH, (int) n);
        String ket = n == 0 ? "Tanggal sama" : (n > 0 ? "Ditambah " + n + " hari" : "Dikurangi " + Math.abs(n) + " hari");
        tvAdd.setText(ket + " dari " + format(cal(a)) + ":\n\u2192 " + format(c) + " (" + c.get(Calendar.DAY_OF_MONTH) + "/" + (c.get(Calendar.MONTH) + 1) + "/" + c.get(Calendar.YEAR) + ")");
    }
}