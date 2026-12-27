package com.abdelrahman.hifz;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// صفحة المصحف المدني الحقيقية بخطوط QCF4 (مجمع الملك فهد) + تقليب ورقة يتبع الصباع
public class MushafView extends View {
    public interface Listener {
        void onAyahTap(int surah, int ayah);
        void onPageChanged(int page);
    }

    static class Word {
        int code, type, fontKind, surah, ayah, ordinal;
        RectF rect = new RectF();
    }
    static class Line { List<Word> words = new ArrayList<>(); }
    static class Page {
        int fontNum;
        List<Line> lines = new ArrayList<>();
    }

    static List<Page> pages;
    static final Map<String, Typeface> fontCache = new HashMap<>();

    int page = 1;
    int themeBg = 0xFFFFF6E0, themeInk = 0xFF000000, themeAccent = 0xFF000000;
    int highlightS = -1, highlightA = -1;
    Listener listener;
    // وضع التسميع: الصفحة نفسها كاملة الشاشة والكلمات بتتلون عليها
    boolean tasmeeMode = false, tasmeeHide = true;
    java.util.Map<Long,Integer> tasmeeStates;
    java.util.Set<Long> tasmeeKeys;
    Runnable onTap;
    Runnable onToolsTap;
    boolean hidePageDetails = false; // التفاصيل في الشريط اللي فوق، ما تتكررش في الصفحة // دوسة على حافة الشاشة: تخفي الأدوات العائمة أو تظهرها
    float toolsInsetTop = 0f, toolsInsetBottom = 0f; // نسبة من ارتفاع الشاشة محجوزة للأدوات عشان ما تحجبش الترويسة ولا أول/آخر سطر
    public void setToolsInset(float top, float bottom) {
        if (Math.abs(toolsInsetTop - top) < 0.001f && Math.abs(toolsInsetBottom - bottom) < 0.001f) return;
        toolsInsetTop = top; toolsInsetBottom = bottom; bmpPage = -1; invalidate();
    }
    static long wordKey(int s, int a, int o) { return ((long) s << 32) | ((long) a << 16) | o; }

    // موضع وحرف كل كلمة مرسومة في الصفحة الحالية: لما حالة كلمة واحدة
    // تتغير نعيد رسمها هي بس فوق الصورة المخزنة، مش الصفحة كلها
    static class GlyphInfo {
        int code; Typeface tf; float x, baseline, width, textSize, pitch, gap;
    }
    final java.util.Map<Long,GlyphInfo> glyphByKey = new HashMap<>();

    void drawWordGlyph(Canvas cv, GlyphInfo g, int state) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG
                | Paint.LINEAR_TEXT_FLAG);
        paint.setHinting(Paint.HINTING_ON);
        paint.setFakeBoldText(false);
        paint.setTypeface(g.tf);
        paint.setTextSize(g.textSize);
        paint.setTextAlign(Paint.Align.LEFT);
        // 6 أخضر آخر كلمة، 9 أحمر منقّط وخط أخضر تحته (آخر موضع غلط)،
        // 10 أصفر منقّط وخط أخضر، 2 أحمر، 7 أصفر، 8 مصححة، 5 محايدة
        if (state == 6) paint.setColor(0xFF1E9E4A);
        else if (state == 2 || state == 9) paint.setColor(0xFFB3261E);
        else if (state == 8) paint.setColor(0xFF000000); // مصححة: أسود، مش وردي
        else if (state == 7 || state == 10) paint.setColor(0xFFB8860B);
        else paint.setColor(0xFF000000);
        if (state == 0 && tasmeeHide) paint.setAlpha(0);
        cv.drawText(String.valueOf((char) g.code), g.x, g.baseline, paint);
        if (state == 2 || state == 7 || state == 9 || state == 10) {
            Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
            dot.setColor(state == 2 || state == 9 ? 0xFFB3261E : 0xFFB8860B);
            float dy = g.baseline + g.pitch * 0.16f;
            float r = Math.max(1.6f, g.textSize * 0.045f);
            for (float dx = g.x + r; dx < g.x + g.width - r; dx += r * 3.2f)
                cv.drawCircle(dx, dy, r, dot);
        }
        if (state == 9 || state == 10) {
            Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
            line.setColor(0xFF1E9E4A);
            line.setStrokeWidth(Math.max(2f, g.textSize * 0.06f));
            float ly = g.baseline + g.pitch * 0.26f;
            cv.drawLine(g.x, ly, g.x + g.width, ly, line);
        }
    }

    public void setTasmee(boolean hide, java.util.Map<Long,Integer> states, java.util.Set<Long> keys) {
        // v33: إلغاء مسح المستطيل التراكمي (كان بيقطع حبر الجيران والأسطر):
        // أي تغيّر حالة = رسم صفحة كاملة نضيف من التخطيط المخزن
        boolean same = tasmeeMode && hide == tasmeeHide
                && keys != null && keys.equals(tasmeeKeys)
                && ((tasmeeStates == null && states == null)
                    || (tasmeeStates != null && tasmeeStates.equals(states)));
        tasmeeMode = true;
        tasmeeHide = hide; tasmeeStates = states; tasmeeKeys = keys;
        if (same) return;
        bmpPage = -1;
        invalidate();
    }
    String[] surahNames;
    int[] juzPages;

    // كاش تخطيط الصفحة: مقاس الخط وعرض الكلمات ومواضعها ما يتحسبوش مع كل كلمة
    static class Layout {
        float textSize, pitch, topPad, bottomPad, marginX, textW, startY;
        float[][] widths, xs; float[] gaps;
    }
    static final java.util.Map<String, Layout> layoutCache = new HashMap<>();

    Bitmap bmpCur, bmpNext, bmpPrev;
    int bmpPage = -1, bmpTheme = -1, bmpW = 0, bmpH = 0;
    List<Word> hitWords = new ArrayList<>();

    // حالة التقليب
    boolean dragging = false, curling = false, animating = false;
    int curlDir = 0; // 1 = الصفحة اللي بعدها، -1 = اللي قبلها
    float downX, downY, touchX, touchY, lastX, grabY;
    long downT, lastMoveT;
    float fold = 0f; // 0..1 تقدم طي الورقة
    float foldVel = 0f;
    int bmpNextPage = -1, bmpPrevPage = -1;
    volatile boolean preRendering = false;

    public MushafView(Context c) {
        super(c);
        setFocusable(true);
    }

    static synchronized void loadData(Context c) {
        if (pages != null) return;
        pages = new ArrayList<>();
        java.util.Map<Long,Integer> ordCount = new HashMap<>();
        try {
            File dataFile = new File(c.getFilesDir(), "hifz-data/mushaf.dat");
            InputStream in = dataFile.exists() && dataFile.length() > 0
                    ? new FileInputStream(dataFile) : c.getAssets().open("mushaf.dat");
            DataInputStream d = new DataInputStream(in);
            int count = d.readUnsignedShort();
            for (int p = 0; p < count; p++) {
                Page pg = new Page();
                pg.fontNum = d.readUnsignedByte();
                int lineCount = d.readUnsignedByte();
                for (int li = 0; li < lineCount; li++) {
                    Line line = new Line();
                    int wc = d.readUnsignedByte();
                    for (int wi = 0; wi < wc; wi++) {
                        Word w = new Word();
                        w.code = d.readUnsignedShort();
                        w.type = d.readUnsignedByte();
                        w.fontKind = d.readUnsignedByte();
                        w.surah = d.readUnsignedShort();
                        w.ayah = d.readUnsignedShort();
                        if (w.type == 0) {
                            long k = ((long) w.surah << 16) | w.ayah;
                            int o = ordCount.containsKey(k) ? ordCount.get(k) : 0;
                            w.ordinal = o; ordCount.put(k, o + 1);
                        }
                        line.words.add(w);
                    }
                    pg.lines.add(line);
                }
                pages.add(pg);
            }
            d.close();
        } catch (Exception e) {
            pages = new ArrayList<>();
        }
    }

    synchronized Typeface fontFor(Page pg, Word w) {
        String name;
        if (w.fontKind == 1) name = "QCF4_QBSML";
        else if (w.fontKind == 2) name = "QCF4_Hafs_01_W";
        else name = String.format(java.util.Locale.US, "QCF4_Hafs_%02d_W", pg.fontNum);
        Typeface tf = fontCache.get(name);
        if (tf == null) {
            try {
                File fontFile = new File(getContext().getFilesDir(), "hifz-data/fonts/" + name + ".ttf");
                tf = fontFile.exists() && fontFile.length() > 0
                        ? Typeface.createFromFile(fontFile)
                        : Typeface.createFromAsset(getContext().getAssets(), "fonts/" + name + ".ttf");
            } catch (Exception e) {
                tf = Typeface.DEFAULT;
            }
            if (fontCache.size() > 6) fontCache.clear();
            fontCache.put(name, tf);
        }
        return tf;
    }

    public void setPage(int p, int hs, int ha) {
        page = Math.max(1, Math.min(604, p));
        highlightS = hs; highlightA = ha;
        curling = false; fold = 0f; animating = false; pendingFlipDir = 0;
        // v33: تصفير الكاشات صراحة: ما فيش bitmap صفحة بحالات صفحة تانية
        bmpPage = -1; bmpNext = null; bmpPrev = null;
        bmpNextPage = -1; bmpPrevPage = -1;
        bmpNextKey = Integer.MIN_VALUE; bmpPrevKey = Integer.MIN_VALUE;
        glyphByKey.clear(); hitWords = new ArrayList<>();
        invalidate();
    }
    public void setTheme(int bg, int ink, int accent) {
        // لون خلفية واحد نقي على الصفحة كلها، وخط أسود ثابت حاد؛ لا لون مميز على الصفحة
        if (themeBg == bg && themeInk == 0xFF000000) return; // ما تبطلش الكاش على الفاضي
        themeBg = bg; themeInk = 0xFF000000; themeAccent = 0xFF000000;
        bmpPage = -1;
        invalidate();
    }

    int juzOf(int p) {
        int j = 1;
        if (juzPages != null) for (int i = 0; i < juzPages.length; i++) if (p >= juzPages[i]) j = i + 1;
        return j;
    }
    static String arabicNum(int n) {
        String digits = "٠١٢٣٤٥٦٧٨٩";
        StringBuilder b = new StringBuilder();
        for (char c : String.valueOf(n).toCharArray()) b.append(digits.charAt(c - '0'));
        return b.toString();
    }

    Bitmap renderPage(int p, boolean collectHits) { return renderPage(p, collectHits, null); }

    Bitmap renderPage(int p, boolean collectHits, Bitmap reuse) {
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0 || pages == null || p < 1 || p > pages.size()) return null;
        Bitmap bmp = reuse != null && reuse.getWidth() == w && reuse.getHeight() == h
                && !reuse.isRecycled() ? reuse
                : Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bmp);
        cv.drawColor(themeBg);
        Page pg = pages.get(p - 1);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.LINEAR_TEXT_FLAG);
        paint.setHinting(Paint.HINTING_ON);
        // من غير تخانة مصطنعة: التخانة غمّقت الآيات وطمست رقم الآية جوه علامة النهاية
        paint.setFakeBoldText(false);
        paint.setColor(themeInk);

        String layoutKey = p + "|" + w + "x" + h + "|" + toolsInsetTop + "|" + toolsInsetBottom
                + "|" + hidePageDetails;
        Layout layout;
        synchronized (layoutCache) { layout = layoutCache.get(layoutKey); }
        if (layout == null) {
            layout = new Layout();
            layout.marginX = w * 0.022f;
            layout.textW = w - layout.marginX * 2;
            layout.topPad = h * ((hidePageDetails ? 0.022f : 0.052f) + toolsInsetTop);
            layout.bottomPad = h * ((hidePageDetails ? 0.026f : 0.062f) + toolsInsetBottom);
            int lineCount = Math.max(1, pg.lines.size());
            layout.pitch = (h - layout.topPad - layout.bottomPad) / lineCount;
            layout.textSize = layout.pitch * 0.47f;
            for (int guard = 0; guard < 60; guard++) {
                float maxW = 0;
                for (Line line : pg.lines) {
                    if (!line.words.isEmpty() && line.words.get(0).type != 0 && line.words.get(0).type != 1) continue;
                    float tw = 0;
                    for (Word wd : line.words) {
                        paint.setTypeface(fontFor(pg, wd));
                        paint.setTextSize(layout.textSize);
                        tw += paint.measureText(String.valueOf((char) wd.code));
                    }
                    tw += Math.max(0, line.words.size() - 1) * layout.textSize * 0.12f;
                    maxW = Math.max(maxW, tw);
                }
                if (maxW <= layout.textW) break;
                layout.textSize *= 0.97f;
            }
            layout.startY = layout.topPad + layout.pitch * 0.72f;
            layout.widths = new float[pg.lines.size()][];
            layout.xs = new float[pg.lines.size()][];
            layout.gaps = new float[pg.lines.size()];
            for (int li = 0; li < pg.lines.size(); li++) {
                Line line = pg.lines.get(li);
                float[] widths = new float[line.words.size()];
                float total = 0;
                for (int i = 0; i < line.words.size(); i++) {
                    Word wd = line.words.get(i);
                    paint.setTypeface(fontFor(pg, wd));
                    paint.setTextSize(layout.textSize);
                    widths[i] = paint.measureText(String.valueOf((char) wd.code));
                    total += widths[i];
                }
                boolean justify = total > layout.textW * 0.82f && line.words.size() > 1;
                float gap = justify ? (layout.textW - total) / (line.words.size() - 1)
                        : layout.textSize * 0.16f;
                float lineW = total + gap * Math.max(0, line.words.size() - 1);
                float x = justify ? (w - layout.marginX) : (w + lineW) / 2f;
                float[] xs = new float[line.words.size()];
                for (int i = 0; i < line.words.size(); i++) { x -= widths[i]; xs[i] = x; x -= gap; }
                layout.widths[li] = widths; layout.xs[li] = xs; layout.gaps[li] = gap;
            }
            synchronized (layoutCache) {
                if (layoutCache.size() > 24) layoutCache.clear();
                layoutCache.put(layoutKey, layout);
            }
        }
        float marginX = layout.marginX, textW = layout.textW;
        float topPad = layout.topPad, bottomPad = layout.bottomPad;
        float pitch = layout.pitch, textSize = layout.textSize;

        // ترويسة الصفحة (بس لو التفاصيل مش مكتوبة في الشريط اللي فوق)
        if (!hidePageDetails) {
        Paint head = new Paint(Paint.ANTI_ALIAS_FLAG);
        head.setColor(0xFF000000);
        head.setTextSize(Math.min(w * 0.034f, pitch * 0.34f));
        head.setTypeface(Typeface.DEFAULT_BOLD);
        String juz = "الجزء " + arabicNum(juzOf(p));
        head.setTextAlign(Paint.Align.RIGHT);
        cv.drawText(juz, w - marginX, Math.max(head.getTextSize(), topPad * 0.55f), head);
        String sName = "";
        if (surahNames != null && !pg.lines.isEmpty()) {
            for (Line l : pg.lines) for (Word wd : l.words)
                if (wd.surah >= 1 && wd.surah <= 114) { sName = "سورة " + surahNames[wd.surah - 1]; break; }
        }
        head.setTextAlign(Paint.Align.LEFT);
        cv.drawText(sName, marginX, Math.max(head.getTextSize(), topPad * 0.55f), head);
        Paint rule = new Paint(Paint.ANTI_ALIAS_FLAG);
        rule.setColor(0xFF000000); rule.setAlpha(255);
        rule.setStrokeWidth(Math.max(1f, w * 0.0016f));
        cv.drawLine(marginX, topPad * 0.82f, w - marginX, topPad * 0.82f, rule);
        }

        float startY = layout.startY;
        if (collectHits) { hitWords = new ArrayList<>(); glyphByKey.clear(); }

        for (int li = 0; li < pg.lines.size(); li++) {
            Line line = pg.lines.get(li);
            if (line.words.isEmpty()) continue;
            float baseline = startY + li * pitch;
            Word first = line.words.get(0);
            if (first.type == 2) {
                // عنوان السورة المزخرف: الإطار يحتوي الكلمة كلها جوه، بقياس حبر الحرف نفسه
                float hs = textSize * 1.45f;
                paint.setTypeface(fontFor(pg, first));
                String glyph = String.valueOf((char) first.code);
                android.graphics.Rect bounds = new android.graphics.Rect();
                float boxW = textW * 0.94f;
                float boxH = Math.min(pitch * 0.98f, textSize * 2.3f);
                for (int guard = 0; guard < 60; guard++) {
                    paint.setTextSize(hs);
                    paint.getTextBounds(glyph, 0, glyph.length(), bounds);
                    if (bounds.width() <= boxW - w * 0.10f && bounds.height() <= boxH - pitch * 0.22f) break;
                    hs *= 0.96f;
                }
                paint.setTextSize(hs);
                paint.getTextBounds(glyph, 0, glyph.length(), bounds);
                float boxL = (w - boxW) / 2f;
                float lineCenter = topPad + pitch * (li + 0.5f);
                float boxT = lineCenter - boxH / 2f, boxB = boxT + boxH;
                Paint frame = new Paint(Paint.ANTI_ALIAS_FLAG);
                frame.setStyle(Paint.Style.STROKE);
                frame.setColor(0xFF000000);
                frame.setStrokeWidth(Math.max(1.5f, w * 0.0028f));
                cv.drawRoundRect(new RectF(boxL, boxT, boxL + boxW, boxB), pitch * 0.16f, pitch * 0.16f, frame);
                frame.setStrokeWidth(Math.max(1f, w * 0.0014f));
                float inset = w * 0.008f;
                cv.drawRoundRect(new RectF(boxL + inset, boxT + inset, boxL + boxW - inset, boxB - inset),
                        pitch * 0.13f, pitch * 0.13f, frame);
                paint.setColor(0xFF000000); // عنوان السورة بخط أسود ثابت زي باقي الصفحة
                paint.setTextAlign(Paint.Align.CENTER);
                float glyphBaseline = (boxT + boxB) / 2f - (bounds.top + bounds.bottom) / 2f;
                cv.drawText(glyph, w / 2f, glyphBaseline, paint);
                paint.setColor(themeInk);
                paint.setTextAlign(Paint.Align.LEFT);
                continue;
            }
            if (first.type == 3) {
                // البسملة سطر لوحدها: تكبر على قد عرض الصفحة زي المطبوع،
                // من غير ما حبرها يركب على السطر اللي قبلها أو بعدها
                paint.setTypeface(fontFor(pg, first));
                String glyph = String.valueOf((char) first.code);
                float bs = textSize;
                android.graphics.Rect bb = new android.graphics.Rect();
                for (int guard = 0; guard < 80; guard++) {
                    paint.setTextSize(bs);
                    paint.getTextBounds(glyph, 0, glyph.length(), bb);
                    if (bb.width() >= textW * 0.92f || bb.height() >= pitch * 0.88f) break;
                    bs *= 1.03f;
                }
                while (bs > textSize) {
                    paint.setTextSize(bs);
                    paint.getTextBounds(glyph, 0, glyph.length(), bb);
                    if (bb.width() <= textW * 0.96f && bb.height() <= pitch * 0.92f) break;
                    bs *= 0.97f;
                }
                paint.setTextSize(bs);
                paint.getTextBounds(glyph, 0, glyph.length(), bb);
                paint.setColor(0xFF000000);
                paint.setAlpha(255);
                paint.setTextAlign(Paint.Align.CENTER);
                float lineCenter = topPad + pitch * (li + 0.5f);
                cv.drawText(glyph, w / 2f, lineCenter - (bb.top + bb.bottom) / 2f, paint);
                paint.setColor(themeInk);
                paint.setTextAlign(Paint.Align.LEFT);
                continue;
            }
            // قياس الكلمات من كاش التخطيط
            float[] widths = layout.widths[li];
            float gap = layout.gaps[li];
            float[] xs = layout.xs[li];
            float x;
            for (int i = 0; i < line.words.size(); i++) {
                Word wd = line.words.get(i);
                x = xs[i];
                if (collectHits && (wd.type == 0 || wd.type == 1)) {
                    Word hit = new Word();
                    hit.surah = wd.surah; hit.ayah = wd.ayah; hit.type = wd.type;
                    hit.rect.set(x - gap / 2f, baseline - pitch * 0.62f,
                            x + widths[i] + gap / 2f, baseline + pitch * 0.38f);
                    hitWords.add(hit);
                    if (wd.type == 0) {
                        GlyphInfo g = new GlyphInfo();
                        g.code = wd.code; g.tf = fontFor(pg, wd);
                        g.x = x; g.baseline = baseline; g.width = widths[i];
                        g.textSize = textSize; g.pitch = pitch; g.gap = gap;
                        glyphByKey.put(wordKey(wd.surah, wd.ayah, wd.ordinal), g);
                    }
                }
                paint.setTypeface(fontFor(pg, wd));
                paint.setTextSize(textSize);
                paint.setColor(themeInk);
                paint.setAlpha(255);
                int tasmeeState = 0;
                if (tasmeeMode && wd.type == 0) {
                    boolean inRange = tasmeeKeys == null || tasmeeKeys.contains(wordKey(wd.surah, wd.ayah, wd.ordinal));
                    if (!inRange) {
                        paint.setColor(0xFF000000); paint.setAlpha(255);
                    } else {
                        Integer st = tasmeeStates == null ? null
                                : tasmeeStates.get(wordKey(wd.surah, wd.ayah, wd.ordinal));
                        int state = st == null ? 0 : st;
                        tasmeeState = state;
                        // نظام ترتيل: آخر كلمة بس خضرا (6)، واللي عدّى يرجع لحبر الصفحة (1)،
                        // الغلط أحمر منقّط (2)، التعثر أصفر منقّط (7)،
                        // واللي اتصلحت بعد أحمر لونها أحمر مخفف من غير تنقيط (8)
                        if (state == 6) paint.setColor(0xFF1E9E4A);
                        else if (state == 1) paint.setColor(0xFF000000);
                        else if (state == 4) paint.setColor(0xFF69B578);
                        else if (state == 2 || state == 9) paint.setColor(0xFFB3261E);
                        else if (state == 8) paint.setColor(0xFF000000); // مصححة: أسود، مش وردي
                        else if (state == 7 || state == 10) paint.setColor(0xFFB8860B);
                        else if (state == 5) paint.setColor(0xFF8A8A8A); // محايدة رمادي، مش أسود الصح
                        else if (state == 3) paint.setColor(0xFF35618E); // مساعدة أزرق مميز
                        else if (tasmeeHide) paint.setAlpha(0); // مخفية تمامًا: لا ظل ولا تغييم، وتظهر بلونها عند التسميع
                    }
                } else if (tasmeeMode && wd.type == 1) {
                    paint.setColor(0xFF000000); paint.setAlpha(255);
                }
                paint.setTextAlign(Paint.Align.LEFT);
                if (wd.type == 1) {
                    // علامة نهاية الآية أكبر سنة ومن غير تخانة، فرقم الآية يفضل ظاهر ومقروء
                    paint.setFakeBoldText(false);
                    paint.setTextSize(textSize * 1.06f);
                    float markerW = paint.measureText(String.valueOf((char) wd.code));
                    cv.drawText(String.valueOf((char) wd.code), x - (markerW - widths[i]) / 2f, baseline, paint);
                    paint.setTextSize(textSize);
                } else {
                    cv.drawText(String.valueOf((char) wd.code), x, baseline, paint);
                    if (tasmeeState == 2 || tasmeeState == 7
                            || tasmeeState == 9 || tasmeeState == 10) {
                        // خط منقّط تحت الكلمة بلونها
                        Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
                        dot.setColor(tasmeeState == 2 || tasmeeState == 9
                                ? 0xFFB3261E : 0xFFB8860B);
                        float dy = baseline + pitch * 0.16f;
                        float r = Math.max(1.6f, textSize * 0.045f);
                        for (float dx = x + r; dx < x + widths[i] - r; dx += r * 3.2f)
                            cv.drawCircle(dx, dy, r, dot);
                    }
                    if (tasmeeState == 9 || tasmeeState == 10) {
                        // آخر موضع وصل له غلط: الأحمر باين والخط الأخضر
                        // تحته بيقول إن التتبع واقف هنا مش متجمد ورا
                        Paint greenLine = new Paint(Paint.ANTI_ALIAS_FLAG);
                        greenLine.setColor(0xFF1E9E4A);
                        greenLine.setStrokeWidth(Math.max(2f, textSize * 0.06f));
                        float ly = baseline + pitch * 0.26f;
                        cv.drawLine(x, ly, x + widths[i], ly, greenLine);
                    }
                }
                paint.setAlpha(255);
                x -= gap;
            }
        }

        // رقم الصفحة تحت في النص (بس لو مش مكتوب في الشريط اللي فوق)
        if (!hidePageDetails) {
        float cy = h - bottomPad * 0.84f;
        Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        ring.setStyle(Paint.Style.STROKE);
        ring.setColor(0xFF000000);
        ring.setStrokeWidth(Math.max(1.5f, w * 0.0026f));
        float r = Math.min(bottomPad * 0.34f, w * 0.045f);
        cv.drawCircle(w / 2f, cy, r, ring);
        Paint num = new Paint(Paint.ANTI_ALIAS_FLAG);
        num.setColor(0xFF000000);
        num.setTypeface(Typeface.DEFAULT_BOLD);
        num.setTextSize(r * 0.92f);
        num.setTextAlign(Paint.Align.CENTER);
        cv.drawText(arabicNum(p), w / 2f, cy + r * 0.34f, num);
        }
        return bmp;
    }

    int themeKey() {
        return themeBg * 31 + themeInk + (int) (toolsInsetTop * 10000) * 131 + (int) (toolsInsetBottom * 10000)
                + (tasmeeMode ? 7919 : 0) + (tasmeeHide ? 104729 : 0);
    }

    void ensureBitmaps() {
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        int tk = themeKey();
        if (bmpCur != null && bmpPage == page && bmpTheme == tk && bmpW == w && bmpH == h) return;
        // الصفحة الحالية بس على خيط الشاشة، والمجاورة بتتجهز في الخلفية
        // عشان أول شدة ما تستناش رسم ٣ صفحات كاملة
        if (!tasmeeMode && bmpNext != null && bmpNextPage == page && bmpTheme == tk && bmpW == w && bmpH == h) {
            bmpCur = bmpNext; bmpNext = null; bmpNextPage = -1;
            bmpCur = renderPage(page, true, bmpCur); // مناطق لمس + رسم في نفس الصورة
        } else if (!tasmeeMode && bmpPrev != null && bmpPrevPage == page && bmpTheme == tk && bmpW == w && bmpH == h) {
            bmpCur = bmpPrev; bmpPrev = null; bmpPrevPage = -1;
            bmpCur = renderPage(page, true, bmpCur);
        } else {
            bmpCur = renderPage(page, true, bmpCur);
        }
        bmpPage = page; bmpTheme = tk; bmpW = w; bmpH = h;
        if (bmpNextPage != page + 1) { bmpNext = null; bmpNextPage = -1; }
        if (bmpPrevPage != page - 1) { bmpPrev = null; bmpPrevPage = -1; }
        preRenderNeighbors();
    }

    // تجهيز الصفحتين المجاورتين في الخلفية بعد ما الصفحة الحالية تظهر
    void preRenderNeighbors() {
        if (tasmeeMode) return; // حالات الكلمات بتتغير، صورة مجاورة جاهزة ممكن تكشف كلمات
        if (preRendering || getWidth() <= 0) return;
        final int p = page, tk = themeKey(), w = getWidth(), h = getHeight();
        if ((p >= 604 || (bmpNext != null && bmpNextPage == p + 1))
                && (p <= 1 || (bmpPrev != null && bmpPrevPage == p - 1))) return;
        preRendering = true;
        new Thread(() -> {
            try {
                Bitmap next = null, prev = null;
                synchronized (MushafView.class) {
                    if (p < 604 && !(bmpNext != null && bmpNextPage == p + 1)) next = renderPage(p + 1, false);
                    if (p > 1 && !(bmpPrev != null && bmpPrevPage == p - 1)) prev = renderPage(p - 1, false);
                }
                final Bitmap fn = next, fp = prev;
                post(() -> {
                    if (page == p && themeKey() == tk && getWidth() == w && getHeight() == h) {
                        if (fn != null) { bmpNext = fn; bmpNextPage = p + 1; }
                        if (fp != null) { bmpPrev = fp; bmpPrevPage = p - 1; }
                    }
                    preRendering = false;
                });
            } catch (Exception e) {
                preRendering = false;
            }
        }).start();
    }

    int bmpNextKey = Integer.MIN_VALUE, bmpPrevKey = Integer.MIN_VALUE;
    // تجهيز الجارة قبل بدء الطي (مش داخل onDraw أبدًا)
    void prepareNeighbor(int dir) {
        int np = page + dir;
        if (np < 1 || np > 604 || getWidth() <= 0) return;
        int key = themeKey() * 31 + getWidth() * 7 + getHeight();
        if (dir > 0 && bmpNext != null && bmpNextPage == np && bmpNextKey == key) return;
        if (dir < 0 && bmpPrev != null && bmpPrevPage == np && bmpPrevKey == key) return;
        Bitmap b;
        if (tasmeeMode) {
            // الجارة بحالتها هي: مخفية لو وضع الإخفاء، ظاهرة سودا لو لأ،
            // من غير حالات الصفحة الحالية ما تتسرب لها
            java.util.Set<Long> oldKeys = tasmeeKeys; java.util.Map<Long,Integer> oldStates = tasmeeStates;
            tasmeeKeys = null; tasmeeStates = null;
            b = renderPage(np, false, dir > 0 ? bmpNext : bmpPrev);
            tasmeeKeys = oldKeys; tasmeeStates = oldStates;
        } else b = renderPage(np, false, dir > 0 ? bmpNext : bmpPrev);
        if (dir > 0) { bmpNext = b; bmpNextPage = np; bmpNextKey = key; }
        else { bmpPrev = b; bmpPrevPage = np; bmpPrevKey = key; }
    }
    Bitmap neighborBitmap(int dir) {
        // v33: ما ترسمش صفحة جارة داخل onDraw: الكاش الجاهز بس،
        // ولو غاب نعرض خلفية لإطار واحد بدل رسم صفحة كاملة في الإطار
        int key = themeKey() * 31 + getWidth() * 7 + getHeight();
        if (dir > 0 && bmpNext != null && bmpNextPage == page + 1 && bmpNextKey == key)
            return bmpNext;
        if (dir < 0 && bmpPrev != null && bmpPrevPage == page - 1 && bmpPrevKey == key)
            return bmpPrev;
        return null;
    }

    @Override protected void onDraw(Canvas cv) {
        super.onDraw(cv);
        loadData(getContext());
        ensureBitmaps();
        if (bmpCur == null) { cv.drawColor(themeBg); return; }
        if (!curling || fold <= 0.001f) {
            cv.drawBitmap(bmpCur, 0, 0, null);
            return;
        }
        int w = getWidth(), h = getHeight();
        Bitmap under = neighborBitmap(curlDir);
        if (under == null) { cv.drawColor(themeBg); cv.drawBitmap(bmpCur, 0, 0, null); return; }
        // اتجاه الطي: اللي بعدها الورقة بتتطوى من الشمال لليمين، واللي قبلها العكس.
        // خط الطية بيعدي عند نقطة الشد نفسها وبيميل على حسب مكانها:
        // شد من فوق يبقى فوق هو اللي متقدم، ومن تحت تحت، ومن النص مستقيم، زي مصحف حقيقي
        float foldX = curlDir > 0 ? fold * w : (1f - fold) * w;
        float gy = Math.max(0, Math.min(h, grabY));
        float slope = (gy / Math.max(1f, h) - 0.5f) * 0.85f * fold * (curlDir > 0 ? 1 : -1);
        float foldTop = foldX - gy * slope;
        float foldBot = foldX + (h - gy) * slope;
        float skew = (foldBot - foldTop) / 2f;
        float curlW = Math.min(w * 0.26f, 50f + fold * w * 0.22f) * (float) Math.sin(Math.min(1f, fold) * Math.PI * 0.92f + 0.08f);

        // الصفحة اللي تحت باينة في الجزء المكشوف
        cv.drawBitmap(under, 0, 0, null);
        // بلا ظل متدرج: الصفحة المكشوفة تفضل بلونها النقي الموحد

        // وش الورقة الحالي في الجزء اللي لسه ما اتطواش
        Path front = new Path();
        if (curlDir > 0) {
            front.moveTo(foldTop, 0); front.lineTo(w, 0); front.lineTo(w, h); front.lineTo(foldBot, h);
        } else {
            front.moveTo(0, 0); front.lineTo(foldTop, 0); front.lineTo(foldBot, h); front.lineTo(0, h);
        }
        front.close();
        cv.save();
        cv.clipPath(front);
        cv.drawBitmap(bmpCur, 0, 0, null);
        // بلا تظليل انحناءة متدرج على وش الورقة
        cv.restore();

        // ضهر الورقة: شريط معكوس من الصفحة الحالية فوق الجزء المكشوف،
        // وحافته ماشية مع خط الطية المائل على حسب نقطة الشد
        float backOff = curlDir > 0 ? -curlW : curlW;
        if (curlW > 2) {
            Path back = new Path();
            back.moveTo(foldTop + backOff * 0.85f, 0);
            back.lineTo(foldTop, 0);
            back.lineTo(foldBot, h);
            back.lineTo(foldBot + backOff * 0.85f, h);
            back.close();
            float backL = Math.min(foldTop, foldBot) + Math.min(0, backOff);
            float backR = Math.max(foldTop, foldBot) + Math.max(0, backOff);
            cv.save();
            cv.clipPath(back);
            Matrix m = new Matrix();
            // عكس الشريط حوالين خط الطية
            m.setScale(-1f, 1f, foldX, 0);
            Paint bp = new Paint(Paint.FILTER_BITMAP_FLAG);
            cv.drawBitmap(bmpCur, m, bp);
            // ضهر الورقة بلون موحد خفيف، من غير تدرج ولا تغييم
            Paint tint = new Paint();
            tint.setColor(0x14000000);
            cv.drawRect(backL - Math.abs(skew) - 4, 0, backR + Math.abs(skew) + 4, h, tint);
            cv.restore();
            // خط الطية نفسه
            Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
            edge.setColor(0x88000000);
            edge.setStrokeWidth(Math.max(1f, w * 0.0018f));
            cv.drawLine(foldTop, 0, foldBot, h, edge);
        }
    }

    int pendingFlipDir = 0;
    void animateFold(final float target, final Runnable done) {
        animating = true;
        final float start = fold;
        final long durMs = Math.max(120, (long) (230 * Math.abs(target - start)));
        // توقيت الإطار نفسه (vsync) مش الساعة الجدارية: سقوط إطار
        // ما يخليش الطية تنط
        android.view.Choreographer.getInstance().postFrameCallback(
                new android.view.Choreographer.FrameCallback() {
            long t0 = -1;
            @Override public void doFrame(long frameTimeNanos) {
                if (t0 < 0) t0 = frameTimeNanos;
                float t = Math.min(1f, (frameTimeNanos - t0) / (durMs * 1000000f));
                float e = 1f - (1f - t) * (1f - t) * (1f - t);
                fold = start + (target - start) * e;
                invalidate();
                if (t < 1f) android.view.Choreographer.getInstance()
                        .postFrameCallback(this);
                else {
                    animating = false;
                    if (done != null) done.run();
                    if (pendingFlipDir != 0) {
                        int d = pendingFlipDir > 0 ? 1 : -1;
                        pendingFlipDir -= d; // عدّاد متراكم: قلبات ما تضيعش
                        flipAnimated(d);
                    }
                }
            }
        });
    }

    public void flipAnimated(int dir) {
        if (animating || curling) {
            pendingFlipDir = Math.max(-1, Math.min(1, pendingFlipDir + dir)); // قلبة معلقة واحدة
            return;
        }
        int np = page + dir;
        if (np < 1 || np > 604) { pendingFlipDir = 0; return; }
        curlDir = dir; curling = true; fold = 0f;
        ensureBitmaps();
        prepareNeighbor(dir); // قبل الطي، مش داخل onDraw
        touchY = grabY = getHeight() / 2f;
        animateFold(1f, () -> {
            page = np; highlightS = -1; highlightA = -1;
            curling = false; fold = 0f;
            bmpPage = -1; bmpNext = null; bmpPrev = null;
            bmpNextPage = -1; bmpPrevPage = -1;
            glyphByKey.clear(); hitWords = new ArrayList<>();
            invalidate();
            if (listener != null) listener.onPageChanged(page);
        });
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        int w = getWidth();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = touchX = lastX = e.getX();
                downY = touchY = grabY = e.getY();
                downT = lastMoveT = System.currentTimeMillis();
                dragging = false;
                return true;
            case MotionEvent.ACTION_MOVE:
                touchX = e.getX(); touchY = e.getY();
                float dx = touchX - downX, dy = touchY - downY;
                if (!dragging && !animating && Math.abs(dx) > 16 && Math.abs(dx) > Math.abs(dy) * 1.2f) {
                    int dir = dx > 0 ? 1 : -1;
                    int np = page + dir;
                    if (np >= 1 && np <= 604) {
                        dragging = true; curling = true; curlDir = dir;
                        grabY = downY; // الطي يتبع مكان الشدة نفسها: فوق/تحت/نص
                        ensureBitmaps();
                        prepareNeighbor(dir);
                    }
                }
                if (dragging) {
                    float prog = Math.abs(dx) / Math.max(1f, w * 0.85f);
                    fold = Math.max(0f, Math.min(1f, prog));
                    long now = System.currentTimeMillis();
                    float dtm = Math.max(1, now - lastMoveT);
                    foldVel = (touchX - lastX) / dtm * 16f; // سرعة لكل فريم
                    lastMoveT = now;
                    invalidate();
                }
                lastX = touchX;
                return true;
            case MotionEvent.ACTION_CANCEL:
                if (dragging) {
                    dragging = false;
                    animateFold(0f, () -> { curling = false; fold = 0f; invalidate(); });
                }
                return true;
            case MotionEvent.ACTION_UP:
                long dt = System.currentTimeMillis() - downT;
                float mx = Math.abs(e.getX() - downX), my = Math.abs(e.getY() - downY);
                if (dragging) {
                    dragging = false;
                    boolean complete = fold > 0.28f || Math.abs(foldVel) > 14;
                    final int dir = curlDir;
                    if (complete) {
                        animateFold(1f, () -> {
                            page = Math.max(1, Math.min(604, page + dir));
                            highlightS = -1; highlightA = -1;
                            curling = false; fold = 0f; bmpPage = -1;
                            bmpNext = null; bmpPrev = null;
                            bmpNextPage = -1; bmpPrevPage = -1;
                            glyphByKey.clear(); hitWords = new ArrayList<>();
                            invalidate();
                            if (listener != null) listener.onPageChanged(page);
                        });
                    } else {
                        animateFold(0f, () -> { curling = false; fold = 0f; invalidate(); });
                    }
                    return true;
                }
                if (mx < 24 && my < 24 && dt < 400 && !animating) {
                    float x = e.getX(), y = e.getY();
                    if (x < w * 0.09f) { flipAnimated(1); return true; }
                    if (x > w * 0.91f) { flipAnimated(-1); return true; }
                    if (tasmeeMode) { if (onTap != null) onTap.run(); return true; }
                    // دوسة على الحافة العلوية أو السفلية: تخفي الأدوات العائمة أو تظهرها
                    if ((y < getHeight() * 0.085f || y > getHeight() * 0.93f) && onToolsTap != null) {
                        onToolsTap.run(); return true;
                    }
                    ensureBitmaps();
                    Word best = null; float bestDist = Float.MAX_VALUE;
                    for (Word wd : hitWords) {
                        if (wd.rect.contains(x, y)) { best = wd; break; }
                        float cx = Math.max(wd.rect.left, Math.min(wd.rect.right, x));
                        float cy = Math.max(wd.rect.top, Math.min(wd.rect.bottom, y));
                        float dist = (cx - x) * (cx - x) + (cy - y) * (cy - y);
                        if (dist < bestDist) { bestDist = dist; best = wd; }
                    }
                    if (best != null && bestDist < w * w * 0.0064f && best.surah >= 1 && listener != null)
                        listener.onAyahTap(best.surah, best.ayah);
                    return true;
                }
                return true;
        }
        return super.onTouchEvent(e);
    }
}
