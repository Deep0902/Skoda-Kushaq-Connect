package com.carobd.kushaq;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

import java.io.File;
import java.io.FileOutputStream;

/**
 * Draws the pictures Android Auto shows for the media-style car screen: one square tile per reading
 * (big number, unit, label) and a dashboard picture for the Now Playing screen. Android Auto only
 * displays text as song titles, so the readings are drawn as images to look like gauges.
 * Files go to cache/car_art/<name>.png and are served by {@link CarArtProvider}.
 */
final class CarArt {
    static final int BG = 0xFF111417, CARD = 0xFF1B2026, INK = 0xFFFFFFFF, MUTED = 0xFF9AA3AD;
    static final int GOOD = 0xFF3DDC84, WARN = 0xFFFFB020, BAD = 0xFFFF5252;

    private CarArt() { }

    private static Typeface outfit;          // res/font/outfit.ttf (variable weight)

    /** Loads the Outfit font once; call before drawing. */
    static void init(Context ctx) {
        if (outfit != null) return;
        try {
            outfit = ctx.getResources().getFont(R.font.outfit);
        } catch (Exception e) {
            outfit = Typeface.DEFAULT;
        }
    }

    static File dir(Context ctx) {
        File d = new File(ctx.getCacheDir(), "car_art");
        d.mkdirs();
        return d;
    }

    private static Paint text(float size, int color, boolean bold) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setTextSize(size);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(outfit != null ? outfit : Typeface.DEFAULT);
        p.setFontVariationSettings(bold ? "'wght' 700" : "'wght' 500");
        return p;
    }

    /** Shrinks the font until the text fits the width. */
    private static void fit(Paint p, String s, float maxW) {
        while (p.measureText(s) > maxW && p.getTextSize() > 12) p.setTextSize(p.getTextSize() - 2);
    }

    /** A 256 px square tile: label at the top, big value, unit, coloured status bar at the bottom. */
    static void tile(Context ctx, String name, String label, String value, String unit, int accent, double fill) {
        save(ctx, name, tileBitmap(label, value, unit, accent, fill));
    }

    /** fill 0..1 draws a 10-segment level bar (fuel), fill < 0 the usual short accent bar. */
    static Bitmap tileBitmap(String label, String value, String unit, int accent, double fill) {
        int n = 256;
        Bitmap b = Bitmap.createBitmap(n, n, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.drawColor(BG);
        Paint card = new Paint(Paint.ANTI_ALIAS_FLAG);
        card.setColor(CARD);
        c.drawRoundRect(new RectF(8, 8, n - 8, n - 8), 28, 28, card);
        String lab = label.toUpperCase();         // measure what is drawn (capitals are wider)
        Paint lp = text(30, MUTED, true);
        fit(lp, lab, n - 48);
        c.drawText(lab, n / 2f, 58, lp);
        Paint vp = text(108, INK, true);
        fit(vp, value, n - 36);
        c.drawText(value, n / 2f, 162, vp);
        if (unit != null && !unit.isEmpty()) {
            Paint up = text(32, MUTED, false);
            fit(up, unit, n - 48);
            c.drawText(unit, n / 2f, 206, up);
        }
        Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
        if (fill >= 0) {
            int on = (int) Math.round(Math.max(0, Math.min(1, fill)) * 10);
            float x0 = 30, w = (n - 60 - 9 * 5) / 10f;
            for (int i = 0; i < 10; i++) {
                bar.setColor(i < on ? accent : 0xFF2C343C);
                float x = x0 + i * (w + 5);
                c.drawRoundRect(new RectF(x, 222, x + w, 232), 4, 4, bar);
            }
            return b;
        }
        bar.setColor(accent);
        c.drawRoundRect(new RectF(n / 2f - 40, 224, n / 2f + 40, 232), 4, 4, bar);
        return b;
    }

    /**
     * A 256 px trip card: weekday and date along the top, distance in big figures between two thin lines,
     * then mileage and engine minutes along the bottom. The start – end time is the item's caption under
     * the card, so it isn't repeated here. Every piece shrinks to fit, so nothing is cut.
     */
    static void tripCard(Context ctx, String name, String weekday, String date, String distance,
                         String mileage, String minutes, int accent) {
        int n = 256, pad = 26;
        Bitmap b = Bitmap.createBitmap(n, n, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.drawColor(BG);
        Paint card = new Paint(Paint.ANTI_ALIAS_FLAG);
        card.setColor(CARD);
        c.drawRoundRect(new RectF(8, 8, n - 8, n - 8), 28, 28, card);
        float half = (n - 2 * pad) / 2f - 6;
        // top row: WEDNESDAY ............ 16 Dec   (the date turns the accent colour while the trip runs)
        corner(c, weekday.toUpperCase(), pad, 56, text(23, INK, true), half, true);
        corner(c, date, n - pad, 56, text(23, accent == GOOD ? GOOD : INK, true), half, false);
        Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        line.setColor(0x40FFFFFF);
        line.setStrokeWidth(2);
        c.drawLine(pad, 78, n - pad, 78, line);
        String big = distance + " km";
        Paint vp = text(70, INK, true);
        fit(vp, big, n - 2 * pad);
        c.drawText(big, n / 2f, 152, vp);
        c.drawLine(pad, 182, n - pad, 182, line);
        // bottom row: 10.2 kmpl ........ 28 min
        corner(c, mileage, pad, 222, text(24, INK, true), half, true);
        corner(c, minutes, n - pad, 222, text(24, MUTED, true), half, false);
        save(ctx, name, b);
    }

    /** Draws text against the left (left=true) or right edge at x, shrinking it to maxW. */
    private static void corner(Canvas c, String s, float x, float y, Paint p, float maxW, boolean left) {
        p.setTextAlign(left ? Paint.Align.LEFT : Paint.Align.RIGHT);
        fit(p, s, maxW);
        c.drawText(s, x, y, p);
    }

    /**
     * The Now Playing picture (512 px): speed in the middle with rpm under it, then engine temperature,
     * battery and mileage along the bottom.
     */
    static void dashboard(Context ctx, String speed, String rpm, String temp, int tempAccent,
                          String volts, int voltAccent, String kmpl, String status, int statusAccent) {
        int n = 512;
        Bitmap b = Bitmap.createBitmap(n, n, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.drawColor(BG);
        Paint card = new Paint(Paint.ANTI_ALIAS_FLAG);
        card.setColor(CARD);
        c.drawRoundRect(new RectF(12, 12, n - 12, 320), 32, 32, card);
        Paint st = text(28, statusAccent, true);
        fit(st, status, n - 60);
        c.drawText(status, n / 2f, 60, st);
        Paint sp = text(170, INK, true);
        fit(sp, speed, n - 60);
        c.drawText(speed, n / 2f, 210, sp);
        c.drawText("km/h", n / 2f, 252, text(34, MUTED, false));
        c.drawText(rpm + " rpm", n / 2f, 298, text(36, INK, true));
        String[][] cells = {{"ENGINE", temp, "°C"}, {"BATTERY", volts, "V"}, {"MILEAGE", kmpl, "km/L"}};
        int[] acc = {tempAccent, voltAccent, GOOD};
        float w = (n - 24 - 2 * 12) / 3f;
        for (int i = 0; i < 3; i++) {
            float x0 = 12 + i * (w + 12);
            c.drawRoundRect(new RectF(x0, 336, x0 + w, n - 12), 26, 26, card);
            float cx = x0 + w / 2;
            c.drawText(cells[i][0], cx, 376, text(22, MUTED, true));
            Paint v = text(60, INK, true);
            fit(v, cells[i][1], w - 20);
            c.drawText(cells[i][1], cx, 444, v);
            c.drawText(cells[i][2], cx, 476, text(24, MUTED, false));
            Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
            bar.setColor(acc[i]);
            c.drawRoundRect(new RectF(cx - 26, 486, cx + 26, 492), 3, 3, bar);
        }
        save(ctx, "dashboard", b);
    }

    private static void save(Context ctx, String name, Bitmap b) {
        File dest = new File(dir(ctx), name + ".png");
        File tmp = new File(dir(ctx), name + ".tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            b.compress(Bitmap.CompressFormat.PNG, 100, out);
        } catch (Exception e) {
            return;
        } finally {
            b.recycle();
        }
        if (!tmp.renameTo(dest)) {
            dest.delete();
            tmp.renameTo(dest);
        }
    }
}
