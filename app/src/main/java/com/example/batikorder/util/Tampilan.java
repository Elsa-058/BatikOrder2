package com.example.batikorder.util;

import android.app.DatePickerDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.function.Consumer;

public class Tampilan {

    private static final Locale INDONESIA = new Locale("id", "ID");

    public static int dp(Context context, int nilai) {
        return Math.round(nilai * context.getResources().getDisplayMetrics().density);
    }

    // ----- format angka dan tanggal -----
    public static String rupiah(int angka) {
        return "Rp " + NumberFormat.getInstance(INDONESIA).format(angka);
    }

    public static String hariIni() {
        return LocalDate.now().toString();
    }

    public static String tanggal(String iso) {
        try {
            return LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("d MMM yyyy", INDONESIA));
        } catch (Exception e) {
            return iso == null ? "-" : iso;
        }
    }

    public static String bulanSingkat(String iso) {
        try {
            return LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("MMM", INDONESIA));
        } catch (Exception e) {
            return "-";
        }
    }

    public static String hariDalamBulan(String iso) {
        try {
            return String.valueOf(LocalDate.parse(iso).getDayOfMonth());
        } catch (Exception e) {
            return "-";
        }
    }

    public static long sisaHari(String iso) {
        try {
            return ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(iso));
        } catch (Exception e) {
            return 0;
        }
    }

    public static String teksSisaHari(String iso) {
        long h = sisaHari(iso);
        if (h < 0) return "Terlewat " + (-h) + " hari";
        if (h == 0) return "Hari ini";
        return h + " hari lagi";
    }

    public static String warnaHari(String iso) {
        long h = sisaHari(iso);
        if (h <= 2) return "merah";
        if (h <= 4) return "kuning";
        return "abu";
    }

    public static String warnaStatus(String status) {
        if ("Menunggu".equals(status)) return "kuning";
        if ("Diproses".equals(status)) return "biru";
        if ("Selesai".equals(status)) return "hijau";
        return "abu";
    }

    // ----- lencana kecil berwarna -----
    public static void badge(TextView tv, String teks, String warna) {
        String bg;
        String fg;
        switch (warna) {
            case "kuning":
                bg = "#FFF4D6";
                fg = "#8A5A00";
                break;
            case "biru":
                bg = "#E6F1FB";
                fg = "#185FA5";
                break;
            case "hijau":
                bg = "#EAF3DE";
                fg = "#3B6D11";
                break;
            case "merah":
                bg = "#FCEBEB";
                fg = "#A32D2D";
                break;
            default:
                bg = "#F1EFE8";
                fg = "#5F5E5A";
                break;
        }
        Context c = tv.getContext();
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.parseColor(bg));
        g.setCornerRadius(dp(c, 8));
        tv.setBackground(g);
        tv.setTextColor(Color.parseColor(fg));
        tv.setTextSize(11);
        tv.setText(teks);
        tv.setPadding(dp(c, 10), dp(c, 3), dp(c, 10), dp(c, 3));
    }

    // ----- tombol pilihan (chip) -----
    public static void chip(TextView tv, boolean aktif) {
        Context c = tv.getContext();
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(c, 16));
        if (aktif) {
            g.setColor(Color.parseColor("#6B3F1D"));
            tv.setTextColor(Color.WHITE);
        } else {
            g.setColor(Color.WHITE);
            g.setStroke(dp(c, 1), Color.parseColor("#E5E0D8"));
            tv.setTextColor(Color.parseColor("#7A7A7A"));
        }
        tv.setBackground(g);
        tv.setTextSize(13);
        tv.setPadding(dp(c, 14), dp(c, 6), dp(c, 14), dp(c, 6));
    }

    // ----- foto dari folder drawable -----
    public static void pasangFoto(ImageView iv, String nama) {
        int id = iv.getContext().getResources()
                .getIdentifier(nama, "drawable", iv.getContext().getPackageName());
        if (id != 0) {
            iv.setImageResource(id);
        } else {
            iv.setImageDrawable(null);
        }
    }

    // ----- pemilih tanggal -----
    public static void pilihTanggal(Context context, String isoAwal, Consumer<String> hasil) {
        LocalDate awal;
        try {
            awal = (isoAwal == null || isoAwal.isEmpty()) ? LocalDate.now() : LocalDate.parse(isoAwal);
        } catch (Exception e) {
            awal = LocalDate.now();
        }
        new DatePickerDialog(context, (view, tahun, bulan, tanggal) ->
                hasil.accept(LocalDate.of(tahun, bulan + 1, tanggal).toString()),
                awal.getYear(), awal.getMonthValue() - 1, awal.getDayOfMonth()).show();
    }

    // ----- jarak aman dari status bar dan tombol navigasi HP -----
    public static void insetAtas(View header) {
        final int kiri = header.getPaddingLeft();
        final int atas = header.getPaddingTop();
        final int kanan = header.getPaddingRight();
        final int bawah = header.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(header, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(kiri, atas + bars.top, kanan, bawah);
            return insets;
        });
        ViewCompat.requestApplyInsets(header);
    }

    public static void insetBawah(View root) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }
}
