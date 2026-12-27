package com.abdelrahman.hifz;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.content.res.Configuration;
import android.util.TypedValue;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.media.audiofx.AcousticEchoCanceler;
import android.media.audiofx.AutomaticGainControl;
import android.media.audiofx.NoiseSuppressor;
import android.os.Bundle;
import android.os.Vibrator;
import android.speech.tts.TextToSpeech;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.BackgroundColorSpan;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import dev.ffmpegkit.whisper.WhisperJNI;

// حفظ القرآن v15 - صفحة مصحف كاملة الشاشة - مصحف مدني + تسميع سريع متسامح بدون نت + تفسير الميسر + أذكار
public class MainActivity extends Activity {
    // هوية v13: ورق دافئ وحبر ليلي وذهبي مطفي وعنابي خفيف، أسطح ناعمة ومساحات واسعة بلا تدرجات
    static final int BG = 0xFFF6F1E7, PANEL = 0xFFFFFDF7, CARD = 0xFFFFFFFF, CARD2 = 0xFFEDE4D3;
    static final int GOLD = 0xFF13202B, GOLD_L = 0xFF9A7434, GOLD_D = 0xFFC8A96A;
    static final int TEXT = 0xFF17202A, MUTED = 0xFF71695C, DARK = 0xFFFFF9EC;
    static final int HAIR = 0xFFE2D6BE, GOLD_TINT = 0xFFF1E7D2, ACCENT = 0xFF6E2434;
    static final int GREEN = 0xFF237A4B, RED = 0xFFB3261E, AMBER = 0xFF8A5A24;
    static final String[] SURAHS = {"الفاتحة","البقرة","آل عمران","النساء","المائدة","الأنعام","الأعراف","الأنفال","التوبة","يونس","هود","يوسف","الرعد","إبراهيم","الحجر","النحل","الإسراء","الكهف","مريم","طه","الأنبياء","الحج","المؤمنون","النور","الفرقان","الشعراء","النمل","القصص","العنكبوت","الروم","لقمان","السجدة","الأحزاب","سبأ","فاطر","يس","الصافات","ص","الزمر","غافر","فصلت","الشورى","الزخرف","الدخان","الجاثية","الأحقاف","محمد","الفتح","الحجرات","ق","الذاريات","الطور","النجم","القمر","الرحمن","الواقعة","الحديد","المجادلة","الحشر","الممتحنة","الصف","الجمعة","المنافقون","التغابن","الطلاق","التحريم","الملك","القلم","الحاقة","المعارج","نوح","الجن","المزمل","المدثر","القيامة","الإنسان","المرسلات","النبأ","النازعات","عبس","التكوير","الانفطار","المطففين","الانشقاق","البروج","الطارق","الأعلى","الغاشية","الفجر","البلد","الشمس","الليل","الضحى","الشرح","التين","العلق","القدر","البينة","الزلزلة","العاديات","القارعة","التكاثر","العصر","الهمزة","الفيل","قريش","الماعون","الكوثر","الكافرون","النصر","المسد","الإخلاص","الفلق","الناس"};
    static final int[] JUZ_PAGES = {1,22,42,62,82,102,121,142,162,182,201,222,242,262,282,302,322,342,362,382,402,422,442,462,482,502,522,542,562,582};
    // خط المصحف ثابت أسود دايمًا، ولون خلفية الصفحة بس هو اللي يتغير (كلها فاتحة عشان الأسود يفضل مقروء)
    static final int INK = 0xFF000000;
    static final int[][] THEMES = {
        {0xFFFFF6E0, INK, 0xFFB8860B}, {0xFFFFFFFF, INK, 0xFF0E7A5F},
        {0xFFF1F2F3, INK, 0xFF8A7A4A}, {0xFFEAF3E6, INK, 0xFF9A7B1E},
        {0xFFE9F3F9, INK, 0xFF2E6E9E}, {0xFFD9EAF5, INK, 0xFF2E6E9E},
        {0xFFDFF2E4, INK, 0xFF2E7D52}, {0xFFE3F4EE, INK, 0xFF1F7A6B},
        {0xFFFCE7EC, INK, 0xFFB04A63}, {0xFFEFEAF7, INK, 0xFF6B5B9E},
        {0xFFFFF3C9, INK, 0xFFB8860B}, {0xFFFDEBD7, INK, 0xFFB06A2E},
        {0xFFF3E9D2, INK, 0xFF9A7B1E}, {0xFFE0F2F1, INK, 0xFF1F7A7A},
        {0xFFF7E8F3, INK, 0xFF9E5B8A}, {0xFFE8EEF7, INK, 0xFF4A639E}};
    static final String[] THEME_NAMES = {"ورقي فخم", "أبيض نقي", "رمادي فاتح", "أخضر هادي",
        "أزرق سماوي", "أزرق مدني", "أخضر فاتح", "نعناعي", "وردي فاتح", "بنفسجي فاتح",
        "أصفر كريمي", "خوخي", "بيج رملي", "فيروزي فاتح", "لافندر وردي", "أزرق رمادي"};

    List<List<String>> ayahs = new ArrayList<>();
    List<List<Integer>> ayahPage = new ArrayList<>();
    List<List<int[]>> pageIndex = new ArrayList<>();
    List<List<String>> tafsir; // lazily loaded
    List<List<String>> normAyahs; // lazily built for search
    SharedPreferences prefs;
    int page = 1, theme = 0, screen = 0, highlightS = -1, highlightA = -1;
    int surah = 1, fromAyah = 1, toAyah = 7;
    boolean hideMode = true;

    LinearLayout homePanel, mushafPanel, tasmeePanel, adhkarPanel, settingsPanel, indexPanel, searchPanel, recitersPanel, downloadsPanel, mistakesPanel;
    LinearLayout mistakesList; TextView mistakesSummary; boolean mistakesReportShown = false;
    LinearLayout[] panels;
    TextView pageLabel, audioStatus, lastReadTv, bookmarkHeroTv;
    LinearLayout navBar; Button[] navBtns; Button bookmarkBtn;
    MushafView mushafView;
    FrameLayout mushafFrame;
    LinearLayout mushafTopBar, mushafBottomBar, ayahSheet, sheetOptions;
    TextView sheetTitle;
    View sheetScrim;
    int sheetS = 1, sheetA = 1;
    // حالة قسم القرّاء والتنزيلات
    boolean mushafToolsVisible = true, tasmeeToolsVisible = true;
    TextView missingStatus;
    int dlReciter = 0;
    int dlOpenReciter = -1; // -1 = قائمة القرّاء، غير كده تنزيلات القارئ المفتوح بس
    volatile boolean dlRunning = false, dlCancel = false;
    LinearLayout reciterList, downloadsList;
    TextView dlStatus;
    ProgressBar dlProgress;
    Button dlCancelBtn;
    Button[] dlRecBtns;
    MediaPlayer player; volatile boolean audioPlaying = false; int audioGen = 0;
    TextToSpeech tts; boolean ttsReady = false;

    // tasmee state
    List<String> expWords = new ArrayList<>(), expNorm = new ArrayList<>(), expFold = new ArrayList<>();
    List<Integer> expAyah = new ArrayList<>(), expSurah = new ArrayList<>();
    long[] expKeys = new long[0]; long[] savedKeys = new long[0]; int[] partialHits = new int[0];
    java.util.Set<Long> expKeySet = new java.util.HashSet<>();
    java.util.Map<Long,Integer> tasmeeSaved = new java.util.HashMap<>();
    int tasmeePage = 1; boolean tasmeePageMode = true;
    Button showBtnRef;
    int[] wordState; int cursor = 0;
    // نظام ترتيل v29: مؤشر ظل للإعادة، أخضر آخر كلمات، بدايات الآيات
    int shadow = -1, shadowMiss = 0;
    int greenIdx = -1; // آخر كلمة بس خضرا، زي ما طلب بالحرف
    int sessionStartIdx = 0;
    int sessionAccepted = 0, sessionRecited = 0;
    // فترات صوت محجوب/مشوش من آخر قبول: التخطي فوقها محايد مش أحمر
    final List<double[]> coveredIntervals = new ArrayList<>();
    int wrongStreak = 0; double wrongStreakSec = 0, wrongStreakStart = -10;
    boolean wrongAyahMode = false; // v32: دخل في آية غلط: أحمر أول بأول
    // v33: «إظهار الكل» عرض فقط: ما يلمسش wordState ولا cursor ولا التقرير
    boolean showAllDisplay = false;
    boolean inFinalFlush = false; // flushStop: fin لوحده ما يحمّرش
    int consecRed = 0; // سقف تسلسل الأحمر من غير مطابقة سياقية
    String currentRangeTitle = null;
    // v33: snapshot آخر صفحة/نطاق اتسمّع فعلًا، قبل القلب التلقائي/اليدوي
    String lastReportTitle = null;
    List<String> lastReportWords = null;
    List<Integer> lastReportSurah = null, lastReportAyah = null;
    int[] lastReportState = null; int lastReportCursor = 0;
    double lastHeardEnd = -10;
    double lastFedEnd = -10; // v34 مرجع زمني حي: afterPause ما يلصقش
    boolean flipResync = false; int sessionSeq = 0, lastReportSession = -1;
    java.util.Set<String> quranVocab = null; boolean explainMode = false;
    int absorberSeq = -1, absorberProg = 0, muqattaProg = 0;
    boolean justCompleted = false;
    volatile double recAudioNow = 0, flipBarrierTime = -1;
    volatile int recGen = 0;
    volatile double decodeMsEma = 0, partialWindowSec = 2.8, partialStepSec = 0.12;
    volatile boolean ctcLoadFailed = false;
    final java.util.Set<Integer> ayahStarts = new java.util.HashSet<>();
    ToneGenerator toneGen; long lastToneAt = 0;
    volatile int tasmeeGen = 0;
    TextView rangeTv, statusTv, scoreTv, quranTv;
    MushafView tasmeeMushaf;
    LinearLayout tasmeeTop, tasmeeBottom, tasmeeSheet;
    Button surahBtn, fromBtn, toBtn, modeBtn, recBtn;
    ScrollView scroll;
    volatile boolean recording = false;
    AudioRecord recorder; Thread recThread;
    NoiseSuppressor noiseSup; AutomaticGainControl agc; AcousticEchoCanceler aec;
    long whisperHandle = 0;
    int loadedMode = -1; // 0 سريع (base) - 1 أدق (small)
    Button modeFastBtn, modeAccBtn;
    int tasmeeMode() { return prefs.getInt("tasmeeMode", 0); }
    ExecutorService transcribeExec = Executors.newSingleThreadExecutor();
    final Object whisperLock = new Object();
    volatile boolean modelReady = false;
    QuranCtc ctc; volatile boolean ctcReady = false;
    static final String CTC_MODEL = "quran-ctc2.bin";
    static final long CTC_MODEL_SIZE = 36081686L;
    static final String CTC_MODEL_OLD = "quran-ctc.bin";
    static final long CTC_MODEL_OLD_SIZE = 36081762L;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    // ===== بيانات التطبيق المحفوظة على التليفون (خطوط المصحف والنصوص ونموذج التسميع والمكتبة) =====
    // التحديث الصغير ما فيهوش البيانات دي، بيستخدم المحفوظة من النسخة الكاملة/اللي قبلها
    File dataDir() { return new File(getFilesDir(), "hifz-data"); }
    File dataFile(String name) { return new File(dataDir(), name); }
    boolean assetPresent(String name) {
        try { InputStream in = getAssets().open(name); in.close(); return true; }
        catch (Exception e) { return false; }
    }
    InputStream openData(String name) throws Exception {
        File f = dataFile(name);
        if (f.exists() && f.length() > 0) return new FileInputStream(f);
        return getAssets().open(name);
    }
    boolean dataComplete() {
        String[] need = {"mushaf.dat", "quran.txt", "tafsir.txt", "lib/libonnxruntime.so"};
        for (String n : need) { File f = dataFile(n); if (!f.exists() || f.length() == 0) return false; }
        for (int i = 1; i <= 47; i++) {
            File f = dataFile(String.format(Locale.US, "fonts/QCF4_Hafs_%02d_W.ttf", i));
            if (!f.exists() || f.length() == 0) return false;
        }
        File qbsml = dataFile("fonts/QCF4_QBSML.ttf");
        if (!qbsml.exists() || qbsml.length() == 0) return false;
        File ctcRoot = new File(getFilesDir(), CTC_MODEL);
        File ctcData = dataFile(CTC_MODEL);
        if ((ctcRoot.exists() && ctcRoot.length() == CTC_MODEL_SIZE)
                || (ctcData.exists() && ctcData.length() == CTC_MODEL_SIZE)
                || assetPresent(CTC_MODEL)) return true;
        File oldRoot = new File(getFilesDir(), CTC_MODEL_OLD);
        File oldData = dataFile(CTC_MODEL_OLD);
        return (oldRoot.exists() && oldRoot.length() == CTC_MODEL_OLD_SIZE)
                || (oldData.exists() && oldData.length() == CTC_MODEL_OLD_SIZE);
    }
    void copyStream(InputStream in, File dest) throws Exception {
        dest.getParentFile().mkdirs();
        File tmp = new File(dest.getAbsolutePath() + ".tmp");
        FileOutputStream out = new FileOutputStream(tmp);
        byte[] buf = new byte[262144]; int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        out.flush(); out.close(); in.close();
        if (dest.exists()) dest.delete();
        if (!tmp.renameTo(dest)) { tmp.delete(); throw new Exception("copy"); }
    }
    // النسخة الكاملة: تحفظ البيانات على التليفون مرة واحدة عشان التحديثات الجاية تبقى صغيرة بجد
    void extractBundledData() {
        new Thread(() -> {
            try {
                String[] names = {"mushaf.dat", "quran.txt", "tafsir.txt", CTC_MODEL, "whisper.bin"};
                for (String n : names) {
                    File f = dataFile(n);
                    boolean stale = n.equals(CTC_MODEL) && f.exists() && f.length() != CTC_MODEL_SIZE;
                    if (((!f.exists() || f.length() == 0) || stale) && assetPresent(n))
                        copyStream(getAssets().open(n), f);
                }
                for (int i = 1; i <= 47; i++) {
                    String n = String.format(Locale.US, "fonts/QCF4_Hafs_%02d_W.ttf", i);
                    File f = dataFile(n);
                    if ((!f.exists() || f.length() == 0) && assetPresent(n))
                        copyStream(getAssets().open(n), f);
                }
                File q = dataFile("fonts/QCF4_QBSML.ttf");
                if ((!q.exists() || q.length() == 0) && assetPresent("fonts/QCF4_QBSML.ttf"))
                    copyStream(getAssets().open("fonts/QCF4_QBSML.ttf"), q);
                File lib = dataFile("lib/libonnxruntime.so");
                if (!lib.exists() || lib.length() == 0) {
                    File src = new File(getApplicationInfo().nativeLibraryDir, "libonnxruntime.so");
                    if (src.exists()) copyStream(new FileInputStream(src), lib);
                }
            } catch (Exception ignored) { }
        }).start();
    }
    void loadDataNativeLib() {
        File lib = dataFile("lib/libonnxruntime.so");
        if (lib.exists() && lib.length() > 0) {
            try { System.setProperty("onnxruntime.native.path", lib.getParentFile().getAbsolutePath()); } catch (Exception ignored) { }
            try { System.load(lib.getAbsolutePath()); } catch (Throwable ignored) { }
        }
    }
    // شاشة واضحة لو البيانات مش موجودة (التحديث الصغير اتثبت بعد مسح التطبيق): ما يهنجش
    void showMissingData() {
        LinearLayout body = col();
        body.setPadding(dp(22), dp(36), dp(22), dp(22));
        body.setBackgroundColor(BG);
        TextView title = tv("حفظ القرآن", 34, TEXT, true);
        title.setGravity(Gravity.START);
        body.addView(title);
        TextView msg = tv("التحديث الصغير ده بيشتغل ببيانات المصحف والتسميع المحفوظة على تليفونك من النسخة اللي قبله، "
                + "والبيانات دي مش موجودة دلوقتي.\n\n"
                + "لو ملف النسخة اللي قبله لسه عندك في التنزيلات، دوس الزر اللي تحت واختاره، "
                + "والبرنامج هياخد منه البيانات مرة واحدة من غير ما تنزّل حاجة.\n\n"
                + "لو الملف مش عندك، ثبّت النسخة الكاملة مرة واحدة فوق دي من غير مسح، وبعدها التحديثات هتبقى صغيرة.",
                16, TEXT, false);
        msg.setGravity(Gravity.START);
        msg.setLineSpacing(dp(4), 1.5f);
        msg.setPadding(0, dp(18), 0, dp(18));
        body.addView(msg);
        Button pick = btn("اختار ملف النسخة اللي عندك", GOLD, DARK);
        pick.setBackground(round(GOLD, 0, 16));
        pick.setOnClickListener(v -> {
            Intent it = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            it.addCategory(Intent.CATEGORY_OPENABLE);
            it.setType("*/*");
            try { startActivityForResult(it, 77); } catch (Exception e) {
                Toast.makeText(this, "ما عرفش يفتح اختيار الملفات", Toast.LENGTH_LONG).show();
            }
        });
        body.addView(pick);
        missingStatus = tv("", 14, MUTED, false);
        missingStatus.setPadding(0, dp(14), 0, 0);
        body.addView(missingStatus);
        setContentView(body);
    }
    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != 77 || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        final Uri uri = data.getData();
        if (missingStatus != null) missingStatus.setText("بيجهّز البيانات من الملف… استنى شوية وما تقفلش البرنامج");
        new Thread(() -> {
            boolean ok = extractFromApk(uri);
            runOnUiThread(() -> {
                if (ok && dataComplete()) recreate();
                else if (missingStatus != null)
                    missingStatus.setText("الملف ده مش نسخة كاملة من البرنامج، أو البيانات ما كملتش. اختار ملف النسخة اللي قبله، أو ثبّت النسخة الكاملة مرة واحدة.");
            });
        }).start();
    }
    boolean extractFromApk(Uri uri) {
        try {
            java.util.zip.ZipInputStream zin = new java.util.zip.ZipInputStream(getContentResolver().openInputStream(uri));
            java.util.zip.ZipEntry e;
            int fonts = 0;
            while ((e = zin.getNextEntry()) != null) {
                String n = e.getName();
                String dest = null;
                if (n.startsWith("assets/fonts/") && n.endsWith(".ttf")) dest = n.substring("assets/".length());
                else if (n.equals("assets/mushaf.dat") || n.equals("assets/quran.txt")
                        || n.equals("assets/tafsir.txt") || n.equals("assets/" + CTC_MODEL)
                        || n.equals("assets/" + CTC_MODEL_OLD)
                        || n.equals("assets/whisper.bin")) dest = n.substring("assets/".length());
                else if (n.equals("lib/arm64-v8a/libonnxruntime.so")) dest = "lib/libonnxruntime.so";
                if (dest != null) {
                    File destF = dataFile(dest);
                    destF.getParentFile().mkdirs();
                    File tmpF = new File(destF.getAbsolutePath() + ".tmp");
                    FileOutputStream zout = new FileOutputStream(tmpF);
                    byte[] zbuf = new byte[262144]; int zn;
                    while ((zn = zin.read(zbuf)) > 0) zout.write(zbuf, 0, zn);
                    zout.flush(); zout.close();
                    if (destF.exists()) destF.delete();
                    tmpF.renameTo(destF);
                    if (dest.startsWith("fonts/")) fonts++;
                }
                zin.closeEntry();
            }
            zin.close();
            return fonts >= 48;
        } catch (Exception ex) { return false; }
    }


    // علامة نهاية الآية على طراز المصحف المدني: رقم عربي مشرقي بين قوسين مزخرفين
    static String ayahMarker(int n) {
        String digits = "٠١٢٣٤٥٦٧٨٩";
        StringBuilder b = new StringBuilder();
        for (char c : String.valueOf(n).toCharArray()) b.append(digits.charAt(c - '0'));
        return " ﴿" + b + "﴾ ";
    }
    void appendMarker(SpannableStringBuilder sb, int n, int color) {
        int start = sb.length();
        sb.append(ayahMarker(n));
        sb.setSpan(new ForegroundColorSpan(color), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new RelativeSizeSpan(0.78f), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        sb.setSpan(new StyleSpan(Typeface.BOLD), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    GradientDrawable round(int fill, int stroke, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill); g.setCornerRadius(dp(radius));
        if (stroke != 0) g.setStroke(Math.max(1, dp(1)), stroke);
        return g;
    }
    GradientDrawable grad(int top, int bottom, int stroke, int radius) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{top, bottom});
        g.setCornerRadius(dp(radius));
        if (stroke != 0) g.setStroke(Math.max(1, dp(1)), stroke);
        return g;
    }
    // زر بيصغّر خطه تلقائيًا على قد عرضه بدل ما يلف الكلمة حرف حرف مع خط نظام كبير
    static class FitButton extends Button {
        FitButton(Context c) { super(c); }
        @Override public void setTextSize(float size) {
            super.setTextSize(size);
            setMaxLines(2);
            setAutoSizeTextTypeUniformWithConfiguration(
                    Math.max(9, Math.round(size * 0.62f)), Math.round(size), 1,
                    TypedValue.COMPLEX_UNIT_SP);
        }
        @Override public void setTextSize(int unit, float size) {
            super.setTextSize(unit, size);
            if (unit == TypedValue.COMPLEX_UNIT_SP) {
                setMaxLines(2);
                setAutoSizeTextTypeUniformWithConfiguration(
                        Math.max(9, Math.round(size * 0.62f)), Math.round(size), 1,
                        TypedValue.COMPLEX_UNIT_SP);
            }
        }
    }
    // عنوان في سطر واحد بيصغّر على قد عرضه
    void fitLine(TextView t, int minSp, int maxSp) {
        t.setSingleLine(true);
        t.setAutoSizeTextTypeUniformWithConfiguration(minSp, maxSp, 1, TypedValue.COMPLEX_UNIT_SP);
    }

    @Override protected void attachBaseContext(Context base) {
        // خط نظام ضخم كان بيكسّر البلاطات والتنقل؛ بنحده عند 1.2 والتصغير التلقائي بيكمل الباقي
        Configuration cfg = new Configuration(base.getResources().getConfiguration());
        if (cfg.fontScale > 1.2f) cfg.fontScale = 1.2f;
        super.attachBaseContext(base.createConfigurationContext(cfg));
    }

    TextView tv(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("serif", Typeface.BOLD));
        t.setGravity(Gravity.CENTER);
        t.setIncludeFontPadding(true);
        t.setLineSpacing(dp(2), 1.25f);
        t.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return t;
    }
    Button btn(String s, int fill, int color) {
        Button b = new FitButton(this);
        b.setText(s); b.setTextSize(16); b.setTextColor(color);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(round(fill, HAIR, 16));
        b.setElevation(dp(1));
        b.setMinWidth(0); b.setMinimumWidth(0);
        b.setMinHeight(dp(54)); b.setMinimumHeight(dp(54));
        b.setGravity(Gravity.CENTER);
        b.setIncludeFontPadding(true);
        b.setPadding(dp(10), dp(12), dp(10), dp(12));
        b.setAllCaps(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(3), dp(3), dp(3), dp(3));
        b.setLayoutParams(lp);
        return b;
    }
    LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return l;
    }
    LinearLayout col() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return l;
    }
    void weight(View v, float w) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, w);
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        v.setLayoutParams(lp);
    }
    View divider() {
        LinearLayout d = row();
        d.setGravity(Gravity.CENTER);
        View l1 = new View(this); l1.setBackgroundColor(GOLD_D);
        l1.setLayoutParams(new LinearLayout.LayoutParams(dp(72), Math.max(1, dp(1))));
        View dia = new View(this);
        dia.setBackgroundColor(GOLD);
        dia.setRotation(45f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(7), dp(7));
        dlp.setMargins(dp(12), 0, dp(12), 0);
        dia.setLayoutParams(dlp);
        View l2 = new View(this); l2.setBackgroundColor(GOLD_D);
        l2.setLayoutParams(new LinearLayout.LayoutParams(dp(72), Math.max(1, dp(1))));
        d.addView(l1); d.addView(dia); d.addView(l2);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(14), 0, dp(20));
        d.setLayoutParams(lp);
        return d;
    }
    // شريط علوي راقي: اسم التطبيق صغير فوق عنوان كبير وخط ذهبي رفيع
    LinearLayout topBar(String title) {
        LinearLayout wrap = col();
        wrap.setPadding(dp(2), dp(4), dp(2), dp(16));
        LinearLayout bar = row();
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(0, dp(2), 0, dp(10));
        TextView t = tv(title, 32, TEXT, true);
        fitLine(t, 20, 32);
        t.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        t.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Button back = btn("رجوع", PANEL, GOLD_L); back.setTextSize(14); back.setPadding(dp(4), dp(8), dp(4), dp(8));
        back.setBackground(round(PANEL, HAIR, 22));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(80), dp(48));
        blp.setMargins(dp(2), dp(2), dp(2), dp(2)); back.setLayoutParams(blp);
        back.setOnClickListener(v -> showScreen(0));
        bar.addView(t); bar.addView(back);
        wrap.addView(bar);
        View rule = new View(this);
        rule.setBackgroundColor(GOLD_D);
        rule.setLayoutParams(new LinearLayout.LayoutParams(dp(56), Math.max(1, dp(2))));
        wrap.addView(rule);
        return wrap;
    }

    // دايرة حرف أولى على طراز التطبيقات الحديثة
    TextView monogram(String letter, int sizeDp, boolean gold) {
        TextView m = tv(letter, sizeDp * 2 / 5, gold ? DARK : GOLD_L, true);
        m.setBackground(round(gold ? GOLD : GOLD_TINT, gold ? 0 : GOLD_D, sizeDp / 2));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp));
        lp.setMargins(dp(6), dp(2), dp(2), dp(2));
        m.setLayoutParams(lp);
        return m;
    }
    String firstLetter(String t) {
        String x = t.replace("الشيخ ", "").replace("ال", "");
        return x.isEmpty() ? "ق" : x.substring(0, 1);
    }
    String pageSurah(int pg) {
        return pageIndex.get(Math.max(1, Math.min(604, pg))).isEmpty() ? ""
                : SURAHS[pageIndex.get(Math.max(1, Math.min(604, pg))).get(0)[0] - 1];
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        prefs = getSharedPreferences("hifz", MODE_PRIVATE);
        surah = Math.max(1, Math.min(114, prefs.getInt("surah", 1)));
        fromAyah = Math.max(1, prefs.getInt("from", 1)); toAyah = Math.max(fromAyah, prefs.getInt("to", 7));
        hideMode = prefs.getBoolean("hide", true);
        page = Math.max(1, Math.min(604, prefs.getInt("page", 1)));
        theme = Math.max(0, Math.min(THEMES.length - 1, prefs.getInt("theme", 0)));
        if (!assetPresent("quran.txt") && !dataComplete()) { showMissingData(); return; }
        if (assetPresent("quran.txt") || assetPresent(CTC_MODEL)) extractBundledData();
        loadQuran();
        loadTasmeeSaved();
        buildUi();
        applyTasmeePage(ayahPage.get(surah - 1).get(Math.max(0, Math.min(fromAyah, ayahs.get(surah - 1).size()) - 1)));
        new Thread(() -> {
            try { buildNormAyahs(); } catch (Exception ignored) { }
            try {
                if (tasmeeMode() == 0) { loadCtcIfNeeded(); if (ctc != null) ctc.warmup(); }
                else loadModelIfNeeded();
                modelReady = true;
                runOnUiThread(() -> { if (!recording) statusTv.setText("جاهز - دوس المايك واقرأ على طول"); });
            } catch (Exception e) {
                runOnUiThread(() -> statusTv.setText(tasmeeMode() == 0 || modelAssetPresent()
                        ? "حصلت مشكلة في تجهيز نموذج الصوت، اقفل التطبيق وافتحه تاني"
                        : "نموذج التسميع مش موجود - ثبّت النسخة الكاملة مرة واحدة فوق دي من غير مسح"));
            }
        }).start();
    }

    @Override protected void onPause() {
        super.onPause();
        if (recording) stopRecording();
        stopAudio(); stopTts();
    }

    @Override public void onBackPressed() {
        if (screen == 2 && tasmeeSheet != null && tasmeeSheet.getVisibility() == View.VISIBLE)
            tasmeeSheet.setVisibility(View.GONE);
        else if (screen == 1 && ayahSheet != null && ayahSheet.getVisibility() == View.VISIBLE) hideSheet();
        else if (screen == 9) showScreen(2);
        else if (screen == 8 && dlOpenReciter >= 0) { dlOpenReciter = -1; refreshDownloads(); }
        else if (screen != 0) showScreen(0); else super.onBackPressed();
    }

    void loadQuran() {
        for (int i = 0; i < 114; i++) { ayahs.add(new ArrayList<>()); ayahPage.add(new ArrayList<>()); }
        for (int i = 0; i <= 604; i++) pageIndex.add(new ArrayList<>());
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(openData("quran.txt"), "UTF-8"));
            String line;
            while ((line = r.readLine()) != null) {
                String[] p = line.split("\\|", 4);
                if (p.length == 4) {
                    int s = Integer.parseInt(p[0]);
                    if (s >= 1 && s <= 114) {
                        int pg = Integer.parseInt(p[2]);
                        pageIndex.get(Math.max(1, Math.min(604, pg))).add(new int[]{s, ayahs.get(s - 1).size() + 1});
                        ayahs.get(s - 1).add(p[3].trim()); ayahPage.get(s - 1).add(pg);
                    }
                }
            }
            r.close();
        } catch (Exception e) { }
    }

    void showScreen(int s) {
        screen = s;
        for (int i = 0; i < panels.length; i++)
            panels[i].setVisibility(i == s ? View.VISIBLE : View.GONE);
        if (s == 0) updateLastRead();
        if (s == 2) render();
        if (s == 7) refreshReciters();
        if (s == 8) refreshDownloads();
        if (s != 2 && recording) stopRecording();
        if (s == 1 || s == 2) getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (navBar != null) {
            navBar.setVisibility(s == 1 || s == 2 || s == 9 ? View.GONE : View.VISIBLE);
            int[] targets = {0, 1, 2, 3};
            for (int i = 0; i < navBtns.length; i++) {
                boolean active = targets[i] == s;
                navBtns[i].setBackground(round(active ? 0xFFC19A49 : 0x00000000, 0, 22));
                navBtns[i].setTextColor(active ? GOLD : 0xFFD8D2C4);
            }
        }
    }

    void buildUi() {
        FrameLayout root = new FrameLayout(this);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setBackgroundColor(BG);
        homePanel = col(); mushafPanel = col(); tasmeePanel = col(); adhkarPanel = col();
        settingsPanel = col(); indexPanel = col(); searchPanel = col(); recitersPanel = col(); downloadsPanel = col(); mistakesPanel = col();
        panels = new LinearLayout[]{homePanel, mushafPanel, tasmeePanel, adhkarPanel, settingsPanel, indexPanel, searchPanel, recitersPanel, downloadsPanel, mistakesPanel};
        for (LinearLayout p : panels) {
            p.setPadding(dp(16), dp(22), dp(16), dp(116));
            root.addView(p);
        }
        dlReciter = reciter();
        buildHome(); buildMushaf(); buildTasmee(); buildAdhkar(); buildSettings(); buildIndex(); buildSearch(); buildReciters(); buildDownloads(); buildMistakes();
        // تنقل سفلي عائم على طراز التطبيقات المدفوعة الحديثة
        navBar = row();
        navBar.setGravity(Gravity.CENTER_VERTICAL);
        navBar.setBackground(round(GOLD, 0xFF2A3742, 28));
        navBar.setElevation(dp(10));
        navBar.setPadding(dp(6), dp(8), dp(6), dp(8));
        String[] navLabels = {"الرئيسية", "المصحف", "التسميع", "الأذكار"};
        int[] navTargets = {0, 1, 2, 3};
        navBtns = new Button[4];
        for (int i = 0; i < 4; i++) {
            final int target = navTargets[i];
            navBtns[i] = btn(navLabels[i], 0x00000000, MUTED);
            navBtns[i].setTextSize(13);
            navBtns[i].setSingleLine(true);
            navBtns[i].setPadding(dp(2), dp(8), dp(2), dp(8));
            navBtns[i].setElevation(0);
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(0, dp(56), 1f);
            nlp.setMargins(dp(2), 0, dp(2), 0);
            navBtns[i].setLayoutParams(nlp);
            navBtns[i].setOnClickListener(v -> showScreen(target));
            navBar.addView(navBtns[i]);
        }
        FrameLayout.LayoutParams navLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        navLp.gravity = Gravity.BOTTOM;
        navLp.setMargins(dp(12), 0, dp(12), dp(16));
        root.addView(navBar, navLp);
        setContentView(root);
        showScreen(0);
        renderPage(false);
    }

    // مدخل قسم بسطح ناعم ورقم في مربع ذهبي هادي
    LinearLayout menuCard(String title, String sub, int hDp, boolean gold) {
        return indexEntry(title, sub, gold ? "١" : "٢", gold);
    }
    LinearLayout indexEntry(String title, String sub, String number, boolean primary) {
        return indexEntry(title, sub, number, primary, false);
    }
    // compact لبلاطات نص الشاشة: رقم أصغر ومن غير سهم وخط أصغر عشان النص يفضل في سطر واحد
    LinearLayout indexEntry(String title, String sub, String number, boolean primary, boolean compact) {
        LinearLayout c = row();
        c.setGravity(Gravity.CENTER_VERTICAL);
        c.setBackground(round(primary ? GOLD : PANEL, primary ? 0 : HAIR, 22));
        c.setElevation(dp(primary ? 5 : 1));
        c.setPadding(dp(compact ? 12 : 16), dp(16), dp(compact ? 12 : 16), dp(16));
        c.setClickable(true); c.setFocusable(true);
        TextView num = tv(number, 14, primary ? GOLD : GOLD_L, true);
        num.setGravity(Gravity.CENTER);
        num.setBackground(round(primary ? 0xFFC19A49 : GOLD_TINT, 0, compact ? 12 : 14));
        int numDp = compact ? 36 : 44;
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(dp(numDp), dp(numDp));
        nlp.setMargins(dp(2), 0, dp(compact ? 8 : 12), 0);
        num.setLayoutParams(nlp);
        c.addView(num);
        LinearLayout texts = col();
        texts.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView t = tv(title, compact ? 20 : 20, primary ? DARK : TEXT, true);
        fitLine(t, 14, compact ? 20 : 20);
        t.setGravity(Gravity.START);
        texts.addView(t); // العنوان بس، من غير وصف تحته
        c.addView(texts);
        if (!compact) {
            TextView arrow = tv("‹", 26, primary ? 0xFFC19A49 : GOLD_L, true);
            arrow.setLayoutParams(new LinearLayout.LayoutParams(dp(24), LinearLayout.LayoutParams.WRAP_CONTENT));
            c.addView(arrow);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(5), 0, dp(5));
        c.setLayoutParams(lp);
        return c;
    }

    void buildHome() {
        ScrollView homeScroll = new ScrollView(this);
        homeScroll.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
        LinearLayout body = col();
        homeScroll.addView(body);
        homePanel.addView(homeScroll);

        TextView title = tv("حفظ القرآن", 50, TEXT, true);
        fitLine(title, 34, 50);
        title.setGravity(Gravity.START);
        title.setLineSpacing(0, 1.05f);
        title.setPadding(0, dp(8), 0, dp(2));
        body.addView(title);
        View mastRule = new View(this);
        mastRule.setBackgroundColor(GOLD);
        LinearLayout.LayoutParams mrLp = new LinearLayout.LayoutParams(dp(72), dp(3));
        mrLp.gravity = Gravity.START;
        mrLp.setMargins(0, dp(10), 0, dp(14));
        mastRule.setLayoutParams(mrLp);
        body.addView(mastRule);

        // شريط العلامة المرجعية كشريط كتاب عنابي
        LinearLayout hero = col();
        hero.setBackground(round(GOLD, 0, 28));
        hero.setElevation(dp(7));
        hero.setPadding(dp(22), dp(20), dp(22), dp(20));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        hlp.setMargins(0, dp(2), 0, dp(18));
        hero.setLayoutParams(hlp);
        bookmarkHeroTv = tv("", 28, DARK, true); // بطاقة العلامة: الزرارين بس
        lastReadTv = tv("", 13, 0xFFF0DFC8, false);
        LinearLayout heroBtns = row();
        Button goBookmark = btn("ارجع لعلامتك", 0xFFC19A49, GOLD);
        goBookmark.setBackground(round(0xFFC19A49, 0, 16));
        weight(goBookmark, 1.15f);
        Button continueBtn = btn("أكمل القراءة", 0x00000000, DARK);
        continueBtn.setBackground(round(0x00000000, 0xFFC19A49, 16));
        weight(continueBtn, 1f);
        heroBtns.addView(goBookmark); heroBtns.addView(continueBtn);
        hero.addView(heroBtns);
        body.addView(hero);
        goBookmark.setOnClickListener(v -> showBookmarks());
        continueBtn.setOnClickListener(v -> showScreen(1));

        LinearLayout primaryRow = row();
        LinearLayout cTasmee = indexEntry("التسميع", "اقرأ بصوتك وصحح كلمة كلمة", "١", true, true);
        LinearLayout cMushaf = indexEntry("المصحف", "٦٠٤ صفحة مدنية", "٢", false, true);
        LinearLayout.LayoutParams ptLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.15f);
        ptLp.setMargins(dp(4), dp(5), dp(4), dp(5)); cTasmee.setLayoutParams(ptLp);
        LinearLayout.LayoutParams pmLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        pmLp.setMargins(dp(4), dp(5), dp(4), dp(5)); cMushaf.setLayoutParams(pmLp);
        primaryRow.addView(cTasmee); primaryRow.addView(cMushaf);
        body.addView(primaryRow);

        TextView sec = tv("كل الأقسام", 14, GOLD_L, true);
        sec.setGravity(Gravity.START);
        sec.setLetterSpacing(0.06f);
        sec.setPadding(0, dp(20), 0, dp(6));
        body.addView(sec);
        LinearLayout cIndex = indexEntry("الفهرس", "السور والأجزاء والصفحات", "٣", false);
        LinearLayout cSearch = indexEntry("البحث", "دوّر على أي آية بكلمتين", "٤", false);
        LinearLayout cReciters = indexEntry("القرّاء", "اسمع أو نزّل سورة بصوت قارئك", "٥", false);
        LinearLayout cDownloads = indexEntry("التنزيلات", "سورك المحفوظة بدون نت", "٦", false);
        LinearLayout cAdhkar = indexEntry("الأذكار", "الصباح والمساء والنوم والمسبحة", "٧", false);
        LinearLayout cSettings = indexEntry("الإعدادات والألوان", "لون الصفحة والقارئ والعلامة", "٨", false);
        body.addView(cIndex); body.addView(cSearch); body.addView(cReciters);
        body.addView(cDownloads); body.addView(cAdhkar); body.addView(cSettings);

        cMushaf.setOnClickListener(v -> showScreen(1));
        cTasmee.setOnClickListener(v -> showScreen(2));
        cAdhkar.setOnClickListener(v -> showScreen(3));
        cSettings.setOnClickListener(v -> showScreen(4));
        cIndex.setOnClickListener(v -> showScreen(5));
        cSearch.setOnClickListener(v -> showScreen(6));
        cReciters.setOnClickListener(v -> showScreen(7));
        cDownloads.setOnClickListener(v -> showScreen(8));
    }

    // ===== العلامات: لحد خمس علامات، دوسة «علّم» على صفحة معلّمة تشيل علامتها =====
    List<Integer> bookmarks() {
        List<Integer> list = new ArrayList<>();
        String saved = prefs.getString("bookmarks", "");
        if (saved != null && !saved.isEmpty()) {
            for (String part : saved.split(",")) {
                try {
                    int pg = Integer.parseInt(part.trim());
                    if (pg >= 1 && pg <= 604 && !list.contains(pg) && list.size() < 5) list.add(pg);
                } catch (Exception e) { }
            }
        }
        if (list.isEmpty()) { // ترحيل العلامة القديمة الواحدة
            int old = prefs.getInt("bookmark", -1);
            if (old >= 1 && old <= 604) list.add(old);
        }
        return list;
    }
    void saveBookmarks(List<Integer> list) {
        StringBuilder sb = new StringBuilder();
        for (int pg : list) { if (sb.length() > 0) sb.append(','); sb.append(pg); }
        SharedPreferences.Editor ed = prefs.edit().putString("bookmarks", sb.toString());
        if (list.isEmpty()) ed.remove("bookmark"); else ed.putInt("bookmark", list.get(0));
        ed.apply();
    }
    void toggleBookmark(int pg) {
        List<Integer> list = bookmarks();
        if (list.contains(pg)) {
            list.remove(Integer.valueOf(pg));
            saveBookmarks(list);
            Toast.makeText(this, "اتشالت العلامة من صفحة " + pg, Toast.LENGTH_SHORT).show();
        } else if (list.size() >= 5) {
            new AlertDialog.Builder(this)
                    .setTitle("العلامات كاملة")
                    .setMessage("عندك خمس علامات كاملين. شيل واحدة الأول من «ارجع لعلامتك» أو دوس «علّم» على صفحة معلّمة، وبعدين علّم على الصفحة دي.")
                    .setPositiveButton("تمام", null)
                    .show();
        } else {
            list.add(pg);
            saveBookmarks(list);
            Toast.makeText(this, "اتحفظت علامة عند صفحة " + pg + " (" + list.size() + " من ٥)", Toast.LENGTH_SHORT).show();
        }
        updatePageLabel(); updateLastRead();
    }
    // قائمة العلامات: كل علامة بأول آية من صفحتها، والدوسة تفتح الصفحة
    void showBookmarks() {
        List<Integer> list = bookmarks();
        if (list.isEmpty()) {
            Toast.makeText(this, "مفيش علامات لسه - دوس «علّم» فوق أي صفحة في المصحف", Toast.LENGTH_LONG).show();
            return;
        }
        String[] items = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            int pg = list.get(i);
            String first = "";
            if (pg < pageIndex.size() && !pageIndex.get(pg).isEmpty()) {
                int[] sa = pageIndex.get(pg).get(0);
                String t = ayahs.get(sa[0] - 1).get(sa[1] - 1);
                if (t.length() > 70) t = t.substring(0, 70) + "…";
                first = "سورة " + SURAHS[sa[0] - 1] + " آية " + sa[1] + ": " + t;
            }
            items[i] = "صفحة " + pg + " - " + first;
        }
        new AlertDialog.Builder(this)
                .setTitle("علاماتك (" + list.size() + " من ٥)")
                .setItems(items, (d, which) -> goToPage(list.get(which), -1, -1))
                .setNegativeButton("إغلاق", null)
                .show();
    }

    void updateLastRead() {
        List<Integer> bms = bookmarks();
        int bm = bms.isEmpty() ? page : bms.get(0);
        if (bookmarkHeroTv != null)
            bookmarkHeroTv.setText("صفحة " + bm + "  -  سورة " + pageSurah(bm));
        if (lastReadTv != null)
            lastReadTv.setText("آخر قراءة: صفحة " + page + " - سورة " + pageSurah(page)
                    + "   -   علّم على أي صفحة من زرار «علّم» فوق المصحف");
    }

    // ===== المصحف =====
    Button pill(String text, int fill, int color) {
        Button b = new FitButton(this);
        b.setText(text); b.setTextSize(13); b.setTextColor(color);
        b.setTypeface(Typeface.DEFAULT_BOLD); b.setAllCaps(false);
        b.setBackground(round(fill, HAIR, 18));
        b.setMinWidth(0); b.setMinimumWidth(0);
        b.setGravity(Gravity.CENTER);
        b.setIncludeFontPadding(true);
        b.setPadding(dp(7), dp(7), dp(7), dp(7));
        b.setMinHeight(dp(44)); b.setMinimumHeight(dp(44));
        return b;
    }

    void buildMushaf() {
        // الصفحة واخدة الشاشة كلها من الطرف للطرف، والتحكم طبقة خفيفة فوقها
        mushafPanel.setPadding(0, 0, 0, 0);
        mushafFrame = new FrameLayout(this);
        mushafFrame.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        mushafPanel.addView(mushafFrame, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));

        mushafView = new MushafView(this);
        mushafView.hidePageDetails = true; // رقم الصفحة والسورة والجزء في الشريط اللي فوق بس
        mushafView.surahNames = SURAHS;
        mushafView.juzPages = JUZ_PAGES;
        mushafView.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        mushafView.listener = new MushafView.Listener() {
            @Override public void onAyahTap(int surah, int ayah) { ayahOptions(surah, ayah); }
            @Override public void onPageChanged(int np) {
                page = np; highlightS = -1; highlightA = -1;
                prefs.edit().putInt("page", page).apply();
                updatePageLabel();
            }
        };
        mushafFrame.addView(mushafView);

        // أدوات عائمة خفيفة بس، من غير شريط فوق يداري اسم السورة ولا رقم صفحة مكرر
        // الصفحة بتنزاح من تحتها (inset) فالترويسة وأول سطر باينين، والدوس على حافة الشاشة يخفيها ويظهرها
        mushafTopBar = row(); mushafTopBar.setGravity(Gravity.CENTER_VERTICAL);
        mushafTopBar.setPadding(dp(10), dp(8), dp(10), dp(4));
        Button back = pill("رجوع", 0xE6FFFDF7, TEXT);
        back.setOnClickListener(v -> showScreen(0));
        bookmarkBtn = pill("علّم", 0xE6FFFDF7, TEXT);
        bookmarkBtn.setOnClickListener(v -> toggleBookmark(page));
        Button idx = pill("الفهرس", 0xE6FFFDF7, TEXT);
        idx.setOnClickListener(v -> showScreen(5));
        pageLabel = tv("", 13, TEXT, true);
        fitLine(pageLabel, 9, 13);
        pageLabel.setBackground(round(0xE6FFFDF7, HAIR, 18));
        pageLabel.setPadding(dp(10), dp(8), dp(10), dp(8));
        pageLabel.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        mushafTopBar.addView(back); mushafTopBar.addView(pageLabel);
        mushafTopBar.addView(bookmarkBtn); mushafTopBar.addView(idx);
        FrameLayout.LayoutParams topLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        topLp.gravity = Gravity.TOP;
        mushafFrame.addView(mushafTopBar, topLp);
        mushafView.onToolsTap = () -> setMushafToolsVisible(!mushafToolsVisible);

        // تحت: مفيش زحمة على الفاضي؛ حالة الصوت وزر الوقف يظهروا بس وقت السماع فعلًا
        // والتقليب بالسحب واللمس كفاية، مفيش زراري صفحة قبلها/بعدها
        mushafBottomBar = row();
        mushafBottomBar.setGravity(Gravity.CENTER_VERTICAL);
        mushafBottomBar.setPadding(dp(10), dp(4), dp(10), dp(10));
        audioStatus = tv("", 12, TEXT, false);
        fitLine(audioStatus, 9, 12);
        audioStatus.setBackground(round(0xE6FFFDF7, HAIR, 18));
        audioStatus.setPadding(dp(12), dp(8), dp(12), dp(8));
        audioStatus.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Button stop = pill("وقّف الصوت", 0xE6FFFDF7, RED);
        stop.setOnClickListener(v -> { stopAudio(); stopTts(); refreshAudioBar(); });
        mushafBottomBar.addView(audioStatus); mushafBottomBar.addView(stop);
        mushafBottomBar.setVisibility(View.GONE);
        FrameLayout.LayoutParams botLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        botLp.gravity = Gravity.BOTTOM;
        mushafFrame.addView(mushafBottomBar, botLp);
        setMushafToolsVisible(true);

        // ستارة شفافة خفيفة ورا لوحة الاختيارات، الدوس عليها يقفلها ويرجع للصفحة كاملة
        sheetScrim = new View(this);
        sheetScrim.setBackgroundColor(0x40000000);
        sheetScrim.setVisibility(View.GONE);
        sheetScrim.setOnClickListener(v -> hideSheet());
        mushafFrame.addView(sheetScrim, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        // لوحة اختيارات سفلية أنيقة فوق الصفحة كاملة الشاشة
        ayahSheet = col();
        ayahSheet.setBackground(round(PANEL, HAIR, 28));
        ayahSheet.setElevation(dp(12));
        ayahSheet.setPadding(dp(16), dp(14), dp(16), dp(16));
        ayahSheet.setVisibility(View.GONE);
        View grab = new View(this);
        grab.setBackground(round(GOLD_D, 0, 3));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(dp(48), dp(5));
        glp.gravity = Gravity.CENTER_HORIZONTAL; glp.setMargins(0, 0, 0, dp(10));
        grab.setLayoutParams(glp);
        ayahSheet.addView(grab);
        sheetTitle = tv("", 20, TEXT, true);
        fitLine(sheetTitle, 14, 20);
        ayahSheet.addView(sheetTitle);
        ScrollView sheetScroll = new ScrollView(this);
        sheetOptions = col();
        sheetScroll.addView(sheetOptions);
        ayahSheet.addView(sheetScroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        sheetLp.gravity = Gravity.BOTTOM;
        sheetLp.setMargins(dp(8), 0, dp(8), dp(8));
        mushafFrame.addView(ayahSheet, sheetLp);

    }

    void setMushafToolsVisible(boolean visible) {
        mushafToolsVisible = visible;
        if (mushafTopBar != null) mushafTopBar.setVisibility(visible ? View.VISIBLE : View.GONE);
        refreshAudioBar();
    }
    // زر وقف الصوت وحالته يظهروا بس لما السماع شغال فعلًا، والصفحة تنزاح من تحت الأدوات
    void refreshAudioBar() {
        boolean playing = audioPlaying || dlRunning;
        if (mushafBottomBar != null)
            mushafBottomBar.setVisibility(playing ? View.VISIBLE : View.GONE);
        if (mushafView != null)
            mushafView.setToolsInset(mushafToolsVisible ? 0.065f : 0f, playing ? 0.07f : 0f);
    }
    void hideSheet() {
        if (ayahSheet != null) ayahSheet.setVisibility(View.GONE);
        if (sheetScrim != null) sheetScrim.setVisibility(View.GONE);
    }
    void showSheet() {
        sheetScrim.setVisibility(View.VISIBLE);
        ayahSheet.setVisibility(View.VISIBLE);
        ayahSheet.setTranslationY(dp(40)); ayahSheet.setAlpha(0f);
        ayahSheet.animate().translationY(0f).alpha(1f).setDuration(180).start();
    }
    Button sheetRow(String text, boolean gold, boolean muted) {
        Button b = new FitButton(this);
        b.setText(text); b.setTextSize(16);
        b.setTextColor(gold ? DARK : (muted ? MUTED : TEXT));
        b.setTypeface(Typeface.DEFAULT_BOLD); b.setAllCaps(false);
        b.setGravity(Gravity.CENTER);
        b.setBackground(gold ? round(GOLD, 0, 16) : round(PANEL, HAIR, 16));
        b.setPadding(dp(10), dp(10), dp(10), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(3), 0, dp(3));
        b.setLayoutParams(lp);
        return b;
    }

    void flipPage(int dir) {
        hideSheet();
        if (mushafView != null) mushafView.flipAnimated(dir);
    }

    void goToPage(int p, int hs, int ha) {
        hideSheet();
        page = Math.max(1, Math.min(604, p)); highlightS = hs; highlightA = ha;
        prefs.edit().putInt("page", page).apply();
        renderPage(true);
        showScreen(1);
    }

    void updatePageLabel() {
        StringBuilder header = new StringBuilder();
        int lastSurah = -1;
        for (int[] sa : pageIndex.get(page)) {
            if (sa[0] != lastSurah) {
                if (header.length() > 0) header.append(" • ");
                header.append(SURAHS[sa[0] - 1]); lastSurah = sa[0];
            }
        }
        int juz = 1;
        for (int i = 0; i < JUZ_PAGES.length; i++) if (page >= JUZ_PAGES[i]) juz = i + 1;
        if (pageLabel != null) pageLabel.setText("صفحة " + page + "  •  " + header + "  •  الجزء " + juz);
        if (bookmarkBtn != null) {
            boolean marked = bookmarks().contains(page);
            bookmarkBtn.setText("علّم");
            bookmarkBtn.setBackground(round(marked ? GOLD : 0xF2FFFDF7, marked ? 0 : HAIR, 8));
            bookmarkBtn.setTextColor(marked ? DARK : TEXT);
        }
    }

    void renderPage(boolean scrollTop) {
        int[] th = THEMES[Math.max(0, Math.min(THEMES.length - 1, theme))];
        mushafPanel.setBackgroundColor(th[0]);
        if (mushafFrame != null) mushafFrame.setBackgroundColor(th[0]);
        if (mushafView != null) {
            mushafView.setTheme(th[0], th[1], th[2]);
            mushafView.setPage(page, highlightS, highlightA);
        }
        updatePageLabel();
    }

    static final String[] RECITERS = {"الشيخ المنشاوي مرتل", "الشيخ محمد أيوب مرتل", "الشيخ ماهر المعيقلي",
            "الشيخ أحمد عبد الرازق نصر", "الشيخ ياسر الدوسري", "الشيخ أنس جلهوم",
            "الشيخ مصطفى إسماعيل", "الشيخ محمود علي البنا"};
    static final String[] RECITER_DIRS = {"Minshawy_Murattal_128kbps", "Muhammad_Ayyoub_128kbps", "MaherAlMuaiqly128kbps",
            "", "Yasser_Ad-Dussary_128kbps", "", "", ""};
    static final String[] RECITER_CACHE = {"minshawi", "ayyoub", "maher", "nasr", "dosari", "anas", "mustafa", "banna"};
    // أحمد عبد الرازق نصر وأنس جلهوم ومصطفى إسماعيل ومحمود علي البنا متوفرين سور كاملة بس (مش آية بآية)
    // أحمد نصر: نفس تسجيل صفحة «أحمد نصر» على إسلام ويب (اتقارنت الفاتحة والناس مدة وبصمة صوت)،
    // ومداد/Way2Quran بيقولوا ختمة أحمد عبد الرازق نصر مفهرسة باسم أحمد نصر.
    // أنس جلهوم: نسخة MoroccoVoice 128kbps ووسم الملفات باسم القارئ، وهي النسخة الكاملة المعروفة له.
    // مصطفى والبنا: من CDN mp3quran نفسه اللي توقيتات الآيات منشورة عليه، فالتوقيت
    // بيطابق الملف بالثانية (نسخة البنا على الأرشيف تسجيل مختلف الإيقاع فكانت الآية
    // بتبدأ من نص اللي قبلها). والCDN سريع وبيدعم Range فالآية تبدأ على طول.
    static final String[] SURAH_BASES = {"", "", "",
            "https://archive.org/download/002_2019bbbbbbbbbbbbbbbbbbbb201908/", "",
            "https://archive.org/download/128kb-anas--galhoom-----mp3--full--mushaf--quran--114--sora--/",
            "https://cdn.mp3quran.net/audio/mustafa-ismail/r1/",
            "https://cdn.mp3quran.net/audio/mahmoud-banna/r1/"};
    // حجم ترويسة ID3 في أول ملف السورة عند كل قارئ سور كاملة (ثابت تقريبًا)،
    // عشان موضع الآية بالبايت = الترويسة + الثانية × 16000 (128kbps)
    static final int[] SURAH_ID3 = {0, 0, 0, 22648, 0, 150941, 8920, 8913};
    static final String[] SURAH_EXTS = {"mp3", "mp3", "mp3", "mp3", "mp3", "mp3", "mp3", "mp3"};
    // سرعة القراءة التقريبية (كلمة في الدقيقة) لتقدير حجم السورة قبل التنزيل
    static final int[] RECITER_WPM = {47, 44, 64, 42, 55, 51, 40, 42};
    // معامل حجم الملف الفعلي مقارنة بـ128kbps
    static final double[] RECITER_RATE = {1, 1, 1, 1, 1, 1, 1, 1};
    int reciter() { return Math.max(0, Math.min(RECITERS.length - 1, prefs.getInt("reciter", 0))); }
    static boolean surahOnly(int rec) { return rec == 3 || rec == 5 || rec == 6 || rec == 7; }
    boolean surahOnlyReciter() { return surahOnly(reciter()); }

    void ayahOptions(final int s, final int a) {
        sheetS = s; sheetA = a;
        sheetTitle.setText("سورة " + SURAHS[s - 1] + " - آية " + a);
        sheetOptions.removeAllViews();
        Button readers = sheetRow("القرّاء - دلوقتي: " + RECITERS[reciter()], true, false);
        readers.setOnClickListener(v -> pickReciter());
        sheetOptions.addView(readers);
        // تنظيم مختصر: سماع جواه آية/صفحة/سورة، وتنزيل جواه آية/صفحة/سورة
        addSheetSubmenu("سماع", () -> listenOptions(s, a));
        addSheetSubmenu("تنزيل", () -> downloadOptions(s, a));
        addSheetOption("تفسير الآية", () -> showTafsir(s, a));
        addSheetOption("اسمع التفسير بصوت الجهاز", () -> speakTafsir(s, a));
        addSheetOption("سمّع من الآية دي", () -> {
            surah = s; fromAyah = a; toAyah = ayahs.get(s - 1).size();
            applyRange(); showScreen(2);
        });
        addSheetOption("إغلاق", null);
        showSheet();
    }

    void addSheetSubmenu(String text, Runnable open) {
        Button b = sheetRow(text, false, false);
        b.setOnClickListener(v -> open.run());
        sheetOptions.addView(b);
    }

    void listenOptions(final int s, final int a) {
        sheetTitle.setText("سماع - " + RECITERS[reciter()]);
        sheetOptions.removeAllViews();
        if (surahOnlyReciter()) {
            addSheetOption("الآية", () -> {
                List<int[]> q = new ArrayList<>(); q.add(new int[]{reciter(), s, a, a, 1});
                playSegments(q);
            });
            addSheetOption("الصفحة", () -> playSegments(pageSegments(reciter())));
            addSheetOption("السورة", () -> playSurahFile(reciter(), s));
            addSheetOption("كرر الآية ٣ مرات", () -> {
                List<int[]> q = new ArrayList<>(); q.add(new int[]{reciter(), s, a, a, 3});
                playSegments(q);
            });
            addSheetOption("كرر الآية ٥ مرات", () -> {
                List<int[]> q = new ArrayList<>(); q.add(new int[]{reciter(), s, a, a, 5});
                playSegments(q);
            });
        } else {
            addSheetOption("الآية", () -> { List<int[]> q = new ArrayList<>(); q.add(new int[]{s, a}); playQueue(q); });
            addSheetOption("الصفحة", () -> {
                List<int[]> q = new ArrayList<>();
                for (int[] sa : pageIndex.get(page)) q.add(new int[]{sa[0], sa[1]});
                playQueue(q);
            });
            addSheetOption("السورة", () -> {
                List<int[]> q = new ArrayList<>();
                for (int ai = 1; ai <= ayahs.get(s - 1).size(); ai++) q.add(new int[]{s, ai});
                playQueue(q);
            });
            addSheetOption("كرر الآية ٣ مرات", () -> {
                List<int[]> q = new ArrayList<>();
                for (int r = 0; r < 3; r++) q.add(new int[]{s, a});
                playQueue(q);
            });
            addSheetOption("كرر الآية ٥ مرات", () -> {
                List<int[]> q = new ArrayList<>();
                for (int r = 0; r < 5; r++) q.add(new int[]{s, a});
                playQueue(q);
            });
        }
        addSheetSubmenu("رجوع", () -> ayahOptions(s, a));
        showSheet();
    }

    void downloadOptions(final int s, final int a) {
        final int rec = reciter();
        sheetTitle.setText("تنزيل - " + RECITERS[rec]);
        sheetOptions.removeAllViews();
        addSheetOption("الآية", () -> downloadAyahChoice(rec, s, a));
        addSheetOption("الصفحة", () -> downloadPageChoice(rec));
        addSheetOption("السورة (" + fmtSize(estSurahBytes(rec, s)) + " تقريبًا)",
                () -> confirmDownloadSurahChoice(rec, s));
        addSheetSubmenu("رجوع", () -> ayahOptions(s, a));
        showSheet();
    }

    // ===== تنزيل آية/صفحة/سورة بصوت القارئ المختار من اختيارات الآية =====
    File segmentFile(int rec, int s, int a1, int a2) {
        return new File(reciterDir(rec), "seg-" + s + "-" + a1 + "-" + a2 + ".mp3");
    }

    void downloadAyahChoice(final int rec, final int s, final int a) {
        if (dlRunning) { Toast.makeText(this, "في تنزيل شغال - استنى يخلص", Toast.LENGTH_SHORT).show(); return; }
        if (!surahOnly(rec)) {
            File f = ayahFile(rec, s, a);
            if (f.exists() && f.length() > 1000) {
                Toast.makeText(this, "الآية محفوظة عندك بصوت " + RECITERS[rec] + " وتشتغل بدون نت", Toast.LENGTH_LONG).show();
                return;
            }
            runDownload("آية " + a + " من سورة " + SURAHS[s - 1], () -> downloadAyah(rec, s, a, f));
            return;
        }
        File dest = segmentFile(rec, s, a, a);
        if (dest.exists() && dest.length() > 10000) {
            Toast.makeText(this, "الآية محفوظة عندك بصوت " + RECITERS[rec] + " وتشتغل بدون نت", Toast.LENGTH_LONG).show();
            return;
        }
        runDownload("آية " + a + " من سورة " + SURAHS[s - 1], () -> downloadSegment(rec, s, a, a, dest));
    }

    void downloadPageChoice(final int rec) {
        if (dlRunning) { Toast.makeText(this, "في تنزيل شغال - استنى يخلص", Toast.LENGTH_SHORT).show(); return; }
        final int pg = page;
        if (!surahOnly(rec)) {
            List<int[]> ayahsPage = new ArrayList<>(pageIndex.get(pg));
            runDownload("صفحة " + pg, () -> {
                boolean ok = true;
                for (int[] sa : ayahsPage) {
                    File f = ayahFile(rec, sa[0], sa[1]);
                    if (f.exists() && f.length() > 1000) continue;
                    if (!downloadAyah(rec, sa[0], sa[1], f)) ok = false;
                }
                return ok;
            });
            return;
        }
        List<int[]> segs = pageSegments(rec);
        runDownload("صفحة " + pg, () -> {
            boolean ok = true;
            for (int[] seg : segs) {
                File dest = segmentFile(rec, seg[1], seg[2], seg[3]);
                if (dest.exists() && dest.length() > 10000) continue;
                if (!downloadSegment(rec, seg[1], seg[2], seg[3], dest)) ok = false;
            }
            return ok;
        });
    }

    void confirmDownloadSurahChoice(final int rec, final int s) {
        if (dlRunning) { Toast.makeText(this, "في تنزيل شغال - استنى يخلص", Toast.LENGTH_SHORT).show(); return; }
        if (surahComplete(rec, s)) {
            Toast.makeText(this, "سورة " + SURAHS[s - 1] + " محفوظة عندك بصوت " + RECITERS[rec], Toast.LENGTH_LONG).show();
            return;
        }
        String msg = "هتنزّل سورة " + SURAHS[s - 1] + " بصوت " + RECITERS[rec]
                + "، الحجم التقريبي " + fmtSize(estSurahBytes(rec, s)) + "."
                + (surahOnly(rec) ? " القارئ ده سور كاملة بس، والسور الطويلة ملفاتها كبيرة." : "")
                + " بعد التنزيل تشتغل بدون نت وهتلاقيها في التنزيلات تحت القارئ.";
        new AlertDialog.Builder(this)
                .setTitle("تنزيل سورة " + SURAHS[s - 1])
                .setMessage(msg)
                .setPositiveButton("نزّل", (d, w) -> downloadSurah(rec, s))
                .setNegativeButton("إلغاء", null)
                .show();
    }

    interface DownloadJob { boolean run(); }

    void runDownload(final String label, final DownloadJob job) {
        dlRunning = true; dlCancel = false;
        audioStatus.setText("بينزّل " + label + "…"); refreshAudioBar();
        new Thread(() -> {
            boolean ok = false;
            try { ok = job.run(); } catch (Exception e) { }
            final boolean fok = ok;
            runOnUiThread(() -> {
                dlRunning = false; refreshAudioBar();
                audioStatus.setText(fok
                        ? "خلص تنزيل " + label + " - بقت عندك بدون نت في التنزيلات"
                        : "تنزيل " + label + " ما كملش - اتأكد من النت وجرّب تاني");
                Toast.makeText(this, fok ? "نزلت " + label + " بدون نت" : "التنزيل ما كملش", Toast.LENGTH_LONG).show();
                refreshDownloads(); refreshReciters();
            });
        }).start();
    }

    // تنزيل مقطع آية/صفحة لقارئ سور كاملة وحفظه ملف لوحده تحت القارئ
    boolean downloadSegment(int rec, int s, int a1, int a2, File dest) {
        try {
            File local = surahFile(rec, s);
            boolean haveLocal = local.exists() && local.length() > 10000;
            String url = SURAH_BASES[rec] + String.format(Locale.US, "%03d." + SURAH_EXTS[rec], s);
            double startSec, endSec;
            if (TIMING_READ[rec] > 0 && !(haveLocal && rec == 7)) {
                java.util.Map<Integer, long[]> timing = fetchTiming(rec, s);
                if (timing == null || !timing.containsKey(a1) || !timing.containsKey(a2)) return false;
                startSec = timing.get(a1)[0] / 1000.0;
                endSec = timing.get(a2)[1] / 1000.0;
            } else {
                double[] range = alignedRange(rec, s, a1, a2, haveLocal ? local : null, haveLocal ? null : url);
                if (range == null) return false;
                startSec = range[0]; endSec = range[1];
            }
            double sliceFrom = Math.max(0, startSec - 0.25);
            File slice = fetchSlice(haveLocal ? local : null, haveLocal ? null : url, rec, sliceFrom, endSec + 0.35, -1);
            if (slice == null) return false;
            // انسخ المقطع لمجلد تنزيلات القارئ
            File tmp = new File(dest.getAbsolutePath() + ".tmp");
            try (InputStream in = new FileInputStream(slice);
                 FileOutputStream out = new FileOutputStream(tmp)) {
                byte[] buf = new byte[65536]; int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            }
            if (tmp.length() < 10000) { tmp.delete(); return false; }
            if (dest.exists()) dest.delete();
            return tmp.renameTo(dest);
        } catch (Exception e) {
            return false;
        }
    }

    // بداية ونهاية الآيات بالثانية بمحاذاة نموذج التسميع (من الكاش أو محاذاة جديدة)
    double[] alignedRange(int rec, int s, int a1, int a2, File local, String url) throws Exception {
        File cache = new File(reciterDir(rec), "align-" + s + "-" + a1 + "-" + a2 + ".txt");
        double[] cached = readAlignCache(cache);
        if (cached != null) return cached;
        double[] frac = segmentFractions(rec, s, a1, a2);
        long totalBytes = local != null ? local.length() : remoteSize(url);
        if (totalBytes <= 0) return null;
        double durSec = Math.max(1, (totalBytes - SURAH_ID3[rec]) / 16000.0);
        double estStart = frac[0] * durSec, estEnd = frac[1] * durSec;
        double winFrom = Math.max(0, estStart - 90);
        double winTo = Math.min(durSec, estEnd + 90);
        File slice = fetchSlice(local, url, rec, winFrom, winTo, -1);
        if (slice == null) return null;
        double[] found = alignInSlice(slice, s, a1, a2, estStart - winFrom, estEnd - winFrom, -1);
        if (found == null) return new double[]{estStart, estEnd};
        double[] range = new double[]{winFrom + found[0], winFrom + found[1]};
        writeAlignCache(cache, range[0], range[1]);
        return range;
    }

    void addSheetOption(String text, Runnable action) {
        Button b = sheetRow(text, false, action == null);
        b.setOnClickListener(v -> { hideSheet(); if (action != null) action.run(); });
        sheetOptions.addView(b);
    }

    void pickReciter() {
        sheetTitle.setText("اختار القارئ");
        sheetOptions.removeAllViews();
        for (int i = 0; i < RECITERS.length; i++) {
            final int ww = i;
            String label = (ww == reciter() ? "(الحالي) " : "") + RECITERS[ww];
            Button b = sheetRow(label, ww == reciter(), false);
            b.setOnClickListener(v -> {
                prefs.edit().putInt("reciter", ww).apply();
                audioStatus.setText("القارئ دلوقتي: " + RECITERS[ww] + " - دوس على أي آية تسمعها");
                ayahOptions(sheetS, sheetA);
            });
            sheetOptions.addView(b);
        }
        Button backBtn = sheetRow("رجوع للاختيارات", false, true);
        backBtn.setOnClickListener(v -> ayahOptions(sheetS, sheetA));
        sheetOptions.addView(backBtn);
        showSheet();
    }

    // قارئ سور كاملة: يسمع على طول بالنت من غير تنزيل، والتنزيل اختيار لوحده من قسم القرّاء
    void playSurahFile(final int rec, final int s) {
        final File f = surahFile(rec, s);
        if (f.exists() && f.length() > 10000) { playSurahFileNow(rec, s, f); return; }
        stopAudio(); stopTts();
        final int gen = ++audioGen; audioPlaying = true; refreshAudioBar();
        audioStatus.setText("بيشغّل سورة " + SURAHS[s - 1] + " بصوت " + RECITERS[rec] + " بالنت على طول…");
        String url = SURAH_BASES[rec] + String.format(Locale.US, "%03d." + SURAH_EXTS[rec], s);
        new Thread(() -> {
            boolean ok = playUrl(url, gen);
            // البث فشل: ما ننزّلش السورة كلها من غير إذنه، نقوله وهو يختار من التنزيل
            if (gen == audioGen) {
                audioPlaying = false; runOnUiThread(this::refreshAudioBar);
                final boolean fok = ok;
                runOnUiThread(() -> audioStatus.setText(fok
                        ? "خلصت السورة - دوس على أي آية تسمع سورة تانية"
                        : "ما عرفش يشغّل الصوت - اتأكد من النت وجرّب تاني، أو نزّل السورة من قسم القرّاء"));
            }
        }).start();
    }

    // روابط أرشيف الإنترنت بتعمل تحويل 302 لمضيف تاني، ومشغّل أندرويد بيعلّق عليها،
    // فبنحل التحويل بنفسنا ونبعت للمشغّل الرابط النهائي المباشر
    String resolveUrl(String url) {
        if (!url.contains("archive.org")) return url; // باقي المصادر مباشرة، ما نضيعش طلب زيادة
        String cur = url;
        for (int i = 0; i < 5; i++) {
            HttpURLConnection c = null;
            try {
                c = (HttpURLConnection) new URL(cur).openConnection();
                c.setInstanceFollowRedirects(false);
                c.setConnectTimeout(10000); c.setReadTimeout(10000);
                c.setRequestProperty("User-Agent", "Mozilla/5.0");
                c.setRequestProperty("Range", "bytes=0-0");
                int code = c.getResponseCode();
                String loc = c.getHeaderField("Location");
                c.disconnect();
                if ((code == 301 || code == 302 || code == 303 || code == 307 || code == 308) && loc != null)
                    cur = new URL(new URL(cur), loc).toString();
                else return cur;
            } catch (Exception e) {
                if (c != null) c.disconnect();
                return cur;
            }
        }
        return cur;
    }

    // تشغيل مباشر من النت من غير ما ينزّل الملف الأول
    boolean playUrl(String url, int gen) {
        final String src = resolveUrl(url);
        final Object lock = new Object();
        final boolean[] done = {false};
        final boolean[] ok = {false};
        runOnUiThread(() -> {
            try {
                if (!audioPlaying || gen != audioGen) { synchronized (lock) { done[0] = true; lock.notifyAll(); } return; }
                if (player != null) { player.release(); player = null; }
                player = new MediaPlayer();
                player.setDataSource(src);
                player.setOnPreparedListener(mp -> { ok[0] = true; mp.start(); });
                player.setOnCompletionListener(mp -> { synchronized (lock) { done[0] = true; lock.notifyAll(); } });
                player.setOnErrorListener((mp, what, extra) -> { synchronized (lock) { done[0] = true; lock.notifyAll(); } return true; });
                player.prepareAsync();
            } catch (Exception e) { synchronized (lock) { done[0] = true; lock.notifyAll(); } }
        });
        long deadline = System.currentTimeMillis() + 45000;
        synchronized (lock) {
            while (!done[0] && audioPlaying && gen == audioGen) {
                try { lock.wait(400); } catch (InterruptedException e) { return false; }
                if (!ok[0] && System.currentTimeMillis() > deadline) break;
            }
        }
        if (!done[0]) {
            try { if (player != null && gen == audioGen) { player.stop(); player.release(); player = null; } }
            catch (Exception e) { }
        }
        return ok[0] && gen == audioGen;
    }

    void playSurahFileNow(int rec, int s, File f) {
        stopAudio(); stopTts();
        final int gen = ++audioGen; audioPlaying = true; refreshAudioBar();
        audioStatus.setText(RECITERS[rec] + " - سورة " + SURAHS[s - 1] + " كاملة");
        new Thread(() -> {
            playFile(f, gen);
            audioPlaying = false; runOnUiThread(this::refreshAudioBar);
            runOnUiThread(() -> audioStatus.setText("خلصت السورة - دوس على أي آية تسمع سورة تانية"));
        }).start();
    }

    // ===== سماع آية/صفحة لقارئ ملفاته سور كاملة: تشغيل ملف السورة من توقيت الآية لنهايتها =====
    // مصطفى إسماعيل (125) ومحمود علي البنا (121) لهم توقيتات آيات منشورة على mp3quran،
    // بنستخدمها كنِسب من مدة الملف الفعلية عشان تناسب نسخة الملف اللي عندنا.
    // أنس جلهوم وأحمد عبد الرازق نصر مفيش توقيتات منشورة لهم، فالتوقيت تقديري متناسب مع طول الآية.
    static final int[] TIMING_READ = {0, 0, 0, 0, 0, 0, 125, 121};

    List<int[]> pageSegments(int rec) {
        List<int[]> q = new ArrayList<>();
        for (int[] sa : pageIndex.get(page)) {
            if (!q.isEmpty() && q.get(q.size() - 1)[1] == sa[0] && q.get(q.size() - 1)[3] == sa[1] - 1)
                q.get(q.size() - 1)[3] = sa[1];
            else q.add(new int[]{rec, sa[0], sa[1], sa[1], 1});
        }
        return q;
    }

    void playSegments(final List<int[]> segs) {
        stopAudio(); stopTts();
        final int gen = ++audioGen; audioPlaying = true; refreshAudioBar();
        new Thread(() -> {
            boolean ok = true;
            for (int[] seg : segs) {
                if (!audioPlaying || gen != audioGen) return;
                final int rec = seg[0], s = seg[1], a1 = seg[2], a2 = seg[3], rep = seg[4];
                runOnUiThread(() -> audioStatus.setText(RECITERS[rec] + " - سورة " + SURAHS[s - 1]
                        + (a1 == a2 ? " آية " + a1 : " الآيات " + a1 + " إلى " + a2) + "…"));
                for (int r = 0; r < rep; r++) {
                    if (!audioPlaying || gen != audioGen) return;
                    ok = playSegmentOnce(rec, s, a1, a2, gen);
                    if (!ok) break;
                }
                if (!ok) break;
            }
            if (gen == audioGen) {
                audioPlaying = false;
                final boolean fok = ok;
                runOnUiThread(() -> { refreshAudioBar(); audioStatus.setText(fok
                        ? "خلصت التلاوة - دوس على أي آية تسمعها"
                        : "ما عرفش يشغّل الصوت - اتأكد من النت وجرّب تاني، أو نزّل السورة من قسم القرّاء"); });
            }
        }).start();
    }

    // سماع الآية عند قارئ سور كاملة من غير انتظار تحميل السورة ولا تقديم بيعلّق:
    // بننزّل بس الجزء اللازم حوالين الآية بطلب Range ونشغّله من ملف محلي.
    // مصطفى والبنا توقيتاتهم منشورة ومطابقة لملف الCDN فالجزء صغير وبيبدأ على طول.
    // أنس وأحمد نصر مفيش توقيتات منشورة والتقدير ممكن يغلط بعشرات الثواني في السور
    // الطويلة (اتقاس فعليًا)، فبننزّل نافذة حوالين التقدير ونحاذي بداية الآية ونهايتها
    // بنموذج التسميع نفسه اللي في التطبيق، والنتيجة بتتحفظ فالمرة اللي بعدها فورية.
    boolean playSegmentOnce(int rec, int s, int a1, int a2, int gen) {
        try {
            // المقطع المنزّل من اختيارات الآية يشتغل على طول بدون نت
            File savedSeg = segmentFile(rec, s, a1, a2);
            if (savedSeg.exists() && savedSeg.length() > 10000)
                return playLocalRange(savedSeg, 0, 1e9, gen);
            File local = surahFile(rec, s);
            boolean haveLocal = local.exists() && local.length() > 10000;
            String url = SURAH_BASES[rec] + String.format(Locale.US, "%03d." + SURAH_EXTS[rec], s);
            if (TIMING_READ[rec] > 0) {
                java.util.Map<Integer, long[]> timing = fetchTiming(rec, s);
                if (timing != null && timing.containsKey(a1) && timing.containsKey(a2)) {
                    double startSec = timing.get(a1)[0] / 1000.0;
                    double endSec = timing.get(a2)[1] / 1000.0;
                    // ملف البنا المحفوظ من النسخة القديمة تسجيل مختلف الإيقاع، فتوقيت الCDN ما ينطبقش عليه
                    if (haveLocal && rec == 6) return playSlice(local, null, rec, startSec, endSec, gen);
                    if (!haveLocal) return playSlice(null, url, rec, startSec, endSec, gen);
                    // عنده ملف البنا القديم: حاذي جواه بدل ما ننزّل من النت
                    return playAligned(local, null, rec, s, a1, a2, gen);
                }
            }
            return playAligned(haveLocal ? local : null, haveLocal ? null : url, rec, s, a1, a2, gen);
        } catch (Exception e) {
            return false;
        }
    }

    // تنزيل/قص جزء صغير حوالين الآية وتشغيله محليًا من أولها لآخرها
    boolean playSlice(File local, String url, int rec, double startSec, double endSec, int gen) throws Exception {
        double sliceFrom = Math.max(0, startSec - 2.0);
        double sliceTo = endSec + 1.0;
        File slice = fetchSlice(local, url, rec, sliceFrom, sliceTo, gen);
        if (slice == null) return false;
        return playLocalRange(slice, startSec - sliceFrom - 0.25, endSec - sliceFrom + 0.35, gen);
    }

    // محاذاة بداية الآية ونهايتها بنموذج التسميع جوه نافذة حوالين التقدير
    boolean playAligned(File local, String url, int rec, int s, int a1, int a2, int gen) throws Exception {
        File cache = new File(reciterDir(rec), "align-" + s + "-" + a1 + "-" + a2 + ".txt");
        double[] cached = readAlignCache(cache);
        double[] frac = segmentFractions(rec, s, a1, a2);
        long totalBytes = local != null ? local.length() : remoteSize(url);
        if (totalBytes <= 0) return false;
        double durSec = Math.max(1, (totalBytes - SURAH_ID3[rec]) / 16000.0);
        double estStart = frac[0] * durSec, estEnd = frac[1] * durSec;
        if (cached != null) {
            double sliceFrom = Math.max(0, cached[0] - 2.0);
            File slice = fetchSlice(local, url, rec, sliceFrom, cached[1] + 1.0, gen);
            if (slice == null) return false;
            return playLocalRange(slice, cached[0] - sliceFrom - 0.25, cached[1] - sliceFrom + 0.35, gen);
        }
        double winFrom = Math.max(0, estStart - 90);
        double winTo = Math.min(durSec, estEnd + 90);
        runOnUiThread(() -> audioStatus.setText("بيجهّز الآية…"));
        File slice = fetchSlice(local, url, rec, winFrom, winTo, gen);
        if (slice == null || !audioPlaying || gen != audioGen) return false;
        runOnUiThread(() -> audioStatus.setText("بيظبط بداية الآية…"));
        double[] found = alignInSlice(slice, s, a1, a2, estStart - winFrom, estEnd - winFrom, gen);
        double startInSlice, endInSlice;
        if (found != null) {
            startInSlice = found[0]; endInSlice = found[1];
            writeAlignCache(cache, winFrom + startInSlice, winFrom + endInSlice);
        } else {
            startInSlice = estStart - winFrom; endInSlice = estEnd - winFrom;
        }
        return playLocalRange(slice, startInSlice - 0.25, endInSlice + 0.35, gen);
    }

    double[] readAlignCache(File cache) {
        try {
            if (!cache.exists()) return null;
            BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(cache), "UTF-8"));
            String line = r.readLine(); r.close();
            if (line == null) return null;
            String[] p = line.split(",");
            double a = Double.parseDouble(p[0]), b = Double.parseDouble(p[1]);
            return b > a ? new double[]{a, b} : null;
        } catch (Exception e) { return null; }
    }

    void writeAlignCache(File cache, double start, double end) {
        try {
            FileOutputStream out = new FileOutputStream(cache);
            out.write((start + "," + end).getBytes("UTF-8"));
            out.close();
        } catch (Exception e) { }
    }

    long remoteSize(String url) {
        String key = "size_" + url.hashCode();
        long saved = prefs.getLong(key, 0);
        if (saved > 0) return saved;
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(resolveUrl(url)).openConnection();
            c.setRequestMethod("HEAD");
            c.setConnectTimeout(10000); c.setReadTimeout(10000);
            c.setRequestProperty("User-Agent", "Mozilla/5.0");
            long len = c.getContentLengthLong();
            c.disconnect();
            if (len > 0) prefs.edit().putLong(key, len).apply();
            return len;
        } catch (Exception e) { return 0; }
    }

    // قص جزء من ملف محلي أو تنزيله بطلب Range، مع مؤشر تحميل واضح
    File fetchSlice(File local, String url, int rec, double fromSec, double toSec, int gen) {
        long b0 = SURAH_ID3[rec] + (long) (fromSec * 16000);
        long b1 = SURAH_ID3[rec] + (long) (toSec * 16000);
        String srcKey = local != null ? local.getName() + local.length() : String.valueOf(url);
        File slice = new File(getCacheDir(), "seg-" + rec + "-" + Math.abs(srcKey.hashCode()) + "-" + b0 + "-" + b1 + ".mp3");
        if (slice.exists() && slice.length() > 10000) return slice;
        File tmp = new File(slice.getAbsolutePath() + ".tmp");
        try {
            InputStream in;
            HttpURLConnection c = null;
            if (local != null) {
                java.io.RandomAccessFile raf = new java.io.RandomAccessFile(local, "r");
                raf.seek(Math.min(b0, Math.max(0, raf.length() - 1)));
                in = new java.io.FileInputStream(raf.getFD());
                b1 = Math.min(b1, raf.length() - 1);
            } else {
                c = (HttpURLConnection) new URL(resolveUrl(url)).openConnection();
                c.setConnectTimeout(12000); c.setReadTimeout(30000);
                c.setRequestProperty("User-Agent", "Mozilla/5.0");
                c.setRequestProperty("Range", "bytes=" + b0 + "-" + b1);
                int code = c.getResponseCode();
                if (code != 206) { c.disconnect(); return null; } // 200 يعني الخادم تجاهل Range وبعت من الأول
                in = c.getInputStream();
            }
            long want = b1 - b0 + 1;
            FileOutputStream out = new FileOutputStream(tmp);
            byte[] buf = new byte[65536];
            long got = 0; int n; long lastUi = 0;
            while (got < want && (n = in.read(buf, 0, (int) Math.min(buf.length, want - got))) > 0) {
                out.write(buf, 0, n); got += n;
                if (gen >= 0 && (!audioPlaying || gen != audioGen)) { out.close(); in.close(); if (c != null) c.disconnect(); tmp.delete(); return null; }
                long now = System.currentTimeMillis();
                if (local == null && want > 400000 && now - lastUi > 400) {
                    lastUi = now;
                    final int pct = (int) (got * 100 / want);
                    runOnUiThread(() -> audioStatus.setText("بيجهّز الآية… " + pct + "%"));
                }
            }
            out.close(); in.close(); if (c != null) c.disconnect();
            if (tmp.length() < 10000 || got < want * 0.95) { tmp.delete(); return null; }
            if (slice.exists()) slice.delete();
            return tmp.renameTo(slice) ? slice : null;
        } catch (Exception e) {
            tmp.delete();
            return null;
        }
    }

    // تشغيل ملف محلي صغير من ثانية لثانية، التقديم المحلي سريع وموثوق
    boolean playLocalRange(File f, double startSec, double endSec, int gen) {
        final Object lock = new Object();
        final boolean[] done = {false};
        final boolean[] ok = {false};
        runOnUiThread(() -> {
            try {
                if (!audioPlaying || gen != audioGen) { synchronized (lock) { done[0] = true; lock.notifyAll(); } return; }
                if (player != null) { player.release(); player = null; }
                player = new MediaPlayer();
                player.setDataSource(f.getAbsolutePath());
                player.setOnCompletionListener(mp -> { synchronized (lock) { done[0] = true; lock.notifyAll(); } });
                player.setOnErrorListener((mp, what, extra) -> { synchronized (lock) { done[0] = true; lock.notifyAll(); } return true; });
                player.prepare();
                if (startSec > 0.05) player.seekTo((int) (startSec * 1000));
                player.start();
                ok[0] = true;
            } catch (Exception e) { synchronized (lock) { done[0] = true; lock.notifyAll(); } }
        });
        synchronized (lock) {
            while (!done[0] && audioPlaying && gen == audioGen) {
                try { lock.wait(100); } catch (InterruptedException e) { return false; }
                if (ok[0] && player != null) {
                    try { if (player.getCurrentPosition() >= endSec * 1000) break; }
                    catch (Exception e) { break; }
                }
            }
        }
        try { if (player != null && gen == audioGen) { player.stop(); player.release(); player = null; } }
        catch (Exception e) { }
        return ok[0] && gen == audioGen;
    }

    // فك ملف MP3 لعينات 16k أحادية عشان نموذج التسميع
    short[] decodeTo16k(File f) {
        MediaExtractor ex = new MediaExtractor();
        MediaCodec codec = null;
        try {
            ex.setDataSource(f.getAbsolutePath());
            int track = -1; MediaFormat fmt = null;
            for (int i = 0; i < ex.getTrackCount(); i++) {
                MediaFormat mf = ex.getTrackFormat(i);
                String mime = mf.getString(MediaFormat.KEY_MIME);
                if (mime != null && mime.startsWith("audio/")) { track = i; fmt = mf; break; }
            }
            if (track < 0) return null;
            ex.selectTrack(track);
            int sr = fmt.getInteger(MediaFormat.KEY_SAMPLE_RATE);
            int ch = fmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
            codec = MediaCodec.createDecoderByType(fmt.getString(MediaFormat.KEY_MIME));
            codec.configure(fmt, null, null, 0);
            codec.start();
            java.io.ByteArrayOutputStream pcm = new java.io.ByteArrayOutputStream();
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            boolean inputDone = false, outputDone = false;
            long deadline = System.currentTimeMillis() + 60000;
            while (!outputDone && System.currentTimeMillis() < deadline) {
                if (!inputDone) {
                    int inIdx = codec.dequeueInputBuffer(10000);
                    if (inIdx >= 0) {
                        java.nio.ByteBuffer inBuf = codec.getInputBuffer(inIdx);
                        int size = ex.readSampleData(inBuf, 0);
                        if (size < 0) {
                            codec.queueInputBuffer(inIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inputDone = true;
                        } else {
                            codec.queueInputBuffer(inIdx, 0, size, ex.getSampleTime(), 0);
                            ex.advance();
                        }
                    }
                }
                int outIdx = codec.dequeueOutputBuffer(info, 10000);
                if (outIdx >= 0) {
                    java.nio.ByteBuffer outBuf = codec.getOutputBuffer(outIdx);
                    byte[] chunk = new byte[info.size];
                    outBuf.position(info.offset);
                    outBuf.get(chunk, 0, info.size);
                    pcm.write(chunk, 0, chunk.length);
                    codec.releaseOutputBuffer(outIdx, false);
                    if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) outputDone = true;
                }
            }
            byte[] raw = pcm.toByteArray();
            int frames = raw.length / 2 / Math.max(1, ch);
            short[] mono = new short[frames];
            for (int i = 0; i < frames; i++) {
                int sum = 0;
                for (int cch = 0; cch < ch; cch++) {
                    int o = (i * ch + cch) * 2;
                    sum += (short) ((raw[o] & 0xff) | (raw[o + 1] << 8));
                }
                mono[i] = (short) (sum / Math.max(1, ch));
            }
            if (sr == 16000) return mono;
            int outLen = (int) ((long) frames * 16000 / sr);
            short[] res = new short[outLen];
            for (int i = 0; i < outLen; i++) {
                double pos = (double) i * sr / 16000;
                int i0 = (int) pos, i1 = Math.min(frames - 1, i0 + 1);
                double fr = pos - i0;
                res[i] = (short) (mono[i0] * (1 - fr) + mono[i1] * fr);
            }
            return res;
        } catch (Exception e) {
            return null;
        } finally {
            try { if (codec != null) { codec.stop(); codec.release(); } } catch (Exception e) { }
            ex.release();
        }
    }

    static String foldText(String s) {
        StringBuilder b = new StringBuilder();
        for (String w : s.split("\\s+")) b.append(fold(norm(w)));
        return b.toString();
    }

    static int longestCommon(String a, String b) {
        int best = 0;
        int[][] dp = new int[2][b.length() + 1];
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                dp[i % 2][j] = a.charAt(i - 1) == b.charAt(j - 1) ? dp[(i - 1) % 2][j - 1] + 1 : 0;
                if (dp[i % 2][j] > best) best = dp[i % 2][j];
            }
        }
        return best;
    }

    // البحث عن بداية الآية ونهايتها جوه النافذة بنوافذ سماع قصيرة من النموذج،
    // بادئين من أقرب نافذة للتقدير وطالعين لبره، ووقوف عند تطابق قوي
    double[] alignInSlice(File slice, int s, int a1, int a2, double estStart, double estEnd, int gen) {
        try {
            short[] pcm = decodeTo16k(slice);
            if (pcm == null || pcm.length < 16000 * 5) return null;
            loadCtcIfNeeded();
            String opening = foldText(ayahs.get(s - 1).get(a1 - 1));
            if (opening.length() > 24) opening = opening.substring(0, 24);
            String closing = foldText(ayahs.get(s - 1).get(a2 - 1));
            if (closing.length() > 24) closing = closing.substring(closing.length() - 24);
            double dur = pcm.length / 16000.0;
            int winLen = 12, step = 6;
            java.util.List<Integer> starts = new java.util.ArrayList<>();
            for (int t = 0; t + 4 < dur; t += step) starts.add(t);
            starts.sort((x, y) -> Double.compare(Math.abs(x + winLen / 2.0 - estStart),
                    Math.abs(y + winLen / 2.0 - estStart)));
            java.util.Map<Integer, String> transcripts = new java.util.HashMap<>();
            int bestStartWin = -1, bestStartScore = 0;
            for (int t : starts) {
                if (gen >= 0 && (!audioPlaying || gen != audioGen)) return null;
                int from = t * 16000;
                int count = Math.min(pcm.length - from, winLen * 16000);
                String txt = foldText(ctc.transcribe(java.util.Arrays.copyOfRange(pcm, from, from + count), count));
                transcripts.put(t, txt);
                int score = longestCommon(opening, txt);
                if (score > bestStartScore) { bestStartScore = score; bestStartWin = t; }
                if (bestStartScore >= Math.min(14, opening.length())) break;
            }
            if (bestStartWin < 0 || bestStartScore < 8) return null;
            // تظبيط البداية بتوقيت الكلمات جوه أحسن نافذة
            double startAt = bestStartWin;
            int from = bestStartWin * 16000;
            int count = Math.min(pcm.length - from, winLen * 16000);
            java.util.List<String[]> timed = ctc.transcribeTimed(
                    java.util.Arrays.copyOfRange(pcm, from, from + count), count);
            StringBuilder joined = new StringBuilder();
            java.util.List<Double> wordTimes = new java.util.ArrayList<>();
            java.util.List<Integer> wordPos = new java.util.ArrayList<>();
            for (String[] wt : timed) {
                wordPos.add(joined.length());
                wordTimes.add(Double.parseDouble(wt[0]));
                joined.append(fold(norm(wt[2])));
            }
            String j = joined.toString();
            int matchPos = -1, matchLen = 0;
            for (int i = 0; i < opening.length(); i++) {
                for (int len = Math.min(opening.length() - i, 16); len >= 6; len--) {
                    int p = j.indexOf(opening.substring(i, i + len));
                    if (p >= 0 && len > matchLen) { matchLen = len; matchPos = p; }
                }
            }
            if (matchPos >= 0) {
                for (int i = 0; i < wordPos.size(); i++) {
                    if (wordPos.get(i) <= matchPos) startAt = bestStartWin + wordTimes.get(i);
                    else break;
                }
            }
            // النهاية: آخر نافذة فيها ختام الآية، وإلا مدة الآية التقديرية من البداية الحقيقية
            double endAt = startAt + Math.max(2, estEnd - estStart) + 1.5;
            int bestEndWin = -1, bestEndScore = 0;
            for (java.util.Map.Entry<Integer, String> e : transcripts.entrySet()) {
                if (e.getKey() < bestStartWin) continue;
                int score = longestCommon(closing, e.getValue());
                if (score > bestEndScore) { bestEndScore = score; bestEndWin = e.getKey(); }
            }
            if (bestEndWin >= 0 && bestEndScore >= 8)
                endAt = Math.max(endAt, bestEndWin + winLen * 0.75);
            return new double[]{Math.max(0, startAt), Math.min(dur, endAt)};
        } catch (Exception e) {
            return null;
        }
    }

    // نسبة بداية ونهاية الآيات من مدة ملف السورة
    double[] segmentFractions(int rec, int s, int a1, int a2) {
        if (TIMING_READ[rec] > 0) {
            java.util.Map<Integer, long[]> timing = fetchTiming(rec, s);
            if (timing != null && timing.containsKey(a1) && timing.containsKey(a2)) {
                long total = 0;
                for (long[] v : timing.values()) total = Math.max(total, v[1]);
                if (total > 0) return new double[]{
                        (double) timing.get(a1)[0] / total,
                        (double) timing.get(a2)[1] / total};
            }
        }
        // تقدير متناسب: وزن الآية حروفها المنطوقة + وقفة قصيرة بعدها، والبسملة في أول الملف
        double totalW = 0, startW = 0, endW = 0;
        if (s != 1 && s != 9) { totalW += 27; startW += 27; endW += 27; }
        for (int a = 1; a <= ayahs.get(s - 1).size(); a++) {
            double w = norm(ayahs.get(s - 1).get(a - 1)).length() + 8;
            if (a < a1) { startW += w; endW += w; }
            else if (a <= a2) endW += w;
            totalW += w;
        }
        return new double[]{totalW > 0 ? startW / totalW : 0, totalW > 0 ? endW / totalW : 1};
    }

    // توقيتات الآيات من mp3quran، بتتحفظ على التليفون بعد أول مرة فتشتغل بعدها بدون نت
    java.util.Map<Integer, long[]> fetchTiming(int rec, int s) {
        File cache = new File(reciterDir(rec), String.format(Locale.US, "timing-%03d.txt", s));
        try {
            if (cache.exists() && cache.length() > 10) {
                java.util.Map<Integer, long[]> m = new java.util.HashMap<>();
                BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(cache), "UTF-8"));
                String line;
                while ((line = r.readLine()) != null) {
                    String[] p = line.split(",");
                    if (p.length == 3) m.put(Integer.parseInt(p[0]),
                            new long[]{Long.parseLong(p[1]), Long.parseLong(p[2])});
                }
                r.close();
                if (!m.isEmpty()) return m;
            }
        } catch (Exception e) { }
        try {
            URL url = new URL("https://www.mp3quran.net/api/v3/ayat_timing?surah=" + s + "&read=" + TIMING_READ[rec]);
            HttpURLConnection c = (HttpURLConnection) url.openConnection();
            c.setConnectTimeout(15000); c.setReadTimeout(20000);
            c.setRequestProperty("User-Agent", "Mozilla/5.0");
            if (c.getResponseCode() != 200) { c.disconnect(); return null; }
            BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String line;
            while ((line = r.readLine()) != null) sb.append(line);
            r.close(); c.disconnect();
            JSONArray arr = new JSONArray(sb.toString());
            java.util.Map<Integer, long[]> m = new java.util.HashMap<>();
            StringBuilder save = new StringBuilder();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                int ayah = o.optInt("ayah", -1);
                long st = o.optLong("start_time", -1), en = o.optLong("end_time", -1);
                if (ayah >= 0 && st >= 0 && en > st) {
                    m.put(ayah, new long[]{st, en});
                    save.append(ayah).append(',').append(st).append(',').append(en).append('\n');
                }
            }
            if (m.isEmpty()) return null;
            try {
                FileOutputStream out = new FileOutputStream(cache);
                out.write(save.toString().getBytes("UTF-8")); out.close();
            } catch (Exception e) { }
            return m;
        } catch (Exception e) { return null; }
    }

    boolean downloadUrl(String urlStr, File dest) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(urlStr).openConnection();
            c.setConnectTimeout(20000); c.setReadTimeout(60000);
            c.setInstanceFollowRedirects(true);
            if (c.getResponseCode() != 200) { c.disconnect(); return false; }
            InputStream in = c.getInputStream();
            File tmp = new File(dest.getAbsolutePath() + ".tmp");
            FileOutputStream out = new FileOutputStream(tmp);
            byte[] buf = new byte[65536]; int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            out.close(); in.close(); c.disconnect();
            if (tmp.length() < 10000) { tmp.delete(); return false; }
            if (dest.exists()) dest.delete();
            return tmp.renameTo(dest);
        } catch (Exception e) { return false; }
    }

    synchronized List<List<String>> loadTafsir() {
        if (tafsir != null) return tafsir;
        List<List<String>> t = new ArrayList<>();
        for (int i = 0; i < 114; i++) t.add(new ArrayList<>());
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(openData("tafsir.txt"), "UTF-8"));
            String line;
            while ((line = r.readLine()) != null) {
                String[] p = line.split("\\|", 3);
                if (p.length == 3) {
                    int s = Integer.parseInt(p[0]);
                    if (s >= 1 && s <= 114) t.get(s - 1).add(p[2]);
                }
            }
            r.close();
        } catch (Exception e) { }
        tafsir = t;
        return t;
    }

    String tafsirText(int s, int a) {
        List<List<String>> t = loadTafsir();
        if (s >= 1 && s <= 114 && a >= 1 && a <= t.get(s - 1).size()) return t.get(s - 1).get(a - 1);
        return "";
    }

    void showTafsir(int s, int a) {
        String txt = tafsirText(s, a);
        if (txt.isEmpty()) txt = "التفسير مش متاح للآية دي.";
        new AlertDialog.Builder(this)
                .setTitle("تفسير سورة " + SURAHS[s - 1] + " - آية " + a)
                .setMessage(ayahs.get(s - 1).get(a - 1) + "\n\n" + txt + "\n\n— التفسير الميسر")
                .setPositiveButton("تمام", null)
                .setNeutralButton("اسمع التفسير", (d, w) -> speakTafsir(s, a))
                .show();
    }

    void speakTafsir(int s, int a) {
        String txt = tafsirText(s, a);
        if (txt.isEmpty()) { Toast.makeText(this, "التفسير مش متاح للآية دي", Toast.LENGTH_SHORT).show(); return; }
        audioStatus.setText("بيقرأ تفسير سورة " + SURAHS[s - 1] + " آية " + a + " بصوت الجهاز");
        if (tts == null) {
            tts = new TextToSpeech(this, status -> {
                if (status == TextToSpeech.SUCCESS) {
                    int r = tts.setLanguage(new Locale("ar"));
                    ttsReady = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED;
                    if (ttsReady) tts.speak(txt, TextToSpeech.QUEUE_FLUSH, null, "tafsir");
                    else runOnUiThread(() -> audioStatus.setText("صوت عربي مش متثبت على الجهاز - اقرأ التفسير من الشاشة"));
                }
            });
        } else if (ttsReady) tts.speak(txt, TextToSpeech.QUEUE_FLUSH, null, "tafsir");
    }

    void stopTts() { try { if (tts != null) tts.stop(); } catch (Exception e) { } }

    // صوت المنشاوي كاملًا أكبر من جيجا، فكل آية تنزل مرة واحدة وتتحفظ وتشتغل بعدها بدون نت
    void playQueue(final List<int[]> q) {
        stopAudio(); stopTts();
        final int gen = ++audioGen;
        audioPlaying = true; refreshAudioBar();
        new Thread(() -> {
            final int rec = reciter();
            File dir = new File(getFilesDir(), RECITER_CACHE[rec]);
            if (!dir.exists()) dir.mkdirs();
            for (int i = 0; i < q.size(); i++) {
                if (!audioPlaying || gen != audioGen) return;
                final int s = q.get(i)[0], a = q.get(i)[1];
                File f = new File(dir, String.format(Locale.US, "%03d%03d.mp3", s, a));
                final int idx = i + 1, tot = q.size();
                runOnUiThread(() -> audioStatus.setText(RECITERS[rec] + " - سورة " + SURAHS[s - 1] + " آية " + a + (tot > 1 ? "  (" + idx + "/" + tot + ")" : "")));
                if (f.exists() && f.length() >= 1000) {
                    if (!playFile(f, gen)) return;
                } else {
                    // يسمع على طول بالنت من غير ما ينزّل الأول، والتنزيل اختيار لوحده
                    String url = String.format(Locale.US, "https://everyayah.com/data/" + RECITER_DIRS[rec] + "/%03d%03d.mp3", s, a);
                    if (!playUrl(url, gen)) {
                        if (audioPlaying && gen == audioGen)
                            runOnUiThread(() -> audioStatus.setText("ما عرفش يشغّل الصوت - اتأكد من النت وجرّب تاني، أو نزّل السورة من قسم القرّاء"));
                        audioPlaying = false; return;
                    }
                }
            }
            audioPlaying = false;
            runOnUiThread(() -> { refreshAudioBar(); audioStatus.setText("خلصت التلاوة"); });
        }).start();
    }

    boolean downloadAyah(int rec, int s, int a, File dest) {
        try {
            URL url = new URL(String.format(Locale.US, "https://everyayah.com/data/" + RECITER_DIRS[rec] + "/%03d%03d.mp3", s, a));
            HttpURLConnection c = (HttpURLConnection) url.openConnection();
            c.setConnectTimeout(15000); c.setReadTimeout(30000);
            if (c.getResponseCode() != 200) { c.disconnect(); return false; }
            InputStream in = c.getInputStream();
            File tmp = new File(dest.getAbsolutePath() + ".tmp");
            FileOutputStream out = new FileOutputStream(tmp);
            byte[] buf = new byte[65536]; int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            out.close(); in.close(); c.disconnect();
            if (tmp.length() < 1000) { tmp.delete(); return false; }
            if (dest.exists()) dest.delete();
            return tmp.renameTo(dest);
        } catch (Exception e) { return false; }
    }

    boolean playFile(File f, int gen) {
        final Object lock = new Object();
        final boolean[] done = {false};
        runOnUiThread(() -> {
            try {
                if (player != null) { player.release(); player = null; }
                player = new MediaPlayer();
                player.setDataSource(f.getAbsolutePath());
                player.setOnCompletionListener(mp -> { synchronized (lock) { done[0] = true; lock.notifyAll(); } });
                player.setOnErrorListener((mp, what, extra) -> { synchronized (lock) { done[0] = true; lock.notifyAll(); } return true; });
                player.prepare(); player.start();
            } catch (Exception e) { synchronized (lock) { done[0] = true; lock.notifyAll(); } }
        });
        synchronized (lock) {
            while (!done[0] && audioPlaying && gen == audioGen) {
                try { lock.wait(400); } catch (InterruptedException e) { return false; }
            }
        }
        return audioPlaying && gen == audioGen;
    }

    void stopAudio() {
        audioPlaying = false; audioGen++; refreshAudioBar();
        try { if (player != null) { player.stop(); player.release(); player = null; } } catch (Exception e) { }
    }

    // ===== القرّاء والتنزيلات =====
    // حجم تقريبي للسورة بصوت قارئ: كلمات السورة / سرعة قراءته × 128kbps
    long estSurahBytes(int rec, int s) {
        int words = 0;
        for (String t : ayahs.get(s - 1)) words += t.split("\\s+").length;
        double minutes = (double) words / RECITER_WPM[rec];
        return (long) (minutes * 60 * 16000 * RECITER_RATE[rec]);
    }
    static String fmtSize(long bytes) {
        if (bytes < 1024 * 1024) return Math.max(1, Math.round(bytes / 1024.0)) + " كيلوبايت";
        if (bytes < 1024L * 1024 * 1024) return String.format(Locale.US, "%.1f", bytes / 1048576.0) + " ميجا";
        return String.format(Locale.US, "%.2f", bytes / 1073741824.0) + " جيجا";
    }
    File reciterDir(int rec) {
        File d = new File(getFilesDir(), RECITER_CACHE[rec]);
        if (!d.exists()) d.mkdirs();
        return d;
    }
    File ayahFile(int rec, int s, int a) {
        return new File(reciterDir(rec), String.format(Locale.US, "%03d%03d.mp3", s, a));
    }
    File surahFile(int rec, int s) {
        return new File(reciterDir(rec), String.format(Locale.US, "%03d." + SURAH_EXTS[rec], s));
    }
    // كام آية محفوظة من السورة دي بصوت القارئ ده
    int savedAyahCount(int rec, int s) {
        if (surahOnly(rec)) {
            File f = surahFile(rec, s);
            return (f.exists() && f.length() > 10000) ? ayahs.get(s - 1).size() : 0;
        }
        int c = 0;
        for (int a = 1; a <= ayahs.get(s - 1).size(); a++) {
            File f = ayahFile(rec, s, a);
            if (f.exists() && f.length() > 1000) c++;
        }
        return c;
    }
    boolean surahComplete(int rec, int s) { return savedAyahCount(rec, s) >= ayahs.get(s - 1).size(); }
    long savedSurahBytes(int rec, int s) {
        if (surahOnly(rec)) {
            File f = surahFile(rec, s);
            return f.exists() ? f.length() : 0;
        }
        long total = 0;
        for (int a = 1; a <= ayahs.get(s - 1).size(); a++) {
            File f = ayahFile(rec, s, a);
            if (f.exists()) total += f.length();
        }
        return total;
    }
    long savedReciterBytes(int rec) {
        long total = 0;
        File[] fs = reciterDir(rec).listFiles();
        if (fs != null) for (File f : fs) if (f.getName().endsWith(".mp3") || f.getName().endsWith(".ogg")) total += f.length();
        return total;
    }

    void buildReciters() {
        recitersPanel.addView(topBar("القرّاء"));
        dlRecBtns = new Button[RECITERS.length];
        for (int r = 0; r < 4; r++) {
            LinearLayout rowL = row();
            for (int c = 0; c < 2; c++) {
                final int ri = r * 2 + c;
                dlRecBtns[ri] = btn(RECITERS[ri].replace("الشيخ ", ""), CARD, TEXT);
                dlRecBtns[ri].setTextSize(14); weight(dlRecBtns[ri], 1f);
                dlRecBtns[ri].setOnClickListener(v -> {
                    dlReciter = ri;
                    prefs.edit().putInt("reciter", ri).apply();
                    refreshReciters();
                });
                rowL.addView(dlRecBtns[ri]);
            }
            recitersPanel.addView(rowL);
        }
        dlStatus = tv("", 14, GOLD, true);
        dlStatus.setBackground(round(GOLD_TINT, HAIR, 16));
        dlStatus.setPadding(dp(14), dp(10), dp(14), dp(10));
        LinearLayout.LayoutParams dslp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        dslp.setMargins(dp(2), dp(10), dp(2), dp(6));
        dlStatus.setLayoutParams(dslp);
        recitersPanel.addView(dlStatus);
        dlProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        dlProgress.setMax(100); dlProgress.setProgress(0);
        dlProgress.setVisibility(View.GONE);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(14));
        plp.setMargins(dp(4), dp(4), dp(4), dp(4));
        dlProgress.setLayoutParams(plp);
        recitersPanel.addView(dlProgress);
        dlCancelBtn = btn("إلغاء التنزيل", CARD, RED);
        dlCancelBtn.setVisibility(View.GONE);
        dlCancelBtn.setOnClickListener(v -> { dlCancel = true; dlStatus.setText("بيوقف التنزيل… اللي نزل محفوظ وتقدر تكمل بعدين"); });
        recitersPanel.addView(dlCancelBtn);
        ScrollView sc = new ScrollView(this);
        sc.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        reciterList = col();
        sc.addView(reciterList);
        recitersPanel.addView(sc);
    }

    void refreshReciters() {
        if (reciterList == null) return;
        for (int i = 0; i < RECITERS.length; i++) {
            dlRecBtns[i].setBackground(round(i == dlReciter ? GOLD : CARD, i == dlReciter ? 0 : HAIR, 16));
            dlRecBtns[i].setTextColor(i == dlReciter ? DARK : TEXT);
        }
        final int rec = dlReciter;
        if (!dlRunning) dlStatus.setText(RECITERS[rec]
                + "   -   محفوظ عنده: " + fmtSize(savedReciterBytes(rec)));
        reciterList.removeAllViews();
        for (int i = 0; i < 114; i++) {
            final int s = i + 1;
            int total = ayahs.get(i).size();
            int saved = savedAyahCount(rec, s);
            String sub;
            if (saved >= total) sub = "محفوظة بدون نت - " + fmtSize(savedSurahBytes(rec, s));
            else if (saved > 0) sub = "ناقصة: " + saved + " من " + total + " آية - دوس تكمل";
            else sub = total + " آية - حوالي " + fmtSize(estSurahBytes(rec, s));
            LinearLayout r = listRow(s + " - سورة " + SURAHS[i], sub);
            if (saved >= total) r.setBackground(round(0xFFEAF3E6, 0xFF9DBE9F, 20));
            r.setOnClickListener(v -> onReciterSurahTap(rec, s));
            reciterList.addView(r);
        }
    }

    void onReciterSurahTap(final int rec, final int s) {
        if (dlRunning) { Toast.makeText(this, "في تنزيل شغال - استنى يخلص أو الغيه", Toast.LENGTH_SHORT).show(); return; }
        if (surahComplete(rec, s)) {
            new AlertDialog.Builder(this)
                    .setTitle("سورة " + SURAHS[s - 1] + " - " + RECITERS[rec])
                    .setMessage("السورة محفوظة عندك وتشتغل بدون نت.")
                    .setPositiveButton("اسمعها", (d, w) -> listenDownloaded(rec, s))
                    .setNeutralButton("امسحها", (d, w) -> confirmDeleteSurah(rec, s))
                    .setNegativeButton("إغلاق", null)
                    .show();
            return;
        }
        int total = ayahs.get(s - 1).size();
        int saved = savedAyahCount(rec, s);
        String msg = "هتنزّل سورة " + SURAHS[s - 1] + " بصوت " + RECITERS[rec]
                + "، الحجم التقريبي " + fmtSize(estSurahBytes(rec, s)) + "."
                + (saved > 0 ? " عندك منها " + saved + " من " + total + " آية، والتنزيل هيكمل الناقص بس." : "")
                + (surahOnly(rec) ? " القارئ ده سور كاملة بس، والسور الطويلة ملفاتها كبيرة (البقرة أكتر من ١٠٠ ميجا)." : "")
                + " بعد التنزيل السورة تشتغل بدون نت، وهتلاقيها في قسم التنزيلات.";
        new AlertDialog.Builder(this)
                .setTitle("تنزيل سورة " + SURAHS[s - 1])
                .setMessage(msg)
                .setPositiveButton("نزّل", (d, w) -> downloadSurah(rec, s))
                .setNegativeButton("إلغاء", null)
                .show();
    }

    // تنزيل سورة كاملة دفعة واحدة، بيعدّي اللي محفوظ وبيكمل الناقص
    void downloadSurah(final int rec, final int s) {
        dlRunning = true; dlCancel = false;
        dlProgress.setVisibility(View.VISIBLE); dlProgress.setProgress(0);
        dlCancelBtn.setVisibility(View.VISIBLE);
        dlStatus.setText("بينزّل سورة " + SURAHS[s - 1] + " بصوت " + RECITERS[rec] + "…");
        new Thread(() -> {
            boolean ok;
            if (surahOnly(rec)) {
                ok = downloadUrlProgress(SURAH_BASES[rec] + String.format(Locale.US, "%03d." + SURAH_EXTS[rec], s),
                        surahFile(rec, s), (done, totalB) -> {
                            int pct = totalB > 0 ? (int) (done * 100 / totalB) : 0;
                            runOnUiThread(() -> {
                                dlProgress.setProgress(pct);
                                dlStatus.setText("بينزّل سورة " + SURAHS[s - 1] + "… " + fmtSize(done)
                                        + (totalB > 0 ? " من " + fmtSize(totalB) : "") + " (" + pct + "%)");
                            });
                        });
            } else {
                final int total = ayahs.get(s - 1).size();
                final java.util.concurrent.atomic.AtomicInteger doneCount =
                        new java.util.concurrent.atomic.AtomicInteger(savedAyahCount(rec, s));
                final java.util.concurrent.atomic.AtomicBoolean failed =
                        new java.util.concurrent.atomic.AtomicBoolean(false);
                ExecutorService pool = Executors.newFixedThreadPool(4);
                for (int a = 1; a <= total; a++) {
                    final int aa = a;
                    File f = ayahFile(rec, s, aa);
                    if (f.exists() && f.length() > 1000) continue;
                    pool.submit(() -> {
                        if (dlCancel) return;
                        if (!downloadAyah(rec, s, aa, f)) { failed.set(true); return; }
                        int d = doneCount.incrementAndGet();
                        runOnUiThread(() -> {
                            dlProgress.setProgress(d * 100 / total);
                            dlStatus.setText("بينزّل سورة " + SURAHS[s - 1] + "… آية " + d + " من " + total);
                        });
                    });
                }
                pool.shutdown();
                try { pool.awaitTermination(2, java.util.concurrent.TimeUnit.HOURS); }
                catch (InterruptedException e) { }
                ok = !failed.get() && surahComplete(rec, s);
            }
            final boolean fok = ok;
            runOnUiThread(() -> {
                dlRunning = false;
                dlProgress.setVisibility(View.GONE);
                dlCancelBtn.setVisibility(View.GONE);
                if (fok) dlStatus.setText("خلصت! سورة " + SURAHS[s - 1] + " بصوت " + RECITERS[rec]
                        + " بقت عندك بدون نت - هتلاقيها في التنزيلات");
                else if (dlCancel) dlStatus.setText("وقفنا التنزيل - اللي نزل محفوظ، دوس على السورة تاني تكمل الناقص");
                else dlStatus.setText("التنزيل ما كملش - اتأكد من النت ودوس على السورة تاني، هيكمل الناقص بس");
                refreshReciters();
            });
        }).start();
    }

    interface ProgressCb { void onProgress(long done, long total); }
    boolean downloadUrlProgress(String urlStr, File dest, ProgressCb cb) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(urlStr).openConnection();
            c.setConnectTimeout(20000); c.setReadTimeout(60000);
            c.setInstanceFollowRedirects(true);
            if (c.getResponseCode() != 200) { c.disconnect(); return false; }
            long totalB = c.getContentLengthLong();
            InputStream in = c.getInputStream();
            File tmp = new File(dest.getAbsolutePath() + ".tmp");
            FileOutputStream out = new FileOutputStream(tmp);
            byte[] buf = new byte[65536]; int n; long done = 0;
            while ((n = in.read(buf)) > 0) {
                if (dlCancel) { out.close(); in.close(); c.disconnect(); tmp.delete(); return false; }
                out.write(buf, 0, n); done += n;
                if (cb != null) cb.onProgress(done, totalB);
            }
            out.close(); in.close(); c.disconnect();
            if (tmp.length() < 10000) { tmp.delete(); return false; }
            if (dest.exists()) dest.delete();
            return tmp.renameTo(dest);
        } catch (Exception e) { return false; }
    }

    void listenDownloaded(final int rec, final int s) {
        prefs.edit().putInt("reciter", rec).apply();
        goToPage(ayahPage.get(s - 1).get(0), s, 1);
        if (surahOnly(rec)) playSurahFileNow(rec, s, surahFile(rec, s));
        else {
            List<int[]> q = new ArrayList<>();
            for (int a = 1; a <= ayahs.get(s - 1).size(); a++) q.add(new int[]{s, a});
            playQueue(q);
        }
    }

    void confirmDeleteSurah(final int rec, final int s) {
        new AlertDialog.Builder(this)
                .setTitle("مسح سورة " + SURAHS[s - 1])
                .setMessage("هتمسح سورة " + SURAHS[s - 1] + " بصوت " + RECITERS[rec]
                        + " من عندك (" + fmtSize(savedSurahBytes(rec, s)) + ")، ولو عايزها تاني هتنزل بالنت.")
                .setPositiveButton("امسح", (d, w) -> {
                    deleteSurahFiles(rec, s);
                    Toast.makeText(this, "اتمسحت سورة " + SURAHS[s - 1], Toast.LENGTH_SHORT).show();
                    refreshReciters(); refreshDownloads();
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }
    void deleteSurahFiles(int rec, int s) {
        if (surahOnly(rec)) { surahFile(rec, s).delete(); return; }
        for (int a = 1; a <= ayahs.get(s - 1).size(); a++) ayahFile(rec, s, a).delete();
    }

    // ترتيب عرض القرّاء في التنزيلات
    static final int[] DL_ORDER = {0, 1, 2, 4, 6, 7, 5, 3};

    void buildDownloads() {
        downloadsPanel.addView(topBar("التنزيلات"));
        ScrollView sc = new ScrollView(this);
        sc.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        downloadsList = col();
        sc.addView(downloadsList);
        downloadsPanel.addView(sc);
    }

    void refreshDownloads() {
        if (downloadsList == null) return;
        downloadsList.removeAllViews();
        if (dlOpenReciter < 0) {
            // قائمة القرّاء التمانية كلهم تحت بعض، والدوس على قارئ يفتح تنزيلاته هو بس
            for (int rec : DL_ORDER) {
                final int r = rec;
                int complete = 0;
                for (int ss = 1; ss <= 114; ss++) if (surahComplete(rec, ss)) complete++;
                long bytes = savedReciterBytes(rec);
                LinearLayout card = listRow(RECITERS[rec], complete == 0
                        ? (bytes > 0 ? "مفيش سور كاملة لسه - عندك آيات متفرقة " + fmtSize(bytes) : "مفيش سور محفوظة لسه")
                        : complete + " سورة محفوظة - " + fmtSize(bytes));
                card.setOnClickListener(v -> { dlOpenReciter = r; refreshDownloads(); });
                downloadsList.addView(card);
            }
            return;
        }
        // تنزيلات القارئ المفتوح بس
        final int rec = dlOpenReciter;
        Button backBtn = btn("كل القرّاء", CARD, GOLD_L);
        backBtn.setTextSize(14);
        backBtn.setOnClickListener(v -> { dlOpenReciter = -1; refreshDownloads(); });
        downloadsList.addView(backBtn);
        List<Integer> complete = new ArrayList<>();
        for (int ss = 1; ss <= 114; ss++) if (surahComplete(rec, ss)) complete.add(ss);
        LinearLayout head = col();
        head.setBackground(round(PANEL, HAIR, 22));
        head.setElevation(dp(3));
        head.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        hlp.setMargins(dp(2), dp(10), dp(2), dp(4));
        head.setLayoutParams(hlp);
        TextView ht = tv(RECITERS[rec], 20, TEXT, true);
        fitLine(ht, 14, 20);
        ht.setGravity(Gravity.START);
        head.addView(ht);
        TextView hs = tv(complete.isEmpty()
                ? "مفيش سور محفوظة لسه" + (savedReciterBytes(rec) > 0
                    ? " - عندك آيات متفرقة " + fmtSize(savedReciterBytes(rec)) : "")
                : complete.size() + " سورة محفوظة - " + fmtSize(savedReciterBytes(rec)),
                13, MUTED, false);
        hs.setGravity(Gravity.START);
        head.addView(hs);
        if (savedReciterBytes(rec) > 0) {
            Button delAll = btn("امسح تنزيلات القارئ ده كلها", CARD, RED);
            delAll.setTextSize(13);
            delAll.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("مسح تنزيلات " + RECITERS[rec])
                    .setMessage("هتمسح كل اللي محفوظ بصوت " + RECITERS[rec] + " ("
                            + fmtSize(savedReciterBytes(rec)) + ")، ولو عايزه تاني هينزل بالنت.")
                    .setPositiveButton("امسح الكل", (d, w) -> {
                        File[] fs = reciterDir(rec).listFiles();
                        if (fs != null) for (File f : fs) f.delete();
                        Toast.makeText(this, "اتمسحت تنزيلات " + RECITERS[rec], Toast.LENGTH_SHORT).show();
                        refreshDownloads(); refreshReciters();
                    })
                    .setNegativeButton("إلغاء", null)
                    .show());
            head.addView(delAll);
        }
        downloadsList.addView(head);
        for (int ss : complete) {
            final int s2 = ss;
            LinearLayout rowL = row();
            rowL.setGravity(Gravity.CENTER_VERTICAL);
            rowL.setBackground(round(PANEL, HAIR, 20));
            rowL.setPadding(dp(12), dp(8), dp(12), dp(8));
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rlp.setMargins(dp(2), dp(3), dp(2), dp(3));
            rowL.setLayoutParams(rlp);
            LinearLayout texts = col();
            texts.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            TextView mt = tv(ss + " - سورة " + SURAHS[ss - 1], 17, TEXT, true);
            fitLine(mt, 12, 17);
            mt.setGravity(Gravity.START);
            TextView st = tv(fmtSize(savedSurahBytes(rec, ss)) + " - بدون نت", 12, MUTED, false);
            st.setGravity(Gravity.START);
            texts.addView(mt); texts.addView(st);
            Button listen = btn("اسمع", GOLD, DARK);
            listen.setTextSize(14);
            listen.setPadding(dp(4), dp(10), dp(4), dp(10));
            listen.setLayoutParams(new LinearLayout.LayoutParams(dp(72), LinearLayout.LayoutParams.WRAP_CONTENT));
            listen.setOnClickListener(v -> listenDownloaded(rec, s2));
            Button del = btn("مسح", CARD, RED);
            del.setTextSize(14);
            del.setPadding(dp(4), dp(10), dp(4), dp(10));
            del.setLayoutParams(new LinearLayout.LayoutParams(dp(60), LinearLayout.LayoutParams.WRAP_CONTENT));
            del.setOnClickListener(v -> confirmDeleteSurah(rec, s2));
            rowL.addView(texts); rowL.addView(listen); rowL.addView(del);
            downloadsList.addView(rowL);
        }
        // مقاطع الآيات والصفحات المنزلة من اختيارات الآية
        File[] segFiles = reciterDir(rec).listFiles((d, n) -> n.startsWith("seg-") && n.endsWith(".mp3"));
        if (segFiles != null) {
            java.util.Arrays.sort(segFiles, (x, y) -> x.getName().compareTo(y.getName()));
            for (File sf : segFiles) {
                final File segFile = sf;
                String[] parts = sf.getName().replace(".mp3", "").split("-");
                String label = sf.getName();
                try {
                    int ss = Integer.parseInt(parts[1]), aa1 = Integer.parseInt(parts[2]), aa2 = Integer.parseInt(parts[3]);
                    label = "سورة " + SURAHS[ss - 1] + (aa1 == aa2 ? " - آية " + aa1 : " - الآيات " + aa1 + " إلى " + aa2);
                } catch (Exception e) { }
                LinearLayout rowL = row();
                rowL.setGravity(Gravity.CENTER_VERTICAL);
                rowL.setBackground(round(PANEL, HAIR, 20));
                rowL.setPadding(dp(12), dp(8), dp(12), dp(8));
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                rlp.setMargins(dp(2), dp(3), dp(2), dp(3));
                rowL.setLayoutParams(rlp);
                LinearLayout texts = col();
                texts.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                TextView mt = tv(label, 17, TEXT, true);
                fitLine(mt, 12, 17);
                mt.setGravity(Gravity.START);
                TextView st = tv(fmtSize(sf.length()) + " - بدون نت", 12, MUTED, false);
                st.setGravity(Gravity.START);
                texts.addView(mt); texts.addView(st);
                Button listen = btn("اسمع", GOLD, DARK);
                listen.setTextSize(14);
                listen.setPadding(dp(4), dp(10), dp(4), dp(10));
                listen.setLayoutParams(new LinearLayout.LayoutParams(dp(72), LinearLayout.LayoutParams.WRAP_CONTENT));
                listen.setOnClickListener(v -> {
                    stopAudio(); stopTts();
                    final int gen = ++audioGen; audioPlaying = true; refreshAudioBar();
                    new Thread(() -> {
                        playLocalRange(segFile, 0, 1e9, gen);
                        if (gen == audioGen) {
                            audioPlaying = false;
                            runOnUiThread(() -> { refreshAudioBar(); audioStatus.setText("خلصت التلاوة"); });
                        }
                    }).start();
                });
                Button del = btn("مسح", CARD, RED);
                del.setTextSize(14);
                del.setPadding(dp(4), dp(10), dp(4), dp(10));
                del.setLayoutParams(new LinearLayout.LayoutParams(dp(60), LinearLayout.LayoutParams.WRAP_CONTENT));
                del.setOnClickListener(v -> { segFile.delete(); refreshDownloads(); refreshReciters(); });
                rowL.addView(texts); rowL.addView(listen); rowL.addView(del);
                downloadsList.addView(rowL);
            }
        }
        if (complete.isEmpty() && (segFiles == null || segFiles.length == 0)) {
            TextView empty = tv("لسه ما نزّلتش سور بصوت القارئ ده - روح لقسم القرّاء واختار سورة تنزّلها، وبعدها هتلاقيها هنا وتشتغل بدون نت",
                    15, MUTED, false);
            empty.setPadding(dp(10), dp(16), dp(10), dp(16));
            empty.setLineSpacing(dp(4), 1.5f);
            downloadsList.addView(empty);
        }
    }

    // ===== الفهرس =====
    void buildIndex() {
        indexPanel.addView(topBar("الفهرس"));
        LinearLayout tabs = row();
        tabs.setBackground(round(CARD2, HAIR, 20));
        tabs.setPadding(dp(4), dp(4), dp(4), dp(4));
        Button tSurah = btn("السور", GOLD, DARK); weight(tSurah, 1f);
        Button tJuz = btn("الأجزاء", CARD, TEXT); weight(tJuz, 1f);
        Button tPage = btn("الصفحات", CARD, TEXT); weight(tPage, 1f);
        tabs.addView(tSurah); tabs.addView(tJuz); tabs.addView(tPage);
        indexPanel.addView(tabs);
        ScrollView sc = new ScrollView(this);
        sc.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        LinearLayout list = col();
        sc.addView(list);
        indexPanel.addView(sc);
        Button[] tbs = {tSurah, tJuz, tPage};
        for (int i = 0; i < 3; i++) {
            final int ti = i;
            tbs[i].setOnClickListener(v -> {
                for (int j = 0; j < 3; j++) {
                    tbs[j].setBackground(round(j == ti ? GOLD : 0x00000000, 0, 16));
                    tbs[j].setTextColor(j == ti ? DARK : MUTED);
                }
                fillIndex(list, ti); sc.scrollTo(0, 0);
            });
        }
        fillIndex(list, 0);
    }

    LinearLayout listRow(String main, String sub) {
        LinearLayout r = row();
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setBackground(round(PANEL, HAIR, 20));
        r.setElevation(dp(1));
        r.setPadding(dp(14), dp(14), dp(14), dp(14));
        r.setClickable(true); r.setFocusable(true);
        String badge = "";
        String mainText = main;
        int dash = main.indexOf(" - ");
        if (dash > 0 && main.substring(0, dash).trim().matches("[0-9]+")) {
            badge = main.substring(0, dash).trim();
            mainText = main.substring(dash + 3);
        }
        if (!badge.isEmpty()) {
            TextView num = tv(badge, 14, GOLD_L, true);
            num.setGravity(Gravity.CENTER);
            num.setBackground(round(GOLD_TINT, 0, 14));
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(dp(42), dp(42));
            nlp.setMargins(dp(2), 0, dp(10), 0);
            num.setLayoutParams(nlp);
            r.addView(num);
        }
        LinearLayout texts = col();
        texts.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView m = tv(mainText, 18, TEXT, true);
        fitLine(m, 13, 18);
        m.setGravity(Gravity.START);
        texts.addView(m);
        if (sub != null && !sub.isEmpty()) {
            TextView subTv = tv(sub, 12, MUTED, false);
            subTv.setGravity(Gravity.START);
            subTv.setPadding(0, dp(3), 0, 0);
            texts.addView(subTv);
        }
        r.addView(texts);
        TextView arrow = tv("‹", 24, GOLD_L, true);
        arrow.setLayoutParams(new LinearLayout.LayoutParams(dp(22), LinearLayout.LayoutParams.WRAP_CONTENT));
        r.addView(arrow);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(4), 0, dp(4));
        r.setLayoutParams(lp);
        return r;
    }

    void fillIndex(LinearLayout list, int kind) {
        list.removeAllViews();
        if (kind == 0) {
            for (int i = 0; i < 114; i++) {
                final int s = i + 1;
                LinearLayout r = listRow(s + " - سورة " + SURAHS[i], "");
                r.setOnClickListener(v -> goToPage(ayahPage.get(s - 1).get(0), s, 1));
                list.addView(r);
            }
        } else if (kind == 1) {
            for (int j = 0; j < 30; j++) {
                final int pg = JUZ_PAGES[j];
                String sName = pageIndex.get(pg).isEmpty() ? "" : SURAHS[pageIndex.get(pg).get(0)[0] - 1];
                LinearLayout r = listRow("الجزء " + (j + 1), sName);
                r.setOnClickListener(v -> goToPage(pg, -1, -1));
                list.addView(r);
            }
        } else {
            for (int p = 1; p <= 604; p++) {
                final int pg = p;
                String sName = pageIndex.get(pg).isEmpty() ? "" : SURAHS[pageIndex.get(pg).get(0)[0] - 1];
                LinearLayout r = listRow("صفحة " + pg, sName);
                r.setOnClickListener(v -> goToPage(pg, -1, -1));
                list.addView(r);
            }
        }
    }

    // ===== البحث =====
    void buildSearch() {
        searchPanel.addView(topBar("البحث في القرآن"));
        EditText input = new EditText(this);
        input.setHint("اكتب كلمتين من الآية…");
        input.setTextColor(TEXT); input.setHintTextColor(MUTED);
        input.setTextSize(19);
        input.setSingleLine(true);
        input.setBackground(round(PANEL, GOLD_D, 20));
        input.setElevation(dp(2));
        input.setPadding(dp(18), dp(16), dp(18), dp(16));
        input.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        input.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        ilp.setMargins(dp(2), dp(6), dp(2), dp(6));
        input.setLayoutParams(ilp);
        searchPanel.addView(input);
        ScrollView sc = new ScrollView(this);
        sc.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        LinearLayout results = col();
        sc.addView(results);
        searchPanel.addView(sc);
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable e) { doSearch(results, e.toString()); }
        });
    }

    synchronized List<List<String>> buildNormAyahs() {
        if (normAyahs != null) return normAyahs;
        List<List<String>> n = new ArrayList<>();
        for (int s = 0; s < 114; s++) {
            List<String> row = new ArrayList<>();
            for (String t : ayahs.get(s)) row.add(normText(t));
            n.add(row);
        }
        normAyahs = n;
        return n;
    }

    static String normText(String t) {
        StringBuilder b = new StringBuilder();
        for (String w : t.split("\\s+")) {
            String nw = norm(w);
            if (!nw.isEmpty()) { if (b.length() > 0) b.append(' '); b.append(nw); }
        }
        return b.toString();
    }

    void doSearch(LinearLayout results, String query) {
        results.removeAllViews();
        String q = normText(query == null ? "" : query);
        if (q.length() < 3) {
            if (!q.isEmpty()) results.addView(tv("اكتب كلمتين على الأقل من الآية", 15, MUTED, false));
            return;
        }
        List<List<String>> n = buildNormAyahs();
        int found = 0;
        for (int s = 0; s < 114 && found < 80; s++) {
            for (int a = 0; a < n.get(s).size() && found < 80; a++) {
                if (n.get(s).get(a).contains(q)) {
                    found++;
                    final int fs = s + 1, fa = a + 1;
                    LinearLayout card = col();
                    card.setBackground(round(PANEL, HAIR, 22));
                    card.setElevation(dp(1));
                    card.setPadding(dp(14), dp(12), dp(14), dp(12));
                    card.setClickable(true);
                    TextView head = tv("سورة " + SURAHS[s] + " - آية " + fa + "  -  صفحة " + ayahPage.get(s).get(a), 14, GOLD_L, true);
                    head.setGravity(Gravity.START);
                    TextView body = tv(ayahs.get(s).get(a), 19, TEXT, false);
                    body.setGravity(Gravity.START);
                    body.setLineSpacing(dp(4), 1.4f);
                    card.addView(head); card.addView(body);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    lp.setMargins(dp(2), dp(3), dp(2), dp(3));
                    card.setLayoutParams(lp);
                    card.setOnClickListener(v -> goToPage(ayahPage.get(fs - 1).get(fa - 1), fs, fa));
                    results.addView(card);
                }
            }
        }
        if (found == 0) results.addView(tv("مفيش آية فيها الكلام ده - جرّب كلمات أقل", 15, MUTED, false));
        else {
            TextView count = tv(found >= 80 ? "أول ٨٠ نتيجة - زوّد كلمة عشان تضيّق البحث" : "لقينا " + found + " آية", 13, GOLD_L, true);
            count.setGravity(Gravity.START);
            count.setPadding(dp(4), dp(10), dp(4), dp(4));
            results.addView(count, 0);
        }
    }

    // ===== التسميع: صفحة المصحف نفسها كاملة الشاشة =====
    void buildTasmee() {
        tasmeePanel.setPadding(0, 0, 0, 0);
        FrameLayout frame = new FrameLayout(this);
        frame.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        tasmeePanel.addView(frame, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));

        tasmeeMushaf = new MushafView(this);
        tasmeeMushaf.hidePageDetails = true; // الأسطر تاخد الارتفاع المتاح كله، من غير ترويسة ورقم مكررين
        tasmeeMushaf.surahNames = SURAHS;
        tasmeeMushaf.juzPages = JUZ_PAGES;
        tasmeeMushaf.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        // تقليب حر بين الصفحات زي المصحف العادي، والتسميع بيكمل على الصفحة اللي يجيبها
        tasmeeMushaf.listener = new MushafView.Listener() {
            @Override public void onAyahTap(int surah, int ayah) { }
            @Override public void onPageChanged(int np) { applyTasmeePage(np); }
        };
        frame.addView(tasmeeMushaf);

        // نوافذ عائمة شفافة فوق الصفحة الكاملة، بتختفي وتظهر باللمس
        tasmeeTop = row(); tasmeeTop.setGravity(Gravity.CENTER_VERTICAL);
        tasmeeTop.setPadding(dp(12), dp(12), dp(12), dp(6));
        Button back = pill("رجوع", 0xF2FFFDF7, TEXT);
        back.setOnClickListener(v -> showScreen(0));
        rangeTv = tv("", 14, TEXT, true);
        fitLine(rangeTv, 10, 14);
        rangeTv.setBackground(round(0xF2FFFDF7, HAIR, 18));
        rangeTv.setPadding(dp(14), dp(8), dp(14), dp(8));
        rangeTv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Button opts = pill("الاختيارات", 0xF2FFFDF7, TEXT);
        opts.setOnClickListener(v -> tasmeeSheet.setVisibility(
                tasmeeSheet.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE));
        tasmeeTop.addView(back); tasmeeTop.addView(rangeTv); tasmeeTop.addView(opts);
        FrameLayout.LayoutParams topLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        topLp.gravity = Gravity.TOP;
        frame.addView(tasmeeTop, topLp);

        // شريط سفلي خفيف: الحالة والنتيجة وأدوات التسميع حوالين زر المايك
        tasmeeBottom = col();
        tasmeeBottom.setPadding(dp(12), dp(4), dp(12), dp(14));
        statusTv = tv("بيجهّز نموذج الصوت… ثواني أول مرة بس", 13, TEXT, true);
        statusTv.setBackground(round(0xF2FFFDF7, HAIR, 18));
        statusTv.setPadding(dp(12), dp(6), dp(12), dp(6));
        tasmeeBottom.addView(statusTv);
        scoreTv = tv("", 13, TEXT, true);
        scoreTv.setBackground(round(0xF2FFFDF7, HAIR, 18));
        scoreTv.setPadding(dp(12), dp(5), dp(12), dp(5));
        LinearLayout.LayoutParams sclp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        sclp.gravity = Gravity.CENTER_HORIZONTAL;
        sclp.setMargins(0, dp(6), 0, dp(2));
        scoreTv.setLayoutParams(sclp);
        tasmeeBottom.addView(scoreTv);
        LinearLayout controls = row();
        controls.setGravity(Gravity.CENTER_VERTICAL);
        Button hintBtn = pill("مساعدة", 0xF2FFFDF7, TEXT); hintBtn.setTextSize(12); hintBtn.setPadding(dp(3), dp(7), dp(3), dp(7)); weight(hintBtn, 0.85f);
        Button showBtn = pill("إظهار الكل", 0xF2FFFDF7, TEXT); showBtn.setTextSize(12); showBtn.setPadding(dp(3), dp(7), dp(3), dp(7)); weight(showBtn, 0.95f);
        showBtnRef = showBtn;
        recBtn = new FitButton(this);
        recBtn.setText("ابدأ التسميع");
        recBtn.setTextSize(15); recBtn.setTextColor(DARK); recBtn.setMinWidth(0); recBtn.setMinimumWidth(0); recBtn.setGravity(Gravity.CENTER); recBtn.setIncludeFontPadding(true);
        recBtn.setTypeface(Typeface.create("serif", Typeface.BOLD));
        recBtn.setAllCaps(false);
        recBtn.setBackground(round(GOLD, 0, 20));
        recBtn.setElevation(dp(6));
        recBtn.setPadding(dp(4), dp(10), dp(4), dp(10));
        recBtn.setSingleLine(true);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(0, dp(58), 1.45f);
        rlp.setMargins(dp(5), dp(4), dp(5), dp(4));
        recBtn.setLayoutParams(rlp);
        Button mistakesBtn = pill("أخطائي", 0xF2FFFDF7, RED); mistakesBtn.setTextSize(12); mistakesBtn.setPadding(dp(3), dp(7), dp(3), dp(7)); weight(mistakesBtn, 0.85f);
        Button resetBtn = pill("من الأول", 0xF2FFFDF7, TEXT); resetBtn.setTextSize(12); resetBtn.setPadding(dp(3), dp(7), dp(3), dp(7)); weight(resetBtn, 0.85f);
        controls.addView(hintBtn); controls.addView(showBtn); controls.addView(recBtn);
        controls.addView(mistakesBtn); controls.addView(resetBtn);
        tasmeeBottom.addView(controls);
        FrameLayout.LayoutParams botLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        botLp.gravity = Gravity.BOTTOM;
        frame.addView(tasmeeBottom, botLp);

        // نافذة اختيارات عائمة شفافة فوق الصفحة الكاملة
        tasmeeSheet = col();
        tasmeeSheet.setBackground(round(PANEL, HAIR, 28));
        tasmeeSheet.setElevation(dp(12));
        tasmeeSheet.setPadding(dp(16), dp(14), dp(16), dp(16));
        tasmeeSheet.setVisibility(View.GONE);
        View grab = new View(this);
        grab.setBackground(round(GOLD_D, 0, 3));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(dp(44), dp(4));
        glp.gravity = Gravity.CENTER_HORIZONTAL; glp.setMargins(0, 0, 0, dp(12));
        grab.setLayoutParams(glp);
        tasmeeSheet.addView(grab);
        LinearLayout pick = row();
        surahBtn = btn("", CARD, TEXT); weight(surahBtn, 2f);
        fromBtn = btn("", CARD, TEXT); weight(fromBtn, 1f);
        toBtn = btn("", CARD, TEXT); weight(toBtn, 1f);
        pick.addView(surahBtn); pick.addView(fromBtn); pick.addView(toBtn);
        tasmeeSheet.addView(pick);
        LinearLayout pick2 = row();
        modeBtn = btn("", CARD, GOLD); weight(modeBtn, 1.2f);
        Button prevBtn = btn("السورة اللي قبلها", CARD, MUTED); weight(prevBtn, 1f);
        Button nextBtn = btn("السورة اللي بعدها", CARD, MUTED); weight(nextBtn, 1f);
        pick2.addView(modeBtn); pick2.addView(prevBtn); pick2.addView(nextBtn);
        tasmeeSheet.addView(pick2);
        LinearLayout modeRow = row();
        modeFastBtn = btn("سريع", CARD, TEXT); weight(modeFastBtn, 1.4f);
        modeFastBtn.setTextSize(14);
        modeAccBtn = btn("أدق", CARD, TEXT); weight(modeAccBtn, 1f);
        modeAccBtn.setTextSize(14);
        modeRow.addView(modeFastBtn); modeRow.addView(modeAccBtn);
        tasmeeSheet.addView(modeRow);
        Button nextAyahBtn = btn("الآية اللي بعدها", CARD, GOLD);
        tasmeeSheet.addView(nextAyahBtn);
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        sheetLp.gravity = Gravity.BOTTOM;
        sheetLp.setMargins(dp(14), 0, dp(14), dp(14));
        frame.addView(tasmeeSheet, sheetLp);

        tasmeeMushaf.setToolsInset(0.065f, 0.16f);
        tasmeeMushaf.onTap = () -> {
            if (tasmeeSheet.getVisibility() == View.VISIBLE) { tasmeeSheet.setVisibility(View.GONE); return; }
            if (recording) return; // الشريطان ما يختفوش أثناء التسميع
            tasmeeToolsVisible = !tasmeeToolsVisible;
            int vis = tasmeeToolsVisible ? View.VISIBLE : View.GONE;
            tasmeeTop.setVisibility(vis); tasmeeBottom.setVisibility(vis);
            tasmeeMushaf.setToolsInset(tasmeeToolsVisible ? 0.065f : 0f,
                    tasmeeToolsVisible ? 0.16f : 0f);
        };
        modeFastBtn.setOnClickListener(v -> setTasmeeMode(0));
        modeAccBtn.setOnClickListener(v -> setTasmeeMode(1));
        updateModeButtons();
        surahBtn.setOnClickListener(v -> pickSurah());
        fromBtn.setOnClickListener(v -> pickAyah(true));
        toBtn.setOnClickListener(v -> pickAyah(false));
        modeBtn.setOnClickListener(v -> { hideMode = !hideMode; prefs.edit().putBoolean("hide", hideMode).apply(); render(); updateLabels(); });
        prevBtn.setOnClickListener(v -> { if (surah > 1) { surah--; fromAyah = 1; toAyah = ayahs.get(surah - 1).size(); applyRange(); } else Toast.makeText(this, "دي أول سورة", Toast.LENGTH_SHORT).show(); });
        nextBtn.setOnClickListener(v -> { if (surah < 114) { surah++; fromAyah = 1; toAyah = ayahs.get(surah - 1).size(); applyRange(); } else Toast.makeText(this, "دي آخر سورة", Toast.LENGTH_SHORT).show(); });
        recBtn.setOnClickListener(v -> toggleRecording());
        hintBtn.setOnClickListener(v -> hint());
        showBtn.setOnClickListener(v -> toggleShowAll());
        resetBtn.setOnClickListener(v -> resetProgress());
        mistakesBtn.setOnClickListener(v -> showMistakes());
        nextAyahBtn.setOnClickListener(v -> {
            int count = ayahs.get(surah - 1).size();
            if (toAyah < count) { fromAyah = toAyah + 1; toAyah = fromAyah; applyRange(); }
            else if (surah < 114) { surah++; fromAyah = 1; toAyah = 1; applyRange(); }
        });
    }

    void updateLabels() {
        surahBtn.setText("سورة " + SURAHS[surah - 1]);
        fromBtn.setText("من آية " + fromAyah);
        toBtn.setText("إلى آية " + toAyah);
        modeBtn.setText(hideMode ? "الكلمات مخفية" : "الكلمات ظاهرة");
        int best = prefs.getInt("best_" + surah + "_" + fromAyah + "_" + toAyah, -1);
        rangeTv.setText(tasmeePageMode
                ? "صفحة " + tasmeePage + "  •  " + pageSurah(tasmeePage)
                : "سورة " + SURAHS[surah - 1] + " - " + fromAyah + " إلى " + toAyah
                + (best >= 0 ? " - أحسن نتيجة " + best + "%" : ""));
    }

    void pickSurah() {
        String[] items = new String[114];
        for (int i = 0; i < 114; i++) items[i] = (i + 1) + " - " + SURAHS[i] + " (" + ayahs.get(i).size() + " آية)";
        new AlertDialog.Builder(this).setTitle("اختار السورة")
                .setItems(items, (d, w) -> { surah = w + 1; fromAyah = 1; toAyah = ayahs.get(surah - 1).size(); applyRange(); })
                .show();
    }

    void pickAyah(boolean isFrom) {
        int count = ayahs.get(surah - 1).size();
        String[] items = new String[count];
        for (int i = 0; i < count; i++) items[i] = "آية " + (i + 1);
        new AlertDialog.Builder(this).setTitle(isFrom ? "من آية" : "إلى آية")
                .setItems(items, (d, w) -> {
                    if (isFrom) { fromAyah = w + 1; if (toAyah < fromAyah) toAyah = fromAyah; }
                    else { toAyah = w + 1; if (toAyah < fromAyah) fromAyah = toAyah; }
                    applyRange();
                }).show();
    }

    void applyRange() {
        if (recording) stopRecording();
        int count = ayahs.get(surah - 1).size();
        fromAyah = Math.max(1, Math.min(fromAyah, count));
        toAyah = Math.max(fromAyah, Math.min(toAyah, count));
        prefs.edit().putInt("surah", surah).putInt("from", fromAyah).putInt("to", toAyah).apply();
        tasmeePageMode = false;
        tasmeePage = ayahPage.get(surah - 1).get(fromAyah - 1);
        List<int[]> list = new ArrayList<>();
        for (int a = fromAyah; a <= toAyah; a++) list.add(new int[]{surah, a});
        buildExp(list);
        currentRangeTitle = "سورة " + SURAHS[surah - 1] + "  •  الآيات " + fromAyah + " إلى " + toAyah;
        updateLabels();
        updateTasmeeStatus();
    }

    // التسميع على صفحة كاملة: يقلّب زي المصحف ويجيب الصفحة اللي عايزها ويسمّعها،
    // ويكمل صفحة واتنين وتلاتة متصل، وحالة كل صفحة محفوظة لو رجع لها
    void applyTasmeePage(int pg) {
        tasmeePage = Math.max(1, Math.min(604, pg));
        tasmeePageMode = true;
        List<int[]> list = new ArrayList<>();
        for (int[] sa : pageIndex.get(tasmeePage)) list.add(new int[]{sa[0], sa[1]});
        if (!list.isEmpty()) {
            surah = list.get(0)[0]; fromAyah = list.get(0)[1];
            toAyah = list.get(list.size() - 1)[1];
        }
        buildExp(list);
        currentRangeTitle = "صفحة " + tasmeePage + "  •  " + pageSurah(tasmeePage);
        updateLabels();
        updateTasmeeStatus();
    }

    // حالة صادقة: وقف في النص غير خلّص الصفحة
    void updateTasmeeStatus() {
        if (statusTv == null || wordState == null) return;
        int total = expWords.size();
        if (recording) {
            statusTv.setText("بيسمعك… اقرأ على طول والكلمات هتظهر وراك");
        } else if (total > 0 && cursor >= total) {
            statusTv.setText("خلصت الصفحة دي - شوف «أخطائي» أو دوس «من الأول» تعيد التسميع");
        } else if (cursor > 0) {
            statusTv.setText("وقفت في النص - اتسمّع " + cursor + " من " + total
                    + " كلمة، باقي " + (total - cursor) + " - دوس «ابدأ التسميع» تكمّل");
        } else {
            statusTv.setText("دوس «ابدأ التسميع» واقرأ على طول");
        }
    }

    String stopStatusText() {
        int total = expWords.size();
        if (total > 0 && cursor >= total)
            return "خلصت - شوف الكلمات الحمرا في «أخطائي»، أو دوس «من الأول» تعيد التسميع";
        return "وقفت في النص - اتسمّع " + cursor + " من " + total + " كلمة، باقي "
                + Math.max(0, total - cursor) + " - دوس «ابدأ التسميع» تكمّل من مكانك";
    }

    void saveCurrentStates() {
        if (wordState == null) return;
        for (int i = 0; i < wordState.length && i < savedKeys.length; i++)
            if (wordState[i] == 1 || wordState[i] == 2 || wordState[i] == 3 || wordState[i] == 5
                    || wordState[i] == 7 || wordState[i] == 8) // 3 = تلميح كلمة واحدة بس
                tasmeeSaved.put(savedKeys[i], wordState[i]);
            else tasmeeSaved.remove(savedKeys[i]);
        persistTasmeeSaved();
    }
    void persistTasmeeSaved() {
        StringBuilder sb = new StringBuilder();
        for (java.util.Map.Entry<Long,Integer> e : tasmeeSaved.entrySet()) {
            if (sb.length() > 0) sb.append(',');
            sb.append(e.getKey()).append(':').append(e.getValue());
        }
        prefs.edit().putString("tasmeeSavedV34", sb.toString()).apply(); // v33: حالات v33 الملوثة ما تتحملش
    }
    void loadTasmeeSaved() {
        String saved = prefs.getString("tasmeeSavedV34", "");
        if (saved == null || saved.isEmpty()) return;
        for (String part : saved.split(",")) {
            String[] kv = part.split(":");
            if (kv.length == 2) try { long kk = Long.parseLong(kv[0]);
                if ((kk & (1L << 43)) != 0) tasmeeSaved.put(kk, Integer.parseInt(kv[1])); } // مساحة v34 بس
            catch (Exception e) { }
        }
    }

    int judgedOf(int[] st) {
        int j = 0;
        if (st != null) for (int x : st) if (x == 1 || x == 2 || x == 8) j++;
        return j;
    }
    // snapshot قبل أي قلب/إيقاف: التقرير عن آخر ما اتسمّع، مش الصفحة المعروضة
    void captureReportSnapshot() {
        if (wordState == null || expWords.isEmpty()) return;
        int seenSnap = 0; for (int x : wordState) if (x != 0) seenSnap++;
        if (seenSnap == 0) return;
        lastReportTitle = currentRangeTitle != null ? currentRangeTitle
                : (tasmeePageMode ? "صفحة " + tasmeePage + "  •  " + pageSurah(tasmeePage)
                        : "سورة " + SURAHS[surah - 1] + "  •  الآيات " + fromAyah + " إلى " + toAyah);
        lastReportWords = new ArrayList<>(expWords);
        lastReportSurah = new ArrayList<>(expSurah);
        lastReportAyah = new ArrayList<>(expAyah);
        lastReportState = wordState.clone();
        lastReportCursor = cursor; lastReportSession = sessionSeq;
    }

    void buildExp(List<int[]> ayahList) {
        tasmeeGen++;
        captureReportSnapshot(); // قبل القلب اليدوي/التلقائي: آخر صفحة سُمّعت محفوظة
        saveCurrentStates();
        showAllDisplay = false; // حالة إظهار/إخفاء ما تتنقلش لصفحة جديدة
        expWords.clear(); expNorm.clear(); expFold.clear(); expAyah.clear(); expSurah.clear();
        for (int[] sa : ayahList) {
            String[] ayahWords = ayahs.get(sa[0] - 1).get(sa[1] - 1).split("\\s+");
            int startW = 0;
            // البسملة رمز واحد في المصحف المرسوم مش ٤ كلمات: ما تدخلش المتوقع
            // لغير الفاتحة. تنبيه: norm بتحول الرحمن إلى الرحمان (ألف خنجرية)،
            // والمقارنة القديمة بالرحمن كانت بتفشل فالبسملة تدخل في ١١٢ سورة
            if (sa[0] != 1 && sa[1] == 1 && ayahWords.length > 4
                    && norm(ayahWords[0]).equals("بسم") && norm(ayahWords[1]).equals("الله")
                    && norm(ayahWords[2]).equals("الرحمان") && norm(ayahWords[3]).equals("الرحيم"))
                startW = 4;
            for (int wi = startW; wi < ayahWords.length; wi++) {
                String w = ayahWords[wi];
                if (w.trim().isEmpty()) continue;
                String nw = norm(w);
                if (nw.isEmpty()) continue; // علامات وقف وسجدة لوحدها
                // بعدما مرسومة كلمتين في المصحف (بعد + ما) في ٣ آيات
                if (nw.equals("بعدما")) {
                    expWords.add(w); expNorm.add("بعد"); expFold.add(fold("بعد"));
                    expAyah.add(sa[1]); expSurah.add(sa[0]);
                    expWords.add(w); expNorm.add("ما"); expFold.add(fold("ما"));
                    expAyah.add(sa[1]); expSurah.add(sa[0]);
                    continue;
                }
                expWords.add(w); expNorm.add(nw); expFold.add(fold(nw));
                expAyah.add(sa[1]); expSurah.add(sa[0]);
            }
        }
        int n = expWords.size();
        wordState = new int[n]; partialHits = new int[n];
        expKeys = new long[n]; savedKeys = new long[n];
        // ربط واحد لواحد: بعد حذف البسملة وفصل بعدما، ترتيب الكلمة في الآية
        // هو نفسه ترتيب رسمها في المصحف (اتحقق على ٦٠٤ صفحة؛ علامة السجدة
        // بس هي الرسم اليتيم وبتظهر سودا). مفيش ربط تناسبي يكرر مواضع.
        java.util.Map<Long,Integer> expOrd = new java.util.HashMap<>();
        expKeySet = new java.util.HashSet<>();
        for (int i = 0; i < n; i++) {
            long k = ((long) expSurah.get(i) << 16) | expAyah.get(i);
            Integer o = expOrd.get(k);
            int ord = o == null ? 0 : o;
            expOrd.put(k, ord + 1);
            expKeys[i] = MushafView.wordKey(expSurah.get(i), expAyah.get(i), ord);
            savedKeys[i] = expKeys[i] | (1L << 43); // مساحة v34: حالات v33 المحايدة/الملوثة ما تتحملش
            expKeySet.add(expKeys[i]);
            Integer saved = tasmeeSaved.get(savedKeys[i]);
            if (saved != null) wordState[i] = saved;
        }
        ayahStarts.clear();
        for (int i = 0; i < n; i++)
            if (i == 0 || !expAyah.get(i).equals(expAyah.get(i - 1))
                    || !expSurah.get(i).equals(expSurah.get(i - 1))) ayahStarts.add(i);
        shadow = -1; shadowMiss = 0;
        cursor = 0;
        // v33: حالة 3 (مساعدة/تلميح) ما تقدّمش المؤشر أبدًا عند بناء الصفحة
        while (cursor < n && (wordState[cursor] == 1 || wordState[cursor] == 2
                || wordState[cursor] == 5
                || wordState[cursor] == 7 || wordState[cursor] == 8)) cursor++;
        // الأخضر آخر موضع محكوم عليه بس، مش كلمة مُظهَرة لوحدها
        greenIdx = cursor > 0 && wordState[cursor - 1] != 3 && wordState[cursor - 1] != 0
                ? cursor - 1 : -1;
        mistakesReportShown = false;
        // حاجز قلب: صوت الصفحة اللي قبلها ما يتغذاش في الصفحة الجديدة
        if (recording) { flipBarrierTime = recAudioNow; flipResync = true; greenIdx = -1; }
        resetMatcher(recording);
        renderNow(); // عنوان/جسم/حالة من نفس الصفحة في نفس الإطار
    }

    void resetProgress() {
        tasmeeGen++;
        if (wordState == null) return;
        for (int i = 0; i < wordState.length; i++) {
            wordState[i] = 0; partialHits[i] = 0;
            tasmeeSaved.remove(savedKeys[i]);
        }
        persistTasmeeSaved();
        cursor = 0; shadow = -1; shadowMiss = 0; greenIdx = -1;
        showAllDisplay = false; consecRed = 0;
        mistakesReportShown = false;
        if (recording) flipBarrierTime = recAudioNow;
        resetMatcher(recording);
        render();
    }

    // v33: «إظهار الكل» عرض فقط: ما يغيّرش wordState ولا cursor ولا
    // التقرير ولا النتيجة أبدًا. الإخفاء يرجع لنفس الحالة بالحرف.
    void toggleShowAll() {
        showAllDisplay = !showAllDisplay;
        renderNow();
    }

    static String norm(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c >= 0x064B && c <= 0x0652) continue;
            if (c == 0x0640) continue;
            if (c == 0x0670) c = 'ا'; // ألف خنجرية = ألف منطوقة
            if (c >= 0x06D6 && c <= 0x06ED) continue;
            switch (c) {
                case 'أ': case 'إ': case 'آ': case 'ٱ': c = 'ا'; break;
                case 'ة': c = 'ه'; break;
                case 'ى': c = 'ي'; break;
                case 'ؤ': c = 'و'; break;
                case 'ئ': c = 'ي'; break;
                case 'ء': continue;
            }
            if (Character.isLetter(c)) b.append(c);
        }
        return b.toString();
    }

    // طيّ الحروف المتشابهة في السمع عشان المطابقة تبقى متسامحة
    static String fold(String s) {
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case 'ث': case 'ص': c = 'س'; break;
                case 'ذ': case 'ظ': c = 'ز'; break;
                case 'ض': c = 'د'; break;
                case 'ط': c = 'ت'; break;
                case 'ح': case 'خ': c = 'ه'; break;
                case 'ق': c = 'ك'; break;
                case 'غ': c = 'ع'; break;
            }
            b.append(c);
        }
        String r = b.toString();
        if (r.startsWith("ال") && r.length() > 4) r = r.substring(2);
        return r;
    }

    boolean renderQueued = false;
    void render() { // تجميع الرسم: طلبات كتير في نفس الإطار تبقى رسمة واحدة
        if (renderQueued) return;
        renderQueued = true;
        android.view.View v = tasmeeMushaf != null ? tasmeeMushaf : scoreTv;
        if (v != null) v.postOnAnimation(() -> { renderQueued = false; renderNow(); });
        else { renderQueued = false; renderNow(); }
    }
    void renderNow() {
        if (wordState == null) return;
        int correct = 0, wrong = 0, neutral = 0, yellow = 0, revealed = 0;
        boolean anyHidden = false;
        for (int st : wordState) {
            if (st == 1 || st == 8) correct++; // ٨ = صححها بعد أحمر، تتحسب صح
            else if (st == 2) wrong++; // الأحمر بس هو الخطأ المحسوب
            else if (st == 5) neutral++; // محايدة: عدّت من غير حكم
            else if (st == 7) yellow++; // أصفر تعثر: ما يتحسبش خطأ
            else if (st == 3) revealed++;
            else if (st == 0 || st == 4) anyHidden = true;
        }
        if (showBtnRef != null) showBtnRef.setText(showAllDisplay ? "اخفي الكل" : "إظهار الكل");
        if (tasmeeMushaf != null) {
            java.util.Map<Long,Integer> states = new java.util.HashMap<>();
            for (int i = 0; i < wordState.length; i++) {
                if (wordState[i] != 0) states.put(expKeys[i], wordState[i]);
                else if (showAllDisplay) states.put(expKeys[i], 3); // عرض بس، مش حالة
            }
            // الأخضر طبقة فوق المكتوب: آخر موضع بس، وفي الإعادة يمشي معاه.
            // لو آخر موضع أحمر/أصفر يفضل لونه باين وخط أخضر تحته (9/10)
            if (greenIdx >= 0 && greenIdx < expKeys.length
                    && wordState[greenIdx] != 0 && wordState[greenIdx] != 3) {
                int gs = wordState[greenIdx];
                states.put(expKeys[greenIdx], gs == 2 ? 9 : gs == 7 ? 10 : 6);
            }
            tasmeeMushaf.setTheme(THEMES[theme][0], THEMES[theme][1], THEMES[theme][2]);
            if (tasmeeMushaf.page != tasmeePage) tasmeeMushaf.setPage(tasmeePage, -1, -1);
            tasmeeMushaf.setTasmee(hideMode, states, expKeySet);
        }
        int total = expWords.size();
        int judged = correct + wrong;
        int seen = judged + neutral + yellow + revealed;
        boolean complete = total > 0 && cursor >= total && seen >= total;
        // خلّص الصفحة وهو بيسمّع: اقلب للصفحة اللي بعدها على طول عشان
        // يكمل متصل (بس لما الإكمال حصل دلوقتي، مش عند الرجوع لصفحة خلصانة)
        if (complete && justCompleted) captureReportSnapshot(); // قبل القلب التلقائي
        if (recording && tasmeePageMode && complete && justCompleted
                && tasmeePage < 604 && tasmeeMushaf != null) {
            justCompleted = false;
            tasmeeMushaf.flipAnimated(1);
        }
        if (scoreTv == null) return;
        if (complete && !recording) {
            // نسبة موحدة دايمًا: صح/(صح+أخطاء)، والمحايد/الأصفر/المساعدة أعداد لا خصم
            int finalPct = judged > 0 ? correct * 100 / judged : -1;
            if (!tasmeePageMode) {
                int best = prefs.getInt("best_" + surah + "_" + fromAyah + "_" + toAyah, -1);
                if (finalPct >= 0 && finalPct > best) { prefs.edit().putInt("best_" + surah + "_" + fromAyah + "_" + toAyah, finalPct).apply(); updateLabels(); }
            }
            scoreTv.setText("خلصت - صح " + correct + " من " + judged + " اتحكم عليها"
                    + " - أخطاء " + wrong
                    + (neutral + yellow > 0 ? " - محايدة " + (neutral + yellow) : "")
                    + (revealed > 0 ? " - مساعدة " + revealed : "")
                    + (finalPct >= 0 ? " - نتيجتك " + finalPct + "%" : ""));
            if (!mistakesReportShown && screen == 2) {
                mistakesReportShown = true;
                scoreTv.postDelayed(() -> { if (screen == 2 && !recording) showMistakes(); }, 650);
            }
        } else if (judged > 0 || seen > 0) {
            // نسبة صادقة من المحكوم عليه فعلًا، والباقي باين مش محسوب صح
            int pct = judged > 0 ? correct * 100 / judged : 0;
            String extra = (neutral + yellow > 0
                    ? " - محايدة " + (neutral + yellow) : "")
                    + (revealed > 0 ? " - مساعدة " + revealed : "");
            scoreTv.setText("صح " + correct + " من " + judged + " اتحكم عليها"
                    + " - أخطاء " + wrong + extra
                    + " - باقي " + Math.max(0, total - seen)
                    + (judged > 0 ? " - نتيجتك " + pct + "%" : ""));
        } else scoreTv.setText(total + " كلمة في الصفحة دي");
    }

    void buildMistakes() {
        LinearLayout bar = row();
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(0, dp(4), 0, dp(12));
        TextView title = tv("تقرير التسميع", 30, TEXT, true);
        fitLine(title, 20, 30);
        title.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Button back = btn("رجوع للتسميع", PANEL, GOLD);
        back.setTextSize(14);
        back.setPadding(dp(4), dp(8), dp(4), dp(8));
        back.setLayoutParams(new LinearLayout.LayoutParams(dp(132), dp(50)));
        back.setOnClickListener(v -> showScreen(2));
        bar.addView(title); bar.addView(back);
        mistakesPanel.addView(bar);
        mistakesSummary = tv("", 15, TEXT, true);
        mistakesSummary.setBackground(round(GOLD_TINT, HAIR, 18));
        mistakesSummary.setGravity(Gravity.START);
        mistakesSummary.setGravity(Gravity.START);
        mistakesSummary.setPadding(0, 0, 0, dp(14));
        mistakesPanel.addView(mistakesSummary);
        ScrollView sc = new ScrollView(this);
        sc.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        mistakesList = col();
        sc.addView(mistakesList);
        mistakesPanel.addView(sc);
        LinearLayout actions = row();
        Button again = btn("عيد التسميع", GOLD, DARK); weight(again, 1.2f);
        Button pageBtn = btn("ارجع للصفحة", PANEL, TEXT); weight(pageBtn, 1f);
        again.setOnClickListener(v -> { resetProgress(); showScreen(2); });
        pageBtn.setOnClickListener(v -> showScreen(2));
        actions.addView(again); actions.addView(pageBtn);
        mistakesPanel.addView(actions);
    }

    void showMistakes() {
        if (mistakesList == null) return;
        // v33: التقرير عن آخر صفحة/نطاق اتسمّع (snapshot قبل القلب)،
        // بعنوانه هو، مش عن الصفحة المعروضة الفاضية بعد القلب.
        boolean useSnap = lastReportState != null && lastReportWords != null
                && (lastReportSession != sessionSeq || judgedOf(wordState) == 0
                    || (currentRangeTitle != null && !currentRangeTitle.equals(lastReportTitle)));
        List<String> rWords = useSnap ? lastReportWords : expWords;
        List<Integer> rSurah = useSnap ? lastReportSurah : expSurah;
        List<Integer> rAyah = useSnap ? lastReportAyah : expAyah;
        int[] rState = useSnap ? lastReportState : wordState;
        String rTitle = useSnap ? lastReportTitle
                : (currentRangeTitle != null ? currentRangeTitle
                        : (tasmeePageMode ? "صفحة " + tasmeePage + "  •  " + pageSurah(tasmeePage)
                                : "سورة " + SURAHS[surah - 1] + "  •  الآيات " + fromAyah + " إلى " + toAyah));
        int correct = 0, wrong = 0, revealed = 0, neutral = 0, yellow = 0, corrected = 0;
        for (int st : rState) {
            if (st == 1) correct++;
            else if (st == 8) { correct++; corrected++; }
            else if (st == 2) wrong++;
            else if (st == 3) revealed++;
            else if (st == 5) neutral++;
            else if (st == 7) yellow++;
        }
        int total = rWords.size();
        int judged = correct + wrong;
        int seen = judged + neutral + yellow + revealed;
        // نسبة موحدة دايمًا صح/(صح+أخطاء)؛ المحايد/الأصفر/المساعدة أعداد لا خصم.
        // مفيش 0% بعد تلاوة: لو لسه مفيش حكم ما نعرضش نسبة أصلًا.
        String pctTxt = judged > 0 ? "  •  النتيجة " + (correct * 100 / judged) + "%" : "";
        mistakesSummary.setText(rTitle
                + "\nصح " + correct + " من " + judged + " اتحكم عليها"
                + "  •  منسي " + wrong + "  •  محايدة " + (neutral + yellow)
                + "  •  ظهر بالمساعدة " + revealed
                + (corrected > 0 ? "  •  صحّحتها " + corrected : "")
                + "  •  باقي " + Math.max(0, total - seen)
                + pctTxt);
        mistakesList.removeAllViews();
        if (wrong == 0) {
            LinearLayout ok = col();
            ok.setBackground(round(PANEL, HAIR, 22));
            ok.setPadding(dp(20), dp(22), dp(20), dp(22));
            TextView t = tv(correct >= total && total > 0 ? "ما شاء الله، مفيش كلمات منسية" : "مفيش كلمات منسية لحد دلوقتي", 22, TEXT, true);
            t.setGravity(Gravity.START);
            TextView sub = tv(correct >= total && total > 0
                    ? "خلصت النطاق كله من غير ما تنسى كلمة."
                    : "كمّل تسميعك، ولو نسيت كلمة هتلاقيها هنا في سياق آيتها.", 14, MUTED, false);
            sub.setGravity(Gravity.START);
            sub.setPadding(0, dp(6), 0, 0);
            ok.addView(t); ok.addView(sub);
            mistakesList.addView(ok);
        } else {
            // كل آية فيها غلطات حقيقية (حالة 2 بس؛ 8 مصححة مش بطاقة خطأ)
            java.util.Set<Long> doneAyahs = new java.util.HashSet<>();
            for (int i = 0; i < rWords.size(); i++) {
                long ak = ((long) rSurah.get(i) << 16) | rAyah.get(i);
                if (rState[i] != 2 || doneAyahs.contains(ak)) continue;
                final int ayah = rAyah.get(i);
                final int aSurah = rSurah.get(i);
                doneAyahs.add(ak);
                LinearLayout card = col();
                card.setBackground(round(PANEL, HAIR, 22));
                card.setPadding(dp(18), dp(16), dp(18), dp(16));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.setMargins(0, dp(4), 0, dp(8));
                card.setLayoutParams(lp);
                int ayahWrong = 0;
                for (int j = 0; j < rWords.size(); j++)
                    if (rSurah.get(j) == aSurah && rAyah.get(j) == ayah
                            && rState[j] == 2) ayahWrong++;
                TextView head = tv("سورة " + SURAHS[aSurah - 1] + "  •  آية " + ayah
                        + "  •  " + ayahWrong + (ayahWrong == 1 ? " كلمة منسية" : " كلمات منسية"), 14, RED, true);
                head.setGravity(Gravity.START);
                card.addView(head);
                SpannableStringBuilder context = new SpannableStringBuilder();
                StringBuilder forgotten = new StringBuilder();
                for (int j = 0; j < rWords.size(); j++) {
                    if (rSurah.get(j) != aSurah || rAyah.get(j) != ayah) continue;
                    if (context.length() > 0) context.append(' ');
                    int start = context.length();
                    context.append(rWords.get(j));
                    if (rState[j] == 2) {
                        context.setSpan(new ForegroundColorSpan(RED), start, context.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        context.setSpan(new BackgroundColorSpan(0xFFF9E3DF), start, context.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        context.setSpan(new StyleSpan(Typeface.BOLD), start, context.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        if (forgotten.length() > 0) forgotten.append("  •  ");
                        forgotten.append(rWords.get(j));
                    }
                }
                context.append(ayahMarker(ayah));
                TextView body = tv("", 22, TEXT, false);
                body.setText(context);
                body.setGravity(Gravity.START);
                body.setLineSpacing(dp(7), 1.55f);
                body.setPadding(0, dp(10), 0, dp(8));
                card.addView(body);
                TextView foot = tv("راجع: " + forgotten, 14, RED, true);
                foot.setGravity(Gravity.START);
                foot.setBackground(round(0xFFF9E3DF, 0xFFE4B8B0, 14));
                foot.setPadding(dp(12), dp(9), dp(12), dp(9));
                card.addView(foot);
                mistakesList.addView(card);
            }
        }
        showScreen(9);
    }

    void hint() {
        for (int i = cursor; i < wordState.length; i++)
            if (wordState[i] == 0 || wordState[i] == 4) { wordState[i] = 3; render(); return; }
        Toast.makeText(this, "مفيش كلمات مخفية تاني في النطاق ده", Toast.LENGTH_SHORT).show();
    }

    // ===== مطابقة متسامحة مقيدة بالنص المتوقع حوالين الموضع =====
    // درجة الشبه بعد الطيّ: 3 نفس الكلمة، 2 شبيهة جدًا، 1 شبيهة، 0 مختلفة
    static int similarity(String expF, String heardF) {
        if (expF.isEmpty() || heardF.isEmpty()) return 0;
        if (expF.equals(heardF)) return 3;
        String a = expF, b = heardF;
        if (a.startsWith(b) || b.startsWith(a)) {
            int diff = Math.abs(a.length() - b.length());
            if (diff <= 2 && Math.min(a.length(), b.length()) >= 3) return 2;
        }
        int common = 0;
        while (common < Math.min(a.length(), b.length()) && a.charAt(common) == b.charAt(common)) common++;
        int d = editDist(a, b);
        int maxLen = Math.max(a.length(), b.length());
        if (maxLen >= 4 && d <= 1) return 2;
        if (maxLen >= 7 && d <= 2) return 2;
        if (common >= 3 && d <= Math.max(2, maxLen / 3)) return 1;
        if (maxLen >= 5 && d <= maxLen / 3) return 1;
        if (maxLen >= 5 && d <= 2) return 1;
        if (common >= 4 && d <= 3) return 1;
        // هيكل الحروف من غير مدود
        if (skeleton(a).equals(skeleton(b)) && skeleton(a).length() >= 4) return 2;
        if (skeleton(a).equals(skeleton(b)) && skeleton(a).length() >= 3) return 1;
        // حروف زيادة في الأول (و/ف/ب/ل) ما تغيّرش الكلمة
        String a2 = stripPrefix(a), b2 = stripPrefix(b);
        if (!a2.equals(a) || !b2.equals(b)) {
            int sc = similarity(a2, b2);
            if (sc >= 2) return 2;
            if (sc == 1) return 1;
        }
        return 0;
    }

    static String stripPrefix(String s) {
        if (s.length() > 3 && (s.charAt(0) == 'و' || s.charAt(0) == 'ف'
                || s.charAt(0) == 'ب' || s.charAt(0) == 'ل')) return s.substring(1);
        return s;
    }

    static String skeleton(String s) {
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) if (c != 'ا' && c != 'و' && c != 'ي') b.append(c);
        return b.toString();
    }

    static int editDist(String a, String b) {
        int[] prev = new int[b.length() + 1], cur = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) prev[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            cur[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                cur[j] = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] t = prev; prev = cur; cur = t;
        }
        return prev[b.length()];
    }

    // ===== مطابقة متسلسلة v31: سرعة، صفر أحمر كاذب، صفر وقوف =====
    // آخر موضع بس أخضر (أو أحمر/أصفر بخط أخضر تحته). الأحمر محتاج
    // دليل إيجابي: تأكيد قوي من اللي بعدها + مفيش صوت محجوب غطى
    // الفجوة + فجوة زمنية قصيرة + ثقة كفاية. الشك = محايد/أصفر/صح.
    // المعلّق له مهلة، واستمرار الغلط الواثق ٣ كلمات يحوّل الكلمة
    // المتوقعة أحمر في مكانها والتتبع يكمل، والشرح المشوش يتجاهل.
    static class Heard {
        String h; double conf, start, end, rms; boolean fin, stable;
        Heard(String h, double conf, double start, double end, boolean fin, double rms) {
            this.h = h; this.conf = conf; this.start = start; this.end = end;
            this.fin = fin; this.rms = rms; this.stable = fin;
        }
    }
    final List<Heard> pendingHeard = new ArrayList<>();
    int discardedSinceMatch = 0;

    // ممتص الاستعاذة/البسملة/آمين (صيغ مطوية): تتقال وما تتعدش ولا تعاقب
    static final String[][] ABSORBERS = {
        {"اعوز", "بالله", "من", "شيتان", "رجيم"},
        {"بسم", "الله", "رهمن", "رهيم"},
        {"امين", "يا", "رب", "عالمين"},
        {"امين"}};
    // الحروف المقطعة: كلمة متوقعة واحدة بتتنطق أسماء حروف
    static final java.util.Map<String,String[]> MUQATTA = new java.util.HashMap<>();
    static {
        MUQATTA.put("الم", new String[]{"الف", "لام", "ميم"});
        MUQATTA.put("المس", new String[]{"الف", "لام", "ميم", "ساد"});
        MUQATTA.put("الر", new String[]{"الف", "لام", "را"});
        MUQATTA.put("المر", new String[]{"الف", "لام", "ميم", "را"});
        MUQATTA.put("كهيعس", new String[]{"كاف", "ها", "يا", "عين", "ساد"});
        MUQATTA.put("ته", new String[]{"تا", "ها"});
        MUQATTA.put("تسم", new String[]{"تا", "سين", "ميم"});
        MUQATTA.put("تس", new String[]{"تا", "سين"});
        MUQATTA.put("يس", new String[]{"يا", "سين"});
        MUQATTA.put("س", new String[]{"ساد"});
        MUQATTA.put("هم", new String[]{"ها", "ميم"});
        MUQATTA.put("عسك", new String[]{"عين", "سين", "كاف"});
        MUQATTA.put("ك", new String[]{"كاف"});
        MUQATTA.put("ن", new String[]{"نون"});
    }

    void resetMatcher() { resetMatcher(false); }

    void resetMatcher(boolean keepFed) {
        shadow = -1; shadowMiss = 0;
        if (!keepFed) greenIdx = cursor > 0 ? cursor - 1 : -1;
        pendingHeard.clear();
        discardedSinceMatch = 0;
        coveredIntervals.clear();
        wrongStreak = 0; wrongStreakSec = 0; wrongStreakStart = -10;
        wrongAyahMode = false;
        absorberSeq = -1; absorberProg = 0; muqattaProg = 0;
        sessionStartIdx = cursor;
        if (!keepFed) {
            sessionAccepted = 0; sessionRecited = 0;
            lastHeardEnd = -10; lastFedEnd = -10; flipResync = false;
            fedTexts.clear(); fedStarts.clear(); fedEnds.clear();
            lastFedStart = -10;
            flipBarrierTime = -1;
        }
        prevPartialWords = null;
        contextSetCursor = -1;
        justCompleted = false;
        rescueWords.clear(); blockedKeys.clear();
        synchronized (decodeLock) {
            queuedPartial = null;
            // ذيول الجلسة/الصفحة اللي فاتت ما تحبسش الجديد
            queuedFinals.clear();
        }
    }

    static int sim24(String a, String b) {
        int sc = similarity(a, b);
        if (sc != 0) return sc;
        if (Math.max(a.length(), b.length()) >= 3 && editDist(a, b) <= 1) {
            int suf = 0;
            while (suf < Math.min(a.length(), b.length())
                    && a.charAt(a.length() - 1 - suf) == b.charAt(b.length() - 1 - suf)) suf++;
            int pre = 0;
            while (pre < Math.min(a.length(), b.length()) && a.charAt(pre) == b.charAt(pre)) pre++;
            if (suf >= 2 || pre >= 2) return 1;
        }
        return 0;
    }

    static String stripSuffix(String s) {
        String[] sufs = {"هما", "هم", "هن", "كم", "كن", "نا", "ها", "ون", "ين", "ات", "ان", "ه", "ا", "ي"};
        for (String suf : sufs)
            if (s.length() > suf.length() + 2 && s.endsWith(suf)
                    || s.length() == 3 && (suf.equals("ي") || suf.equals("ا")) && s.endsWith(suf))
                return s.substring(0, s.length() - suf.length());
        return s;
    }

    static int sim26(String a, String b) {
        int sc = sim24(a, b);
        if (sc != 0) return sc;
        String a2 = stripSuffix(a), b2 = stripSuffix(b);
        if ((!a2.equals(a) || !b2.equals(b)) && a2.length() >= 3 && b2.length() >= 3) {
            sc = sim24(a2, b2);
            if (sc >= 2) return 2;
            if (sc == 1) return 1;
        }
        if (a.length() >= 4 && b.length() >= 4
                && a.substring(0, a.length() - 1).equals(b.substring(0, b.length() - 1)))
            return 1;
        return 0;
    }

    static String bareWord(String s) {
        if (s.startsWith("ال") && s.length() > 4) s = s.substring(2);
        if (s.length() > 3 && (s.charAt(0) == 'و' || s.charAt(0) == 'ف')) s = s.substring(1);
        return s;
    }

    static int sim27(String a, String b) {
        int sc = sim26(a, b);
        if (sc != 0) return sc;
        String a2 = bareWord(a), b2 = bareWord(b);
        if ((!a2.equals(a) || !b2.equals(b)) && a2.length() >= 3 && b2.length() >= 3) {
            if (sim26(a2, b2) != 0) return 1;
        }
        String sa = skeleton(a), sb = skeleton(b);
        if (sa.equals(sb) && sa.length() >= 1 && a.length() <= 3 && b.length() <= 3) return 1;
        if (sa.length() >= 4 && sb.length() >= 4 && editDist(sa, sb) <= 1) return 1;
        if (a.length() >= 5 && b.length() >= 5 && a.charAt(0) == b.charAt(0)
                && a.charAt(a.length() - 1) == b.charAt(b.length() - 1)
                && Math.abs(a.length() - b.length()) <= 2 && editDist(a, b) <= 2) return 1;
        if (a.length() >= 5 && b.length() >= 5 && a.charAt(0) == b.charAt(0)) {
            int[] dp = new int[b.length() + 1];
            for (int i = 0; i < a.length(); i++) {
                int prev = 0;
                for (int j = 1; j <= b.length(); j++) {
                    int t = dp[j];
                    dp[j] = a.charAt(i) == b.charAt(j - 1) ? prev + 1 : Math.max(dp[j], dp[j - 1]);
                    prev = t;
                }
            }
            if (dp[b.length()] >= 4 && dp[b.length()] * 4 >= Math.min(a.length(), b.length()) * 3)
                return 1;
        }
        return 0;
    }

    // تسامح ألف/همزة في سماع CTC: ابرهيم = إبراهيم، الظلمين = الظالمين
    static int sim30(String a, String b) {
        if (a.isEmpty() || b.isEmpty()) return 0;
        if (a.equals(b)) return 3;
        if (a.length() >= 4) {
            int i = a.indexOf('ا');
            if (i >= 0 && (a.substring(0, i) + a.substring(i + 1)).equals(b)) return 3;
        }
        String sa = skeleton(a);
        if (sa.equals(skeleton(b)) && sa.length() >= 3) return 2;
        return sim27(a, b);
    }

    int simAt(int idx, String h) {
        if (idx < 0 || idx >= expFold.size()) return 0;
        return sim30(expFold.get(idx), h);
    }

    // المسموع ممكن يكون سماع مشوش للمتوقع مش تبديل حقيقي
    static boolean plausible(String a, String b) {
        if (sim30(a, b) >= 1) {
            if (editDist(a, b) <= 1) return true;
            if (a.length() >= 4 && editDist(skeleton(a), skeleton(b)) <= 1) return true;
            if (a.startsWith(b) || b.startsWith(a)) return true;
        }
        int pre = 0;
        while (pre < Math.min(a.length(), b.length()) && a.charAt(pre) == b.charAt(pre)) pre++;
        if (pre >= 3 && editDist(a, b) <= 2) return true;
        if (a.length() >= 2 && b.startsWith(a)) return true;
        if (b.length() >= 3 && a.startsWith(b)) return true;
        return false;
    }

    // صيغة غلط بنفس الجذر (يقولون بدل يقول): غلطة حقيقية
    static boolean formVariant(String expF, String heardF) {
        String[] sufs = {"هما", "هم", "هن", "كم", "كن", "نا", "ها", "ون", "ين", "ات", "ان"};
        for (String suf : sufs) {
            if (heardF.endsWith(suf) && heardF.length() > suf.length() + 2
                    && heardF.substring(0, heardF.length() - suf.length()).equals(expF)) return true;
            if (expF.endsWith(suf) && expF.length() > suf.length() + 2
                    && expF.substring(0, expF.length() - suf.length()).equals(heardF)) return true;
        }
        return false;
    }

    // ألف زيادة في النص (يخادعون بدل يخدعون) صيغة غلط؛ الألف الناقصة سماع CTC
    static boolean alifInsertion(String expF, String heardF) {
        if (heardF.length() != expF.length() + 1 || expF.length() < 4) return false;
        for (int i = 1; i < heardF.length(); i++)
            if (heardF.charAt(i) == 'ا'
                    && (heardF.substring(0, i) + heardF.substring(i + 1)).equals(expF)) return true;
        return false;
    }

    void errorTone() {
        long now = System.currentTimeMillis();
        if (now - lastToneAt < 350) return;
        lastToneAt = now;
        try {
            if (toneGen == null) toneGen = new ToneGenerator(AudioManager.STREAM_MUSIC, 55);
            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 130);
        } catch (Exception e) { }
        try {
            Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (v != null) v.vibrate(45);
        } catch (Exception e) { }
    }

    double coveredSec() {
        if (coveredIntervals.isEmpty()) return 0;
        List<double[]> iv = new ArrayList<>(coveredIntervals);
        iv.sort((a, b) -> Double.compare(a[0], b[0]));
        double total = 0, ca = iv.get(0)[0], cb = iv.get(0)[1];
        for (int i = 1; i < iv.size(); i++) {
            if (iv.get(i)[0] <= cb) cb = Math.max(cb, iv.get(i)[1]);
            else { total += cb - ca; ca = iv.get(i)[0]; cb = iv.get(i)[1]; }
        }
        return total + cb - ca;
    }

    void addCover(double a, double b) {
        if (b > a) coveredIntervals.add(new double[]{a, Math.min(b, a + 1.2)});
    }

    // شبه صارم للإعادة/الظل: اختلاف ضمير (قبلهم/قبلكم) كلمة تانية
    static int simStrict(String a, String b) {
        if (a.equals(b)) return 3;
        String sa = stripSuffix(a), sb = stripSuffix(b);
        if (sa.equals(sb) && !a.equals(b) && sa.length() >= 3) return 1;
        if (formVariant(a, b)) return 1;
        return sim30(a, b);
    }

    int simStrictAt(int idx, String h) {
        if (idx < 0 || idx >= expFold.size()) return 0;
        return simStrict(expFold.get(idx), h);
    }

    boolean isSurahStart(int idx) {
        if (idx < 0 || idx >= expFold.size()) return false;
        if (expAyah.get(idx) != 1) return false;
        return idx == 0 || !expAyah.get(idx - 1).equals(expAyah.get(idx))
                || !expSurah.get(idx - 1).equals(expSurah.get(idx));
    }

    // v32: آخر كلمة في الآية أو الصفحة: تتكتب فورًا ما تستناش اللي بعدها
    boolean isAyahEnd(int idx) {
        if (idx < 0 || idx >= expFold.size()) return false;
        return idx == expFold.size() - 1
                || !expAyah.get(idx + 1).equals(expAyah.get(idx))
                || !expSurah.get(idx + 1).equals(expSurah.get(idx));
    }

    // حماية الأحمر الفوري: إعادة/تصحيح/بداية آية تانية/بسملة
    // ما تتحمرش من أول كلمة، تستنى اللي بعدها يحسم
    boolean isQuranWord(String h) {
        if (quranVocab == null) {
            quranVocab = new java.util.HashSet<>();
            for (List<String> sur : ayahs) for (String ay : sur)
                for (String w : ay.split("\\s+")) {
                    String f = fold(norm(w)); if (!f.isEmpty()) quranVocab.add(f);
                }
        }
        return quranVocab.contains(h);
    }
    boolean repeatCandidate(String h) {
        for (int i = 0; i < cursor; i++)
            if ((ayahStarts.contains(i) || i >= cursor - 32)
                    && simStrictAt(i, h) >= 2) return true;
        return false;
    }
    boolean protectedCtx(String h) {
        for (String[] seq : ABSORBERS)
            if (sim30(seq[0], h) >= 2) return true;
        // v34 حماية ضيقة: تخطي وشيك بشبه قوي بس؛ الإعادة/بداية آية
        // بتتأكد بتسلسل كلمتين في findRepeat، مش كلمة شائعة واحدة
        for (int d = 1; d <= 3; d++)
            if (simAt(cursor + d, h) >= 2) return true;
        for (int i = Math.max(0, cursor - 8); i < cursor; i++)
            if ((wordState[i] == 2 || wordState[i] == 7)
                    && simStrictAt(i, h) >= 2) return true;
        return false;
    }
    // فجوة قبل الكلمة: شرح بعد وقفة ما يحمّرش
    boolean afterPause(Heard it) {
        return lastFedEnd > -5 && it.start - lastFedEnd >= 1.2; // أول كلمة بعد وقفة بس
    }

    boolean absorberAllowed() {
        return sessionAccepted == 0 || isSurahStart(cursor)
                || cursor >= expFold.size() || cursor == 0;
    }

    boolean tryAbsorber(String h) {
        if (absorberSeq >= 0) {
            String want = ABSORBERS[absorberSeq][absorberProg];
            if (sim30(want, h) >= 1 && (want.length() >= 3 || want.equals(h))) {
                absorberProg++;
                if (absorberProg >= ABSORBERS[absorberSeq].length) {
                    absorberSeq = -1; absorberProg = 0;
                }
                return true;
            }
            absorberSeq = -1; absorberProg = 0;
            return false;
        }
        if (!absorberAllowed()) return false;
        for (int si = 0; si < ABSORBERS.length; si++) {
            String first = ABSORBERS[si][0];
            if (sim30(first, h) >= 2 || first.equals(h)) {
                // البسملة المتوقعة نفسها (الفاتحة): المطابقة المباشرة تكسب
                if (cursor < expFold.size() && expFold.get(cursor).equals(h)
                        && isSurahStart(cursor) && expSurah.get(cursor) == 1)
                    return false;
                if (ABSORBERS[si].length == 1) return true;
                absorberSeq = si; absorberProg = 1;
                return true;
            }
        }
        return false;
    }

    // اللي اتكتب ما يتمسحش: 1 صح، 2 أحمر منقّط محسوب، 7 أصفر تعثر
    // ما يتحسبش، 5 محايدة ما تتحسبش، 8 اتصلحت بعد أحمر تتحسب صح
    void markWord(int idx, int st) {
        if (idx < 0 || idx >= wordState.length) return;
        // التلميح (3) عرض مساعدة، الحكم الحقيقي يكتب فوقه
        if (wordState[idx] == 0 || wordState[idx] == 3) {
            wordState[idx] = st;
            if (st == 2) errorTone();
        } else if ((st == 1 || st == 8)
                && (wordState[idx] == 2 || wordState[idx] == 7 || wordState[idx] == 5)) {
            wordState[idx] = 8; // إعادة صح فوق أحمر قديم = مصححة
        }
    }

    void acceptHeard(int idx, int st, int skipState, double heardEnd) {
        for (int k = cursor; k < idx; k++) markWord(k, skipState);
        markWord(idx, st);
        greenIdx = idx;
        cursor = idx + 1;
        discardedSinceMatch = 0;
        coveredIntervals.clear();
        wrongStreak = 0; wrongStreakSec = 0; wrongAyahMode = false;
        if (st == 2) consecRed++; else consecRed = 0;
        sessionAccepted++; sessionRecited++;
        absorberSeq = -1; absorberProg = 0; muqattaProg = 0;
        if (heardEnd > 0) { lastHeardEnd = heardEnd; lastFedEnd = Math.max(lastFedEnd, heardEnd); }
        flipResync = false; explainMode = false;
        if (cursor >= expFold.size()) justCompleted = true;
    }

    void discardPending() { discardPending(false); }

    void discardPending(boolean countWrong) {
        Heard it = pendingHeard.remove(0);
        discardedSinceMatch++;
        double dur = Math.max(0, it.end - it.start);
        // v33: fin لوحده (إيقاف/ذيل) ما يحمّرش، وشرح بعد وقفة ما يبنيش
        // سلسلة غلط، وسقف التسلسل: بعد أحمرين متتاليين العتبة تعلى
        // v34: الحماية تؤخر كلمة واحدة ولا تلغي الحكم. أول كلمة بعد
        // وقفة تبني عدّاد بس، والتانية تأكد الاتنين أحمر وتفتح الوضع.
        if (!isQuranWord(it.h) && it.h.length() >= 3) explainMode = true;
        boolean confidentWrong = countWrong && !inFinalFlush
                && (it.stable || it.fin) && it.conf >= 0.88
                && it.h.length() >= 2 && dur <= 3.5
                && sessionRecited > 0 && shadow < 0
                && !explainMode && (!afterPause(it) || isQuranWord(it.h)); // شرح عامي بعد وقفة ما يبنيش غلط
                // الحماية تمنع أحمر الكلمة الواحدة، مش استمرار غلط واثق مؤكد
        if (confidentWrong && wrongStreak > 0
                && it.start - wrongStreakStart > 5.0) {
            wrongStreak = 0; wrongStreakSec = 0;
        }
        if (confidentWrong) {
            if (wrongStreak == 0) wrongStreakStart = it.start;
            wrongStreak++;
            wrongStreakSec += Math.min(Math.max(dur, 0.3), 0.8);
            if ((wrongAyahMode || wrongStreak >= 2 || wrongStreakSec >= 1.6)
                    && cursor < expFold.size()) {
                // v32 آية غلط: الكلمات تتكتب أحمر أول بأول في مكانها
                // (أول كلمتين مع بعض عند التأكد، وبعدها كل كلمة فورًا)
                int mark = wrongAyahMode ? 1 : Math.min(2, wrongStreak);
                wrongAyahMode = true;
                for (int k = 0; k < mark && cursor < expFold.size(); k++) {
                    int idx = cursor;
                    if (wordState[idx] == 0) { wordState[idx] = 2; errorTone(); }
                    else if (wordState[idx] == 3) wordState[idx] = 2;
                    greenIdx = idx;
                    cursor = idx + 1;
                    sessionAccepted++; consecRed++;
                }
                wrongStreak = 0; wrongStreakSec = 0;
                coveredIntervals.clear();
                lastHeardEnd = it.end; lastFedEnd = Math.max(lastFedEnd, it.end);
                absorberSeq = -1; absorberProg = 0; muqattaProg = 0;
                if (cursor >= expFold.size()) justCompleted = true;
            }
        }
        lastFedEnd = Math.max(lastFedEnd, it.end); // مرجع حي حتى عند الرمي
        if (!confidentWrong) {
            // كلام مترمي ممكن يكون غطى الكلمة المتوقعة: تغطية تخلي
            // التخطي اللي بعده محايد مش أحمر كاذب
            addCover(it.start, Math.max(it.end, it.start + 0.15));
        }
    }

    // إعادة آية مكتملة أو عبارة قريبة فاتت: تأكيد كلمتين بشبه صارم،
    // بدايات الآيات في أي مكان ورا المؤشر والعبارة في آخر ٣٢ كلمة
    int findRepeat(String h, String n1, String n2) {
        int c = cursor;
        if (n1 == null || c < 3) return -1;
        int best = -1; double bestScore = -1;
        for (int i = 0; i < c - 1; i++) {
            boolean ayahStart = ayahStarts.contains(i);
            if (!ayahStart && i < c - 32) continue;
            int s1 = simStrictAt(i, h);
            if (s1 < 2) continue;
            int s2 = simStrictAt(i + 1, n1);
            if (s2 < 2) {
                if (!(ayahStart && s1 >= 3 && s2 >= 1 && n2 != null
                        && i + 2 < c && simStrictAt(i + 2, n2) >= 2)) continue;
            }
            if (n2 != null && i + 2 < c && simStrictAt(i + 2, n2) == 0
                    && simAt(i + 2, n2) == 0) continue;
            double score = s1 * 10 + s2 * 5 + (ayahStart ? 30 : 0) + i / 100.0;
            if (n2 != null && i + 2 < c && simStrictAt(i + 2, n2) >= 2) score += 8;
            for (int k = i; k < Math.min(c, i + 8); k++)
                if (wordState[k] == 2 || wordState[k] == 7) { score += 12; break; }
            if (score > bestScore) { bestScore = score; best = i; }
        }
        return best;
    }

    void feedHeardWord(String heardWord, double conf, double start, double end,
                       boolean fin, double rms) {
        feedHeardWord(heardWord, conf, start, end, fin, rms, fin);
    }

    void feedHeardWord(String heardWord, double conf, double start, double end,
                       boolean fin, double rms, boolean stable) {
        String h = fold(norm(heardWord));
        if (h.isEmpty()) return;
        Heard hd = new Heard(h, conf, start, end > start ? end : start + 0.4, fin, rms);
        hd.stable = stable || fin;
        pendingHeard.add(hd);
        processPending(false);
        render();
    }

    void feedHeardWord(String heardWord) { feedHeardWord(heardWord, 0.95, 0, 0.4, true, 0.05); }

    void flushHeard() {
        inFinalFlush = true;
        try { processPending(true); } finally { inFinalFlush = false; }
        render();
    }

    // وقف التسجيل: مفيش أحمر من كلمة متبقية (ممكن تكون شرح أو صفحة جاية)
    void flushStop() {
        inFinalFlush = true; // كلام شرح/متبقي عند الإيقاف ما يحمّرش من fin لوحده
        try { processPending(true); } finally { inFinalFlush = false; }
        pendingHeard.clear();
        wrongAyahMode = false;
        captureReportSnapshot();
        absorberSeq = -1; absorberProg = 0; muqattaProg = 0;
        if (shadow >= 0) {
            shadow = -1;
            if (cursor > 0) greenIdx = cursor - 1;
        }
        saveCurrentStates();
        render();
    }

    // مهلة رأس المعلّق: بتتفحص مع كل فك جزئي حتى لو مفيش كلمات جديدة.
    // الحسم بالمهلة محايد أبدًا مش أحمر.
    void checkPendingTimeout(double now) {
        if (pendingHeard.isEmpty()) return;
        Heard it = pendingHeard.get(0);
        boolean ayahEndUrgent = cursor < expFold.size() && isAyahEnd(cursor)
                && simAt(cursor, it.h) >= 1;
        now = Math.max(now, recAudioNow);
        double limit = ayahEndUrgent ? 0.5
                : (wrongAyahMode || pendingHeard.size() >= 2) ? 0.55 : 0.75;
        if (now - it.end > limit) {
            forceResolveHead();
            processPending(false);
            render();
        }
    }

    void forceResolveHead() {
        if (pendingHeard.isEmpty()) return;
        Heard it = pendingHeard.get(0);
        String h = it.h;
        int c = cursor, n = expFold.size();
        if (shadow >= 0) {
            discardPending();
            if (++shadowMiss >= 3) {
                shadow = -1; shadowMiss = 0;
                if (c > 0) greenIdx = c - 1;
            }
            return;
        }
        if (c >= n) { discardPending(); return; }
        if (simAt(c, h) >= 1) {
            pendingHeard.remove(0);
            acceptHeard(c, plausible(expFold.get(c), h) && it.conf >= 0.75 ? 1 : 5,
                    5, it.end);
            return;
        }
        for (int d = 1; d < 4; d++) {
            if (simAt(c + d, h) >= 2) {
                pendingHeard.remove(0);
                acceptHeard(c + d, 1, 5, it.end);
                return;
            }
        }
        discardPending(true); // v34 مهلة = حكم بعدّاد الاستمرار، مش نسيان
    }

    void processPending(boolean finalFlush) {
        int n = expFold.size();
        int guard = 0;
        while (!pendingHeard.isEmpty()) {
            if (++guard > 10000) break;
            if (pendingHeard.size() >= 6) { forceResolveHead(); continue; }
            Heard it = pendingHeard.get(0);
            String h = it.h;
            String n1 = pendingHeard.size() > 1 ? pendingHeard.get(1).h : null;
            String n2 = pendingHeard.size() > 2 ? pendingHeard.get(2).h : null;
            int c = cursor;
            boolean fin = finalFlush || it.fin;

            // ===== وضع الإعادة (مؤشر الظل) =====
            if (shadow >= 0) {
                wrongAyahMode = false;
                int s = shadow;
                if (s >= c) {
                    shadow = -1;
                    if (c > 0) greenIdx = c - 1;
                    continue;
                }
                if (simStrictAt(s, h) >= 2 || (simAt(s, h) >= 1 && n1 != null
                        && simStrictAt(s + 1, n1) >= 2)
                        || (isAyahEnd(s) && n1 == null && simAt(s, h) >= 1
                            && plausible(expFold.get(s), h))) {
                    pendingHeard.remove(0);
                    if (wordState[s] == 2 || wordState[s] == 7) wordState[s] = 8;
                    else if (wordState[s] == 5) wordState[s] = 1; // إعادة بعد محايد = صح
                    greenIdx = s;
                    sessionRecited++;
                    shadow = s + 1; shadowMiss = 0;
                    if (shadow >= c) { shadow = -1; if (c > 0) greenIdx = c - 1; }
                    continue;
                }
                if (s + 1 < c && simStrictAt(s + 1, h) >= 2
                        && ((n1 != null && (simStrictAt(s + 2, n1) >= 2 || s + 2 >= c))
                            || (fin && n1 == null))) {
                    pendingHeard.remove(0);
                    if (wordState[s + 1] == 2 || wordState[s + 1] == 7) wordState[s + 1] = 8;
                    else if (wordState[s + 1] == 5) wordState[s + 1] = 1;
                    greenIdx = s + 1;
                    sessionRecited++;
                    shadow = s + 2; shadowMiss = 0;
                    if (shadow >= c) { shadow = -1; if (c > 0) greenIdx = c - 1; }
                    continue;
                }
                if (c < n && simAt(c, h) >= 2) {
                    shadow = -1;
                    if (c > 0) greenIdx = c - 1;
                    continue;
                }
                if (simAt(s, h) >= 1 && simStrictAt(s, h) < 2
                        && (n1 != null || fin)) {
                    // كلمة شبيهة مختلفة (قبلكم/قبلهم): موضع متشابه مش إعادة
                    // (نستنى اللي بعدها الأول: ممكن تأكد إعادة مشوشة)
                    shadow = -1; shadowMiss = 0;
                    if (c > 0) greenIdx = c - 1;
                    continue;
                }
                int r = findRepeat(h, n1, n2);
                if (r >= 0 && r != s) { shadow = r; shadowMiss = 0; continue; }
                boolean jumped = false;
                if (c < n && n1 != null) {
                    for (int d = 1; d < 4; d++) {
                        if (simAt(c + d, h) >= 2 && simAt(c + d + 1, n1) >= 2) {
                            shadow = -1;
                            pendingHeard.remove(0);
                            acceptHeard(c + d, 1, 5, it.end);
                            jumped = true;
                            break;
                        }
                    }
                }
                if (jumped) continue;
                if (n1 == null && !fin) break;
                discardPending();
                if (++shadowMiss >= 2) {
                    shadow = -1; shadowMiss = 0;
                    if (c > 0) greenIdx = c - 1;
                }
                continue;
            }

            if (c >= n) { // خلص المدى: آمين/إعادة تتكشف، والشرح يتجاهل
                if (tryAbsorber(h)) { pendingHeard.remove(0); continue; }
                int r = findRepeat(h, n1, n2);
                if (r >= 0) { shadow = r; shadowMiss = 0; continue; }
                if (n1 == null && !fin) break;
                discardPending();
                continue;
            }

            int s0 = simAt(c, h);

            // ممتص شغال يكسب المطابقة المباشرة (رحمان البسملة/الرحمن)
            if (absorberSeq >= 0 && tryAbsorber(h)) {
                pendingHeard.remove(0);
                continue;
            }

            // ===== حروف مقطعة بأسماء الحروف =====
            String[] muq = MUQATTA.get(expFold.get(c));
            if (muq != null && s0 < 2) {
                StringBuilder jb = new StringBuilder();
                for (String x : muq) jb.append(x);
                String joinedNames = jb.toString();
                if (h.equals(joinedNames) || (muqattaProg == 0 && muq.length > 1
                        && h.length() >= 4 && joinedNames.startsWith(h)
                        && h.length() >= joinedNames.length() - 2)) {
                    pendingHeard.remove(0);
                    acceptHeard(c, 1, 5, it.end);
                    continue;
                }
                if (muqattaProg < muq.length) {
                    String want = muq[muqattaProg];
                    if (sim30(want, h) >= 1 && (want.length() >= 2 || want.equals(h))) {
                        pendingHeard.remove(0);
                        muqattaProg++;
                        if (muqattaProg >= muq.length) acceptHeard(c, 1, 5, it.end);
                        continue;
                    }
                }
                if (muqattaProg > 0 && simAt(c + 1, h) >= 2) {
                    acceptHeard(c, 1, 5, lastHeardEnd);
                    continue;
                }
                if (muqattaProg > 0) muqattaProg = 0;
            }

            // ===== تطابق مباشر =====
            if (s0 >= 2) {
                if (explainMode && !isAyahEnd(c)
                        && !(n1 != null && simAt(c + 1, n1) >= 2)) {
                    if (n1 == null && !fin) break;
                    discardPending(); continue;
                }
                boolean formBad = formVariant(expFold.get(c), h) && it.conf >= 0.88;
                boolean alifBad = alifInsertion(expFold.get(c), h) && it.conf >= 0.90;
                if (formBad || alifBad) {
                    if (n1 == null && !fin) {
                        // صيغة أطول من المتوقع بس أحمر فوري؛ الأقصر ممكن
                        // سماع ناقص لسه بيتنطق (لقا من لقاءنا): تستنى اللي بعدها
                        if (h.length() <= expFold.get(c).length() && !alifBad) break;
                        pendingHeard.remove(0);
                        acceptHeard(c, it.stable && it.conf >= 0.93 && !afterPause(it)
                                && !protectedCtx(h) ? 2 : 7, 5, it.end);
                        continue;
                    }
                    if (n1 != null && simAt(c + 1, n1) >= 2) {
                        pendingHeard.remove(0);
                        acceptHeard(c, 2, 5, it.end);
                        continue;
                    }
                    if (n1 != null && simAt(c, n1) >= 2) { discardPending(); continue; }
                    if (fin && n1 == null) {
                        // fin لوحده ما يحمّرش صيغة: أصفر تعثر
                        pendingHeard.remove(0);
                        acceptHeard(c, 7, 5, it.end);
                        continue;
                    }
                    if (n1 == null) break;
                    // شك صيغة من غير تأكيد: أصفر ما يتحسبش
                    pendingHeard.remove(0);
                    acceptHeard(c, 7, 5, it.end);
                    continue;
                }
                pendingHeard.remove(0);
                acceptHeard(c, 1, 5, it.end);
                continue;
            }

            // بداية ممتص (بسملة/استعاذة/آمين مش متوقعة هنا)
            if (tryAbsorber(h)) { pendingHeard.remove(0); continue; }

            // كلمة مسموعة واحدة = كلمتين متوقعتين ملزوقين
            if (c + 1 < n && s0 < 2) {
                String joined = expFold.get(c) + expFold.get(c + 1);
                if (similarity(joined, h) >= 2
                        && Math.abs(joined.length() - h.length()) <= 1) {
                    pendingHeard.remove(0);
                    acceptHeard(c, 1, 5, it.end);
                    acceptHeard(c + 1, 1, 5, it.end);
                    continue;
                }
            }
            // كلمتين مسموعتين = كلمة متوقعة واحدة مقسومة
            if (n1 != null && s0 < 2) {
                String joinedH = h + n1;
                if (similarity(expFold.get(c), joinedH) >= 2
                        && Math.abs(expFold.get(c).length() - joinedH.length()) <= 2) {
                    double n1End = pendingHeard.get(1).end;
                    pendingHeard.remove(0); pendingHeard.remove(0);
                    acceptHeard(c, 1, 5, n1End);
                    continue;
                }
            }

            // ===== إعادة / تصحيح قبل أي عقاب =====
            // سماع مشوش معقول لكلمة المؤشر ما يتسرقش لعبارة شبيهة ورا،
            // وتفسير التخطي القوي يكسب الإعادة
            if (!(s0 >= 1 && plausible(expFold.get(c), h))) {
                int r = findRepeat(h, n1, n2);
                if (r >= 0) {
                    int repS1 = simStrictAt(r, h);
                    boolean continues = n1 != null && simAt(c, n1) >= 2;
                    for (int d = 1; d < 4 && !continues; d++)
                        if (simAt(c + d, h) >= Math.max(2, repS1) && n1 != null
                                && simAt(c + d + 1, n1) >= 2) continues = true;
                    if (!continues) { shadow = r; shadowMiss = 0; continue; }
                }
            }
            boolean corrected = false;
            if (n1 != null || fin) {
                for (int idx = c - 1; idx >= 0; idx--) {
                    if ((wordState[idx] == 2 || wordState[idx] == 7)
                            && simStrictAt(idx, h) >= 2
                            && (n1 == null || simStrictAt(idx + 1, n1) >= 2
                                || simAt(c, n1) >= 2
                                || (simStrictAt(idx, h) >= 3 && it.conf >= 0.90)
                                || (n2 != null && simStrictAt(idx + 1, n1) >= 1
                                    && simStrictAt(idx + 2, n2) >= 2))) {
                        wordState[idx] = 8; consecRed = 0; // تصحيح ذاتي يلغي الأحمر ولونه
                        greenIdx = idx;
                        pendingHeard.remove(0);
                        if (n1 != null && idx + 1 < c
                                && simStrictAt(idx + 1, n1) >= 2
                                && simAt(c, n1) < 2) {
                            shadow = idx + 1; shadowMiss = 0;
                        }
                        corrected = true;
                        break;
                    }
                }
            }
            if (corrected) continue;

            // بداية الجلسة من آية في نص الصفحة: اللي قبلها محايد
            if (sessionAccepted == 0 && n1 != null && s0 == 0) {
                boolean jumped = false;
                for (int k = c + 1; k < n - 1; k++) {
                    if (ayahStarts.contains(k) && simAt(k, h) >= 2
                            && simAt(k + 1, n1) >= 2) {
                        for (int j = c; j < k; j++)
                            if (wordState[j] == 0) wordState[j] = 5;
                        sessionStartIdx = k;
                        cursor = k;
                        jumped = true;
                        break;
                    }
                }
                if (jumped) continue;
            }

            // ===== شبه قريب: سماع مشوش أو تعثر أو تبديل =====
            // (قبل التخطي: كلمة المؤشر المشوشة تكسب تفسير «نسيها»)
            boolean skipStrong = false;
            for (int d = 1; d < 4; d++)
                if (simAt(c + d, h) >= 3 && ((n1 != null
                        && simAt(c + d + 1, n1) >= 2)
                        || (n1 == null && it.conf >= 0.90))) skipStrong = true;
            if (s0 == 1 && !skipStrong) {
                // آخر كلمة آية/صفحة: تتكتب فور اكتمالها بعتبة sim=1 ‏0.88
                // زي غيرها، من غير انتظار اللي بعدها ومن غير ظهور بدري
                if (n1 == null && !fin && plausible(expFold.get(c), h)
                        && it.conf >= 0.88
                        && !protectedCtx(h)) {
                    pendingHeard.remove(0);
                    acceptHeard(c, 1, 5, it.end);
                    continue;
                }
                // v33: بوابة sim=1 الفورية للأحمر مقفولة نهائيًا: الشبيه
                // يتحسم باللي بعده أو أصفر/محايد، ما يتحمّرش لوحده أبدًا.
                // آخر كلمة آية sim=1 واثقة (مقيلا اتسمعت سبيلا): تتكتب
                // محايدة فور اكتمالها، لا حمرا ولا واقفة للي بعدها
                if (n1 == null && !fin && isAyahEnd(c) && it.conf >= 0.88
                        && !protectedCtx(h)) {
                    pendingHeard.remove(0);
                    acceptHeard(c, 5, 5, it.end);
                    continue;
                }
                if (n1 == null && !fin) break;
                if (n1 != null && simAt(c, n1) >= 2) { discardPending(); continue; }
                if (n1 != null && simAt(c + 1, n1) >= 2) {
                    pendingHeard.remove(0);
                    if (plausible(expFold.get(c), h)) {
                        int st = editDist(expFold.get(c), h) == 1 && it.conf >= 0.92
                                && !alifInsertion(expFold.get(c), h) ? 7 : 1;
                        acceptHeard(c, st, 5, it.end);
                    } else if (it.conf >= 0.85 && editDist(expFold.get(c), h) >= 2) {
                        acceptHeard(c, 2, 5, it.end); // تبديل شبيه أكدته اللي بعدها
                    } else {
                        acceptHeard(c, 5, 5, it.end);
                    }
                    continue;
                }
                if (n2 != null && simAt(c + 1, n2) >= 2) {
                    pendingHeard.remove(0);
                    acceptHeard(c, plausible(expFold.get(c), h) ? 1 : 5, 5, it.end);
                    continue;
                }
                if (fin) {
                    pendingHeard.remove(0);
                    int st = plausible(expFold.get(c), h) && it.conf >= 0.75 ? 1 : 5;
                    acceptHeard(c, st, 5, it.end);
                    continue;
                }
                if (pendingHeard.size() >= 4) {
                    pendingHeard.remove(0);
                    acceptHeard(c, plausible(expFold.get(c), h) ? 1 : 5, 5, it.end);
                    continue;
                }
                break;
            }

            // جزء من الكلمة واللي بعدها أكد
            if (h.length() <= 2 && expFold.get(c).contains(h) && n1 != null
                    && simAt(c + 1, n1) >= 2) {
                pendingHeard.remove(0);
                acceptHeard(c, 1, 5, it.end);
                continue;
            }

            // ===== تخطي (نسي كلمات) =====
            int skip = 0;
            for (int d = 1; d < 4; d++) {
                if (c + d >= n) break;
                int sd = simAt(c + d, h);
                if (sd >= 2 && (d <= 2 || sd >= 3)) {
                    boolean nearer = false;
                    for (int x = 1; x < d; x++) if (simAt(c + x, h) >= 2) nearer = true;
                    if (!nearer) { skip = d; break; }
                }
            }
            if (skip > 0) {
                boolean strong = n1 != null && simAt(c + skip + 1, n1) >= 2;
                boolean chain = n1 != null && n2 != null
                        && simAt(c + skip + 1, n1) >= 1
                        && simAt(c + skip + 2, n2) >= 2;
                if (!strong && !chain) {
                    if (n1 == null && !fin && (isAyahEnd(c + skip)
                            || (simAt(c + skip, h) >= 3 && it.conf >= 0.90))) {
                        pendingHeard.remove(0);
                        int ss = it.conf >= 0.85 && sessionAccepted > 0 && !flipResync ? 2 : 5;
                        acceptHeard(c + skip, 1, ss, it.end);
                        continue;
                    }
                    if (n1 == null && !fin) break;
                    if (n1 != null && (simAt(c, n1) >= 2
                            || (n2 != null && simAt(c, n2) >= 2))) {
                        discardPending(); continue;
                    }
                    if (pendingHeard.size() >= 4 || fin) {
                        // تخطي غير مؤكد: نمشي محايد، لا تجميد ولا أحمر
                        // بدليل ضعيف (fin لوحده مش إثبات)
                        pendingHeard.remove(0);
                        acceptHeard(c + skip, 1, 5, it.end);
                        continue;
                    }
                    break;
                }
                double gap = lastHeardEnd > -5 ? it.start - lastHeardEnd : 0;
                boolean evidence = strong && it.conf >= 0.85
                        && gap < 0.8 * skip + 0.3
                        && sessionAccepted > 0 && !flipResync;
                int skipState = evidence ? 2 : 5;
                pendingHeard.remove(0);
                acceptHeard(c + skip, 1, skipState, it.end);
                continue;
            }

            // بداية آية مكررة (ويوم 25/ويوم 27): اللي بعدها يميّز.
            // لو دخل آية تانية بنفس البداية، إعادة تفسير بدل أحمر كاذب
            if (c > 0 && ayahStarts.contains(c - 1) && wordState[c - 1] == 1
                    && simAt(c, h) < 2) {
                boolean waitAmb = false;
                for (int k : ayahStarts) {
                    if (k <= c || k + 1 >= n) continue;
                    if (simAt(k, expFold.get(c - 1)) >= 2 && simAt(k + 1, h) >= 2) {
                        if (n1 == null && !fin) { waitAmb = true; break; }
                        if (n1 == null || simAt(k + 2, n1) >= 1) {
                            wordState[c - 1] = 5;
                            for (int j = c; j < k; j++)
                                if (wordState[j] == 0 || wordState[j] == 3) wordState[j] = 5;
                            wordState[k] = 1;
                            cursor = k + 1; greenIdx = k;
                            wrongAyahMode = false; consecRed = 0;
                            continue;
                        }
                    }
                }
                if (waitAmb) break;
            }

            // ===== كلمة مش مطابقة =====
            if (n1 == null && !fin && c > 0
                    && (wordState[c - 1] == 2 || wordState[c - 1] == 7)
                    && simStrictAt(c - 1, h) >= 2 && simAt(c, h) < 2) {
                // صحّح نفسه فورًا: الأحمر يبقى مصحح والمؤشر ما يتحركش
                wordState[c - 1] = 8; consecRed = 0;
                greenIdx = c - 1;
                wrongAyahMode = false;
                pendingHeard.remove(0);
                continue;
            }
            if (n1 == null && !fin && !explainMode && it.stable && it.conf >= 0.93 && sessionRecited > 0
                    && h.length() >= 3
                    && lastFedEnd > -5 && it.start - lastFedEnd < 0.8
                    && it.start - lastFedEnd > -0.5
                    && it.end - it.start <= 2.6 && !plausible(expFold.get(c), h)) {
                if (!protectedCtx(h) && !repeatCandidate(h)) {
                    // كلمة غلط حقيقية (شديدا بدل عسيرا): أحمر فورًا في مكانها
                    pendingHeard.remove(0);
                    acceptHeard(c, 2, 5, it.end);
                    wrongAyahMode = true;
                    continue;
                }
            }
            if (n1 == null && !fin && wrongAyahMode) {
                // داخل وضع آية غلط: إعادة مزامنة/تصحيح اتفحصوا فوق قبل الرمي؛
                // المحمية تستنى اللي بعدها، وغيرها أحمر كلمة كلمة أول بأول
                discardPending(true); // داخل آية غلط: كلمة كلمة بلا بوابات
                continue;
            }
            if (n1 == null && !fin) {
                if (wrongStreak >= 1 && !explainMode && it.conf >= 0.80 && isQuranWord(h)) {
                    discardPending(true); continue; // تاني كلمة غلط تحمّر الاتنين فورًا
                }
                break;
            }
            if (n1 != null) {
                if (simAt(c, n1) >= 2) { discardPending(); continue; }
                if (simAt(c + 1, n1) >= 2) {
                    // تبديل أكدته الكلمة اللي بعدها: أحمر بثقة >=0.93 بس
                    pendingHeard.remove(0);
                    if (plausible(expFold.get(c), h) || it.conf < 0.85) {
                        acceptHeard(c, plausible(expFold.get(c), h) ? 1 : 5, 5, it.end);
                    } else {
                        acceptHeard(c, 2, 5, it.end);
                    }
                    continue;
                }
                if (n2 != null && simAt(c, n2) >= 2) { discardPending(); continue; }
                // v33: داخل وضع آية غلط افحص إعادة المزامنة/التصحيح قبل الرمي
                // (الفحص اللي تحت)، وما ترميش على طول
                // إعادة مزامنة بعيدة: ٣ مطابقات، واللي بينها محايد.
                // مرشح قوي والكلمة التالتة لسه ما وصلتش: نستناها
                // (المهلة تحسم) ومش نرمي الرأس
                boolean resynced = false, waitResync = false;
                for (int d = 4; d < 16; d++) {
                    if (c + d + 1 >= n) break;
                    if (simAt(c + d, h) >= 2 && simAt(c + d + 1, n1) >= 2) {
                        if (n2 == null && !fin) { waitResync = true; break; }
                        if (simAt(c + d + 2, n2) >= 1) {
                            pendingHeard.remove(0);
                            acceptHeard(c + d, 1, sessionAccepted > 0 && !flipResync ? 2 : 5, it.end);
                            resynced = true;
                            break;
                        }
                    }
                }
                if (resynced) continue;
                if (!waitResync) {
                    for (int k = c + 1; k < n - 1; k++) {
                        if (ayahStarts.contains(k) && simAt(k, h) >= 2
                                && simAt(k + 1, n1) >= 2) {
                            if (n2 == null && !fin && sessionAccepted > 0) {
                                waitResync = true;
                                break;
                            }
                            if (n2 == null || simAt(k + 2, n2) >= 1) {
                                pendingHeard.remove(0);
                                acceptHeard(k, 1, 5, it.end); // قفز لبداية آية ورجوع ما يتحمّرش جماعي
                                resynced = true;
                                break;
                            }
                        }
                    }
                }
                if (resynced) continue;
                if (waitResync) break;
                // شرح أو استمرار غلط: الواثق يبني عدّاد الاستمرار
                discardPending(true);
                continue;
            }
            // fin وكلمة واحدة مش مطابقة: تترمي محايدة، لا أحمر من fin لوحده
            discardPending(false);
        }
    }

    // ===== طبقة التغذية v31: سياق واسع وإنقاذ المحجوب وتغطية كاملة =====
    // أي كلمة تحجبها بوابة (ثقة/طاقة/حافة نافذة/ذيل) بتتسجل تغطية
    // صوتية وبتروح مخزن إنقاذ يعيد تقييمها لما المؤشر يتقدم، ومش
    // بتتسجل في سجل التغذية فالذيل النهائي يقدر يغذيها بشكل أصح.
    final List<String> fedTexts = new ArrayList<>();
    final List<Double> fedStarts = new ArrayList<>();
    final List<Double> fedEnds = new ArrayList<>();
    volatile double lastFedStart = -10;
    List<String[]> prevPartialWords = null;
    static class RescueWord {
        double a, b, conf, rms; String w;
        RescueWord(double a, double b, String w, double conf, double rms) {
            this.a = a; this.b = b; this.w = w; this.conf = conf; this.rms = rms;
        }
    }
    final List<RescueWord> rescueWords = new ArrayList<>();
    final java.util.Set<String> contextSet = new java.util.HashSet<>();
    int contextSetCursor = -1;
    final java.util.Set<String> blockedKeys = new java.util.HashSet<>();

    boolean matchesContext(String h) {
        if (shadow >= 0 && (simAt(shadow, h) >= 1 || simAt(shadow + 1, h) >= 1))
            return true;
        // اللي جاي كمان: لو المؤشر متأخر كلمة، الكلمة الصح الحالية
        // (cursor+1..+3) سياقية مش محجوبة
        for (int d = 0; d < 4; d++) if (simAt(cursor + d, h) >= 1) return true;
        if (absorberSeq >= 0) {
            if (sim30(ABSORBERS[absorberSeq][absorberProg], h) >= 1) return true;
        } else if (absorberAllowed()) {
            for (String[] seq : ABSORBERS) if (sim30(seq[0], h) >= 2) return true;
        }
        if (cursor < expFold.size()) {
            String[] muq = MUQATTA.get(expFold.get(cursor));
            if (muq != null && muqattaProg < muq.length
                    && sim30(muq[muqattaProg], h) >= 1) return true;
        }
        // كلمات إعادة/تصحيح ورا المؤشر: مجموعة مخزنة بتتبني لما
        // المؤشر يتحرك، مش مسح شبه كامل لكل كلمة في كل فك جزئي
        if (contextSetCursor != cursor) {
            contextSet.clear();
            for (int i : ayahStarts)
                if (i < cursor) contextSet.add(expFold.get(i));
            for (int i = Math.max(0, cursor - 48); i < cursor; i++)
                if (wordState[i] == 2 || wordState[i] == 7)
                    contextSet.add(expFold.get(i));
            for (int i = Math.max(0, cursor - 32); i < cursor; i++)
                contextSet.add(expFold.get(i));
            contextSetCursor = cursor;
        }
        return contextSet.contains(h);
    }

    boolean isDupFed(double a, String h) {
        for (int i = Math.max(0, fedStarts.size() - 14); i < fedStarts.size(); i++) {
            if (Math.abs(a - fedStarts.get(i)) < 0.30) {
                String fh = fedTexts.get(i);
                if (fh.equals(h) || sim27(fh, h) >= 2
                        || (Math.min(fh.length(), h.length()) >= 3
                            && (fh.startsWith(h) || h.startsWith(fh))))
                    return true;
            }
        }
        return false;
    }

    void blockWord(double a, double b, String w, double conf, double rms) {
        String h = fold(norm(w));
        String key = Math.round(a * 10) + ":" + h;
        if (blockedKeys.contains(key)) return;
        blockedKeys.add(key);
        // التغطية للجزء اللي ما اتغذاش قبل كده بس
        List<double[]> segs = new ArrayList<>();
        segs.add(new double[]{a, b});
        for (int i = 0; i < fedStarts.size(); i++) {
            double fa = fedStarts.get(i), fb = fedEnds.get(i);
            List<double[]> nxt = new ArrayList<>();
            for (double[] s : segs) {
                if (fb <= s[0] || fa >= s[1]) nxt.add(s);
                else {
                    if (s[0] < fa) nxt.add(new double[]{s[0], fa});
                    if (fb < s[1]) nxt.add(new double[]{fb, s[1]});
                }
            }
            segs = nxt;
        }
        for (double[] s : segs) if (s[1] - s[0] > 0.08) addCover(s[0], s[1]);
        rescueWords.add(new RescueWord(a, b, w, conf, rms));
        rescueWords.removeIf(r -> r.a < a - 4.0);
        while (rescueWords.size() > 24) rescueWords.remove(0);
    }

    void tryRescue(double beforeA, String currentH) {
        List<RescueWord> keep = new ArrayList<>();
        for (RescueWord r : rescueWords) {
            String h = fold(norm(r.w));
            if (r.a < beforeA - 0.05 && r.a > lastFedStart - 0.15
                    && !isDupFed(r.a, h)
                    && (matchesContext(h) || findRepeat(h, currentH, null) >= 0
                        )) {
                fedTexts.add(h); fedStarts.add(r.a); fedEnds.add(r.b);
                lastFedStart = Math.max(lastFedStart, r.a);
                feedHeardWord(r.w, r.conf, r.a, r.b, false, r.rms);
            } else if (r.a > beforeA - 4.0) {
                keep.add(r);
            }
        }
        rescueWords.clear();
        rescueWords.addAll(keep);
    }

    // كلمة بتوقيت مطلق من بداية التسجيل: تتغذى مرة واحدة بس
    void feedWordAbs(double a, double b, String w, double conf, double rms, boolean fin) {
        feedWordAbs(a, b, w, conf, rms, fin, fin);
    }

    void feedWordAbs(double a, double b, String w, double conf, double rms, boolean fin, boolean stable) {
        String h = fold(norm(w));
        if (h.isEmpty()) return;
        // حاجز القلب: صوت قبل نقطة القلب ما يدخلش الصفحة الجديدة
        if (flipBarrierTime > 0 && a < flipBarrierTime - 0.05) return;
        if (a < lastFedStart - 0.15
                && !(fin && matchesContext(h) && conf >= 0.85)) return;
        if (isDupFed(a, h)) return;
        boolean ctx = matchesContext(h);
        if (b - a > 1.6 && h.length() <= 3 && !ctx) {
            blockWord(a, b, w, conf, rms);
            return;
        }
        if (rms < 0.0035 && !ctx) {
            blockWord(a, b, w, conf, rms);
            return;
        }
        if (conf < 0.72 && !ctx) {
            blockWord(a, b, w, conf, rms);
            return;
        }
        tryRescue(a, h);
        if (isDupFed(a, h)) return;
        fedTexts.add(h); fedStarts.add(a); fedEnds.add(b);
        lastFedStart = Math.max(lastFedStart, a);
        feedHeardWord(w, conf, a, b, fin, rms, stable);
    }

    // فرضية جزئية: نافذة متكيفة + ٠٫٣٥ث صمت. السياقية تتحرر بعد
    // ٠٫٠٨ث وغيرها ٠٫٢٢ث، والثابتة في فكين أسرع. تكملة النموذج في
    // الصمت ما تتغذاش، وحافة النافذة تروح إنقاذ/تغطية مش تختفي.
    void feedPartial(double t, List<String[]> words, double[] rms, double winStart) {
        // v33 ترتيب زمني صارم: ما نتجاوزش كلمة سابقة لم يحن تحريرها
        // لكلمة لاحقة أبدًا (سبب آخر كلمة تظهر لوحدها والسابقين يضيعوا)
        java.util.List<Integer> order = new java.util.ArrayList<>();
        for (int i = 0; i < words.size(); i++) order.add(i);
        order.sort((x, y) -> Double.compare(
                Double.parseDouble(words.get(x)[0]), Double.parseDouble(words.get(y)[0])));
        for (int oi : order) {
            String[] wd = words.get(oi);
            double a = Double.parseDouble(wd[0]), b = Double.parseDouble(wd[1]);
            String h = fold(norm(wd[2]));
            if (h.isEmpty()) continue;
            if (a >= t - 0.05) break; // لسه بتتنطق: اللي بعدها أحدث منها
            double conf = wd.length > 3 ? Double.parseDouble(wd[3]) : 0.95;
            double wrms = rms != null && oi < rms.length ? rms[oi] : 0.05;
            if (a < winStart + 0.25 && winStart > 0.5) {
                if (!isDupFed(a, h)) blockWord(a, b, wd[2], conf, wrms);
                continue; // حافة نافذة قديمة محجوبة للإنقاذ، مش حاجز زمني
            }
            // ثبات = تطابق نص مطوي تام في فكين، مش شبه sim>=1
            boolean stable = false;
            if (prevPartialWords != null)
                for (String[] pw : prevPartialWords) {
                    double pa = Double.parseDouble(pw[0]);
                    String ph = fold(norm(pw[2]));
                    if (Math.abs(a - pa) < 0.30 && ph.equals(h)) {
                        stable = true; break;
                    }
                }
            // سياقية ثابتة تتحرر بسرعة، غير سياقية تستنى ثقة تستقر (شديدا)
            double hold = matchesContext(h) ? (stable ? 0.05 : 0.08) : 0.30;
            // hold مش سالب أبدًا، ووضع الآية الغلط ما يخفّضش hold:
            // آخر كلمة آية ثابتة مطابقة تتحرر عند اكتمالها (hold 0.05)
            // من غير ما تظهر قبل ما يخلّص نطقها ولا لوحدها قبل سابقتها
            if (stable && cursor < expFold.size() && isAyahEnd(cursor)
                    && simAt(cursor, h) >= 2) hold = 0.05;
            if (hold < 0) hold = 0;
            if (b > t - hold) break; // استنى دي: ما تتجاوزهاش للي بعدها
            feedWordAbs(a, b, wd[2], conf, wrms, false, stable);
        }
        prevPartialWords = words;
        checkPendingTimeout(Math.max(t, recAudioNow)); // فحص مهلة بزمن الصوت الحي
    }

    // فك ذيل عند وقفة حقيقية: آخر كلمة قبل الوقفة ما تضيعش
    void feedFinalTail(List<String[]> words, double[] rms, double a0, double speechEnd) {
        for (int i = 0; i < words.size(); i++) {
            String[] wd = words.get(i);
            double a = Double.parseDouble(wd[0]), b = Double.parseDouble(wd[1]);
            if (a >= speechEnd - 0.08) continue;
            double conf = wd.length > 3 ? Double.parseDouble(wd[3]) : 0.95;
            double wrms = rms != null && i < rms.length ? rms[i] : 0.05;
            if (a < a0 + 0.20 && a0 > 0.5
                    && !matchesContext(fold(norm(wd[2])))) {
                if (!isDupFed(a, fold(norm(wd[2]))))
                    blockWord(a, b, wd[2], conf, wrms);
                continue;
            }
            feedWordAbs(a, b, wd[2], conf, wrms, true);
        }
        flushHeard();
    }

    // الوضع الأدق (Whisper): دفعة نهائية بس، كلماتها تتغذى مرة واحدة
    void feedSegmentWords(List<String> heardWords) {
        double t = lastHeardEnd > 0 ? lastHeardEnd : 0;
        for (String w : heardWords) {
            feedHeardWord(w, 0.95, t, t + 0.35, true, 0.05);
            t += 0.45;
        }
        flushHeard();
    }

    // ===== التسجيل v31: فك متكيف بالقياس وسحب من غير نسخ مهدر =====
    // زمن الفك بيتقاس على الهاتف نفسه وبيتكيف: نافذة أقصر وخطوة
    // أبعد لو الفك بطيء. ما بننسخش PCM لوظيفة هتستبدل: شريحة واحدة
    // معلقة بس. VAD ما يمنعش الفك الجزئي (صوته الخافت يتسمع)،
    // وذيول الوقفة طابور صغير ما بيستبدلش بعضه.
    static class DecodeJob {
        byte[] pcm; double winStart, t, speechEnd; boolean isFinal, stop, whisper; int gen;
        long queuedAt;
    }
    volatile DecodeJob queuedPartial = null;
    final java.util.ArrayDeque<DecodeJob> queuedFinals = new java.util.ArrayDeque<>();
    boolean decodeBusy = false;
    final Object decodeLock = new Object();
    final Object ctcLock = new Object();

    // بفر PCM يكشف مصفوفته الداخلية عشان الشريحة تنسخ الجزء المطلوب بس
    static class PcmBuf extends java.io.ByteArrayOutputStream {
        byte[] raw() { return buf; }
    }

    void toggleRecording() {
        if (recording) { stopRecording(); return; }
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, 7);
            return;
        }
        startRecording();
    }

    @Override public void onRequestPermissionsResult(int req, String[] perms, int[] res) {
        if (req == 7 && res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED) startRecording();
        else if (req == 7) Toast.makeText(this, "محتاج إذن الميكروفون عشان يسمع تسميعك", Toast.LENGTH_LONG).show();
    }

    boolean startPending = false;
    void startRecording() {
        if (recording || startPending) return;
        if (tasmeeMode() == 0 && !modelReady) {
            startPending = true;
            statusTv.setText("بيجهّز نموذج الصوت…");
            new Thread(() -> {
                try {
                    loadCtcIfNeeded();
                    if (ctc != null) ctc.warmup();
                    modelReady = true; ctcReady = true;
                    runOnUiThread(() -> { startPending = false; startRecordingNow(); });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        startPending = false;
                        statusTv.setText("حصلت مشكلة في تجهيز نموذج الصوت، اقفل التطبيق وافتحه تاني");
                    });
                }
            }).start();
            return;
        }
        startRecordingNow();
    }

    void startRecordingNow() {
        if (recording) return;
        // v33: بدء التسميع على صفحة مكتملة/مُظهَرة يبدأ من الأول،
        // مش من آخر كلمة (ترتيلا خضرا لوحدها)
        boolean revealedAll = showAllDisplay;
        if (!revealedAll && wordState != null && wordState.length > 0) {
            revealedAll = true;
            for (int st : wordState) if (st != 3) { revealedAll = false; break; }
        }
        if (revealedAll || (wordState != null && wordState.length > 0
                && cursor >= wordState.length)) {
            if (wordState != null) for (int i = 0; i < wordState.length; i++) {
                wordState[i] = 0; partialHits[i] = 0;
                tasmeeSaved.remove(savedKeys[i]);
            }
            persistTasmeeSaved();
            cursor = 0; greenIdx = -1; shadow = -1; shadowMiss = 0;
        }
        showAllDisplay = false; consecRed = 0; sessionSeq++;
        tasmeeGen++;
        resetMatcher();
        renderNow();
        recording = true;
        try {
            int sr = 16000;
            int minBuf = AudioRecord.getMinBufferSize(sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
            recorder = new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, sr,
                    AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT,
                    Math.max(minBuf, 32768)); // ثانية كاملة: فيض صامت أقل
            if (recorder.getState() != AudioRecord.STATE_INITIALIZED) throw new Exception("mic");
            try {
                int sid = recorder.getAudioSessionId();
                // AGC بس: كتم الضوضاء وإلغاء الصدى كانوا بياكلوا الحروف
                // الخافتة وبيغيروا الطاقة والثقة على ColorOS
                if (AutomaticGainControl.isAvailable()) { agc = AutomaticGainControl.create(sid); if (agc != null) agc.setEnabled(true); }
            } catch (Exception e) { }
            recBtn.setText("وقّف التسميع");
            recBtn.setBackground(round(RED, 0, 20));
            recBtn.setTextColor(DARK);
            statusTv.setText("بيسمعك… اقرأ على طول والكلمات هتظهر وراك");
            recorder.startRecording();
            final int myRecGen = ++recGen;
            recAudioNow = 0;
            recThread = new Thread(() -> recordLoop(sr, myRecGen));
            recThread.setPriority(Thread.MAX_PRIORITY);
            recThread.start();
        } catch (Exception e) {
            recording = false;
            Toast.makeText(this, "الميكروفون مش متاح دلوقتي", Toast.LENGTH_LONG).show();
        }
    }

    void recordLoop(int sr, int myRecGen) {
        android.os.Process.setThreadPriority(
                android.os.Process.THREAD_PRIORITY_URGENT_AUDIO);
        final AudioRecord localRec = recorder;
        PcmBuf pcm = new PcmBuf();
        double baseSec = 0;
        byte[] buf = new byte[2048];
        boolean heardSpeech = false;
        double speechStart = 0, lastSpeech = 0, lastPartialAt = -1;
        double lastAboveLow = -10, lastTickAt = -1;
        double noiseFloor = 120;
        long totalSamples = 0;
        int readErrors = 0;
        while (recording && myRecGen == recGen) {
            int n;
            try { n = localRec.read(buf, 0, buf.length); } catch (Exception e) { break; }
            if (n <= 0) {
                if (++readErrors > 50) break;
                try { Thread.sleep(5); } catch (Exception e) { }
                continue;
            }
            readErrors = 0;
            pcm.write(buf, 0, n);
            totalSamples += n / 2;
            double now = totalSamples / 16000.0;
            recAudioNow = now;
            if (pcm.size() > 12 * 32000) {
                byte[] all = pcm.raw();
                int keep = 8 * 32000;
                int from = pcm.size() - keep;
                pcm.reset();
                pcm.write(all, from, keep);
                baseSec = now - keep / 32000.0;
            }
            double sum = 0; int cnt = n / 2;
            for (int i = 0; i + 1 < n; i += 2) { int v = (buf[i] & 0xff) | (buf[i + 1] << 8); sum += (double) v * v; }
            double rms = cnt > 0 ? Math.sqrt(sum / cnt) : 0;
            // أرضية الضوضاء من الصمت الحقيقي بس وببطء: صوته الخافت
            // ما يرفعش العتبة فوق صوته فيبقى صمت
            if (rms < 200) noiseFloor = noiseFloor * 0.98 + rms * 0.02;
            double thr = Math.max(160, Math.min(400, noiseFloor * 2.2));
            if (rms > 90) lastAboveLow = now;
            if (rms > thr) {
                if (!heardSpeech) speechStart = now;
                heardSpeech = true; lastSpeech = now;
            }
            if (tasmeeMode() == 0) {
                // فك جزئي دوري ما دام فيه صوت خافت حتى، مش مشروط بـVAD.
                // سحب: ما نقصش PCM لو فيه جزئي معلق لسه ما اتفكش.
                boolean wantPartial = now - lastAboveLow < 1.0
                        && now - lastPartialAt > partialStepSec && now > 0.3;
                if (wantPartial) {
                    { // الأحدث يكسب: queueDecode يستبدل المعلّق القديم
                        lastPartialAt = now;
                        double winStart = Math.max(baseSec, now - partialWindowSec);
                        DecodeJob job = new DecodeJob();
                        job.pcm = slicePcm(pcm, baseSec, winStart, now);
                        job.winStart = winStart; job.t = now; job.gen = tasmeeGen;
                        queueDecode(job);
                    }
                }
                // نبضة مهلة المعلّق حتى في الصمت
                if (now - lastTickAt > 0.25) {
                    lastTickAt = now;
                    final double tickNow = now;
                    final int tickGen = tasmeeGen;
                    runOnUiThread(() -> {
                        if (tickGen == tasmeeGen && recording)
                            checkPendingTimeout(tickNow);
                    });
                }
                if (heardSpeech && now - lastSpeech > 0.35 && lastSpeech - speechStart > 0.3) {
                    queueFinalTail(pcm, baseSec, lastSpeech, tasmeeGen, false);
                    heardSpeech = false;
                }
            } else {
                boolean cut = heardSpeech && (now - lastSpeech > 0.28 || now - speechStart > 6);
                if (cut) {
                    DecodeJob job = new DecodeJob();
                    job.pcm = slicePcm(pcm, baseSec, Math.max(baseSec, speechStart - 0.2), now);
                    job.whisper = true; job.isFinal = true; job.gen = tasmeeGen;
                    queueDecode(job);
                    heardSpeech = false;
                }
            }
        }
        // الوقف: فك ذيل أخير وبعده flushStop (لو دي لسه جلستنا)
        if (myRecGen != recGen) return;
        if (tasmeeMode() == 0) {
            double end = heardSpeech || lastSpeech > 0 ? Math.max(lastSpeech, 0)
                    : totalSamples / 16000.0;
            queueFinalTail(pcm, baseSec, end, tasmeeGen, true);
        } else {
            DecodeJob job = new DecodeJob();
            job.pcm = heardSpeech ? slicePcm(pcm, baseSec,
                    Math.max(baseSec, speechStart - 0.2),
                    totalSamples / 16000.0) : new byte[0];
            job.whisper = true; job.isFinal = true; job.stop = true; job.gen = tasmeeGen;
            queueDecode(job);
        }
    }

    byte[] slicePcm(PcmBuf pcm, double baseSec, double fromSec, double toSec) {
        byte[] all = pcm.raw();
        int from = Math.max(0, (int) ((fromSec - baseSec) * 32000));
        int to = Math.min(pcm.size(), (int) ((toSec - baseSec) * 32000));
        if (to <= from) return new byte[0];
        byte[] out = new byte[to - from];
        System.arraycopy(all, from, out, 0, to - from);
        return out;
    }

    void queueFinalTail(PcmBuf pcm, double baseSec, double speechEnd,
                        int gen, boolean stop) {
        DecodeJob job = new DecodeJob();
        // نافذة ذيل قصيرة: من آخر كلمة اتغذت، بحد أقصى 3.5ث
        double a0 = Math.max(baseSec, Math.max(speechEnd - 3.5,
                Math.min(speechEnd - 0.6, lastFedStart - 0.3)));
        job.pcm = slicePcm(pcm, baseSec, a0, speechEnd + 0.15);
        job.winStart = a0; job.speechEnd = speechEnd;
        job.isFinal = true; job.stop = stop; job.gen = gen;
        queueDecode(job);
    }

    // ذيول الوقفة طابور صغير FIFO ما بيستبدلش بعضه، وجزئي واحد معلق
    void queueDecode(DecodeJob job) {
        job.queuedAt = System.currentTimeMillis();
        synchronized (decodeLock) {
            if (job.isFinal) {
                if (queuedFinals.size() >= 4 && !job.stop) {
                    // دمج الذيول بPCM حقيقي: آخر ذيل يمتد بصوت الذيل الجديد
                    // نفسه، مش مدّ speechEnd من غير صوت فيضيع الكلام
                    DecodeJob last = queuedFinals.peekLast();
                    if (last != null && !last.stop && job.winStart >= last.winStart) {
                        double newEnd = Math.max(last.speechEnd, job.speechEnd) + 0.15;
                        int total = Math.max(last.pcm.length,
                                (int) ((newEnd - last.winStart) * 32000));
                        byte[] merged = new byte[total];
                        System.arraycopy(last.pcm, 0, merged, 0, last.pcm.length);
                        int off = (int) ((job.winStart - last.winStart) * 32000);
                        if (off >= 0 && off < total)
                            System.arraycopy(job.pcm, 0, merged, off,
                                    Math.min(job.pcm.length, total - off));
                        last.pcm = merged;
                        last.speechEnd = Math.max(last.speechEnd, job.speechEnd);
                    } else queuedFinals.add(job);
                } else {
                    queuedFinals.add(job);
                }
            } else {
                queuedPartial = job;
            }
            if (!decodeBusy) {
                decodeBusy = true;
                transcribeExec.execute(this::decodeLoop);
            }
        }
    }

    void decodeLoop() {
        while (true) {
            DecodeJob job;
            synchronized (decodeLock) {
                // أولوية جزئية حية على الذيول، إلا ذيل الإيقاف
                boolean stopHead = !queuedFinals.isEmpty() && queuedFinals.peek().stop;
                boolean tailOld = !queuedFinals.isEmpty()
                        && System.currentTimeMillis() - queuedFinals.peek().queuedAt > 600;
                boolean partialFresh = queuedPartial != null && !tailOld
                        && System.currentTimeMillis() - queuedPartial.queuedAt <= 1200;
                if (partialFresh && !stopHead) {
                    job = queuedPartial; queuedPartial = null;
                } else if (!queuedFinals.isEmpty()) job = queuedFinals.poll();
                else if (queuedPartial != null) {
                    job = queuedPartial; queuedPartial = null;
                    if (System.currentTimeMillis() - job.queuedAt > 1200) continue;
                } else { decodeBusy = false; return; }
            }
            try {
                runDecode(job);
            } catch (Exception e) {
                // خطأ الفك يبان مش تجميد صامت
                if (!ctcLoadFailed) {
                    ctcLoadFailed = true;
                    runOnUiThread(() -> {
                        if (statusTv != null) statusTv.setText(
                                "حصلت مشكلة في فك الصوت، وقّف التسميع وابدأه تاني");
                    });
                }
            }
        }
    }

    void runDecode(DecodeJob job) throws Exception {
        if (job.gen != tasmeeGen) return; // جلسة قديمة: لا فك ولا flush
        if (!recording && !job.isFinal) return;
        if (job.whisper) {
            if (job.pcm.length > 4000) {
                File wav = new File(getCacheDir(), "seg" + System.nanoTime() + ".wav");
                writeWav(wav, cleanPcm(job.pcm), 16000);
                loadModelIfNeeded(); modelReady = true;
                String json = WhisperJNI.INSTANCE.nativeTranscribe(whisperHandle, wav.getAbsolutePath(),
                        "ar", false, Math.min(8, Math.max(4, Runtime.getRuntime().availableProcessors())));
                wav.delete();
                JSONObject o = new JSONObject(json);
                String text = o.has("error") ? "" : cleanTranscript(o.optString("text", "").trim());
                if (!text.isEmpty()) {
                    final List<String> segWords = new ArrayList<>();
                    for (String w : text.split("\\s+")) {
                        String nw = norm(w);
                        if (!nw.isEmpty()) segWords.add(nw);
                    }
                    if (!segWords.isEmpty())
                        runOnUiThread(() -> { if (job.gen == tasmeeGen) feedSegmentWords(segWords); });
                }
            }
            if (job.stop) runOnUiThread(() -> {
                if (job.gen == tasmeeGen) {
                    flushStop();
                    statusTv.setText(stopStatusText());
                }
            });
            return;
        }
        loadCtcIfNeeded(); ctcReady = true; modelReady = true;
        long decodeT0 = System.nanoTime();
        // ٠٫٣٥ث صمت بعد الصوت: تكملة النموذج تقع في الصمت
        short[] padded = toShortsPadded(job.pcm, 5600);
        List<String[]> timed = ctc.transcribeTimed(padded, padded.length);
        // قياس زمن الفك والتكيّف: نافذة/خطوة على قد سرعة الهاتف
        double decodeMs = (System.nanoTime() - decodeT0) / 1000000.0;
        decodeMsEma = decodeMsEma <= 0 ? decodeMs
                : decodeMsEma * 0.7 + decodeMs * 0.3;
        partialStepSec = Math.max(0.12, Math.min(0.30, decodeMsEma / 1000.0 * 1.05));
        partialWindowSec = decodeMsEma > 250 ? 2.2 : decodeMsEma > 180 ? 2.5 : 2.8;
        final List<String[]> abs = new ArrayList<>();
        final double[] wordRms = new double[timed.size()];
        short[] samples = toShorts(job.pcm);
        for (int i = 0; i < timed.size(); i++) {
            String[] wd = timed.get(i);
            double a = Double.parseDouble(wd[0]), b = Double.parseDouble(wd[1]);
            abs.add(new String[]{String.valueOf(a + job.winStart),
                    String.valueOf(b + job.winStart), wd[2],
                    wd.length > 3 ? wd[3] : "0.95"});
            // طاقة الكلمة من غير ما الوقفة اللي بعدها تخففها:
            // الأكبر بين المتوسط و٧٠٪ من أعلى إطار ٣٠ms
            int from = Math.max(0, (int) (a * 16000));
            int to = Math.min(samples.length, Math.max(from + 1, (int) (b * 16000)));
            double sum = 0;
            for (int k = from; k < to; k++) sum += (double) samples[k] * samples[k];
            double overall = to > from ? Math.sqrt(sum / (to - from)) / 32768.0 : 0;
            double peak = 0;
            for (int f0 = from; f0 + 480 <= to; f0 += 480) {
                double fs = 0;
                for (int k = f0; k < f0 + 480; k++) fs += (double) samples[k] * samples[k];
                peak = Math.max(peak, Math.sqrt(fs / 480) / 32768.0);
            }
            wordRms[i] = Math.max(overall, 0.7 * peak);
        }
        runOnUiThread(() -> {
            if (job.gen != tasmeeGen) return;
            if (job.isFinal) {
                feedFinalTail(abs, wordRms, job.winStart, job.speechEnd);
                checkPendingTimeout(job.speechEnd + 0.35);
                if (job.stop) {
                    flushStop();
                    statusTv.setText(stopStatusText());
                }
            } else if (recording) {
                feedPartial(job.t, abs, wordRms, job.winStart);
                render();
            }
        });
    }

    static short[] toShortsPadded(byte[] pcm, int padSamples) {
        short[] x = new short[pcm.length / 2 + padSamples];
        for (int i = 0; i < pcm.length / 2; i++)
            x[i] = (short) ((pcm[2 * i] & 0xff) | (pcm[2 * i + 1] << 8));
        return x;
    }

    static short[] toShorts(byte[] pcm) {
        short[] x = new short[pcm.length / 2];
        for (int i = 0; i < x.length; i++) x[i] = (short) ((pcm[2 * i] & 0xff) | (pcm[2 * i + 1] << 8));
        return x;
    }

    void loadCtcIfNeeded() throws Exception {
        if (ctc != null) return;
        synchronized (ctcLock) {
            if (ctc != null) return;
            loadDataNativeLib();
            String[][] cands = {{CTC_MODEL, String.valueOf(CTC_MODEL_SIZE)},
                    {CTC_MODEL_OLD, String.valueOf(CTC_MODEL_OLD_SIZE)}};
            for (String[] cand : cands) {
                String name = cand[0];
                long size = Long.parseLong(cand[1]);
                File dataModel = dataFile(name);
                if (dataModel.exists() && dataModel.length() == size) {
                    ctc = new QuranCtc(dataModel);
                    return;
                }
                File dest = new File(getFilesDir(), name);
                if (dest.exists() && dest.length() == size) {
                    ctc = new QuranCtc(dest);
                    return;
                }
                if (assetPresent(name)) {
                    File tmp = new File(getFilesDir(), name + ".tmp");
                    InputStream in = getAssets().open(name);
                    FileOutputStream out = new FileOutputStream(tmp);
                    byte[] buf = new byte[262144]; int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                    out.flush(); out.close(); in.close();
                    if (tmp.length() != size) { tmp.delete(); continue; }
                    if (dest.exists()) dest.delete();
                    if (!tmp.renameTo(dest)) { tmp.delete(); continue; }
                    ctc = new QuranCtc(dest);
                    return;
                }
            }
            throw new Exception("ctc-missing");
        }
    }

    void stopRecording() {
        recording = false;
        saveCurrentStates();
        recBtn.setText("ابدأ التسميع");
        recBtn.setBackground(round(GOLD, 0, 20));
        recBtn.setTextColor(DARK);
        statusTv.setText("بيحلّل آخر جزء…");
        try { if (noiseSup != null) { noiseSup.release(); noiseSup = null; }
              if (agc != null) { agc.release(); agc = null; }
              if (aec != null) { aec.release(); aec = null; } } catch (Exception e) { }
        final AudioRecord oldRec = recorder; final Thread oldThread = recThread;
        recorder = null; recThread = null;
        new Thread(() -> {
            try { if (oldRec != null) oldRec.stop(); } catch (Exception e) { }
            try { if (oldThread != null) oldThread.join(3000); } catch (Exception e) { }
            try { if (oldRec != null) oldRec.release(); } catch (Exception e) { }
        }).start();
        try { Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE); if (v != null) v.vibrate(60); } catch (Exception e) { }
    }

    byte[] cleanPcm(byte[] pcm) {
        int n = pcm.length / 2; if (n < 1600) return pcm;
        short[] x = new short[n]; double mean = 0;
        for (int i = 0; i < n; i++) { x[i] = (short) ((pcm[2 * i] & 0xff) | (pcm[2 * i + 1] << 8)); mean += x[i]; }
        mean /= n;
        double prevIn = 0, prevOut = 0; double[] y = new double[n];
        for (int i = 0; i < n; i++) { double in = x[i] - mean; double out = in - prevIn + 0.96 * prevOut; y[i] = out; prevIn = in; prevOut = out; }
        int frame = 160; double[] energy = new double[(n + frame - 1) / frame]; double maxE = 0;
        for (int f = 0; f < energy.length; f++) {
            double sum = 0; int c = 0;
            for (int i = f * frame; i < Math.min(n, (f + 1) * frame); i++) { sum += y[i] * y[i]; c++; }
            energy[f] = c > 0 ? Math.sqrt(sum / c) : 0; if (energy[f] > maxE) maxE = energy[f];
        }
        double thr = Math.max(120, maxE * 0.05);
        int first = 0, last = energy.length - 1;
        while (first < energy.length && energy[first] < thr) first++;
        while (last > first && energy[last] < thr) last--;
        int start = Math.max(0, first * frame - 800), end = Math.min(n, (last + 1) * frame + 800);
        if (end - start < 1600) { start = 0; end = n; }
        double peak = 0; for (int i = start; i < end; i++) peak = Math.max(peak, Math.abs(y[i]));
        double gain = peak > 0 ? Math.min(4.0, 26000.0 / peak) : 1.0;
        byte[] out = new byte[(end - start) * 2];
        for (int i = start; i < end; i++) {
            int v = (int) Math.round(y[i] * gain);
            v = Math.max(-32767, Math.min(32767, v));
            out[2 * (i - start)] = (byte) v; out[2 * (i - start) + 1] = (byte) (v >> 8);
        }
        return out;
    }

    String cleanTranscript(String t) {
        if (t == null) return "";
        t = t.replaceAll("\\[[^\\]]*\\]", " ").replaceAll("\\([^)]*\\)", " ")
             .replace("♪", " ").replaceAll("\\s+", " ").trim();
        if (t.equals("شكرا لكم") || t.equals("شكراً لكم") || t.equals("اشتركوا في القناة")) return "";
        return t;
    }

    // وضعين للتسميع: سريع (النموذج الحالي، الافتراضي) وأدق (نموذج أكبر بينزل مرة واحدة)
    static final String MODEL = "whisper.bin";
    static final long MODEL_SIZE = 81768585L;
    static final String MODEL_ACC = "whisper-small.bin";
    static final long MODEL_ACC_SIZE = 190085487L;
    static final String MODEL_ACC_URL = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-small-q5_1.bin";

    void updateModeButtons() {
        if (modeFastBtn == null) return;
        int m = tasmeeMode();
        modeFastBtn.setBackground(round(m == 0 ? GOLD : CARD, m == 0 ? 0 : HAIR, 16));
        modeFastBtn.setTextColor(m == 0 ? DARK : TEXT);
        modeAccBtn.setBackground(round(m == 1 ? GOLD : CARD, m == 1 ? 0 : HAIR, 16));
        modeAccBtn.setTextColor(m == 1 ? DARK : TEXT);
    }

    void setTasmeeMode(int m) {
        if (m == tasmeeMode()) { updateModeButtons(); return; }
        if (recording) stopRecording();
        if (m == 1) {
            File f = new File(getFilesDir(), MODEL_ACC);
            if (!f.exists() || f.length() != MODEL_ACC_SIZE) {
                new AlertDialog.Builder(this)
                        .setTitle("وضع أدق - نموذج صوت أكبر")
                        .setMessage("الوضع الأدق بيستخدم نموذج صوت أكبر وأدق، بس أبطأ من السريع. "
                                + "النموذج هينزل مرة واحدة بس بحجم " + MODEL_ACC_SIZE + " بايت (حوالي ١٨١ ميجا) "
                                + "ويتحفظ، وبعدها التسميع الأدق يشتغل بدون نت. الوضع السريع يفضل زي ما هو من غير أي تنزيل.")
                        .setPositiveButton("نزّل النموذج", (d, w) -> downloadAccModel())
                        .setNegativeButton("خليك سريع", null)
                        .show();
                return;
            }
        }
        prefs.edit().putInt("tasmeeMode", m).apply();
        updateModeButtons();
        statusTv.setText(m == 0 ? "الوضع السريع - الكلمة تظهر وانت بتخلّص نطقها وتتأكد بعد الوقفة"
                : "الوضع الأدق - أبطأ شوية بس أدق، الكلمات تتأكد بعد كل وقفة");
        new Thread(() -> { try {
            if (m == 0) loadCtcIfNeeded(); else loadModelIfNeeded();
            modelReady = true;
        } catch (Exception e) { } }).start();
    }

    void downloadAccModel() {
        if (dlRunning) { Toast.makeText(this, "في تنزيل شغال - استنى يخلص", Toast.LENGTH_SHORT).show(); return; }
        dlRunning = true; dlCancel = false;
        statusTv.setText("بينزّل نموذج الوضع الأدق… ٠٪");
        new Thread(() -> {
            File dest = new File(getFilesDir(), MODEL_ACC);
            boolean ok = downloadUrlProgress(MODEL_ACC_URL, dest, (done, totalB) -> {
                int pct = totalB > 0 ? (int) (done * 100 / totalB) : 0;
                runOnUiThread(() -> statusTv.setText("بينزّل نموذج الوضع الأدق… " + pct + "٪ - ما تقفلش التطبيق"));
            });
            runOnUiThread(() -> {
                dlRunning = false;
                if (ok && dest.length() == MODEL_ACC_SIZE) {
                    prefs.edit().putInt("tasmeeMode", 1).apply();
                    updateModeButtons();
                    statusTv.setText("نزل النموذج الأدق - التسميع الأدق بقى شغال بدون نت");
                    new Thread(() -> { try { loadModelIfNeeded(); modelReady = true; } catch (Exception e) { } }).start();
                } else {
                    dest.delete();
                    statusTv.setText("تنزيل النموذج ما كملش - اتأكد من النت وجرّب تاني، والوضع السريع شغال زي ما هو");
                }
            });
        }).start();
    }

    void loadModelIfNeeded() throws Exception {
        synchronized (whisperLock) {
            int m = tasmeeMode();
            if (whisperHandle != 0 && loadedMode == m) return;
            File f;
            if (m == 1) {
                f = new File(getFilesDir(), MODEL_ACC);
                if (!f.exists() || f.length() != MODEL_ACC_SIZE) {
                    // النموذج الأدق مش موجود: ارجع للسريع بدل ما التسميع يقف
                    prefs.edit().putInt("tasmeeMode", 0).apply();
                    runOnUiThread(this::updateModeButtons);
                    m = 0;
                    f = ensureModel();
                }
            } else f = ensureModel();
            if (whisperHandle != 0) {
                try { WhisperJNI.INSTANCE.nativeReleaseModel(whisperHandle); } catch (Exception e) { }
                whisperHandle = 0;
            }
            whisperHandle = WhisperJNI.INSTANCE.nativeLoadModel(f.getAbsolutePath());
            if (whisperHandle == 0) throw new Exception("model");
            loadedMode = m;
        }
    }

    boolean modelAssetPresent() {
        try { String[] l = getAssets().list(""); if (l != null) for (String n : l) if (n.equals(MODEL)) return true; }
        catch (Exception e) { }
        return false;
    }

    synchronized File ensureModel() throws Exception {
        File dataModel = dataFile(MODEL);
        if (dataModel.exists() && dataModel.length() == MODEL_SIZE) return dataModel;
        File dest = new File(getFilesDir(), MODEL);
        if (dest.exists() && dest.length() == MODEL_SIZE) return dest;
        File tmp = new File(getFilesDir(), MODEL + ".tmp");
        InputStream in = openData(MODEL);
        FileOutputStream out = new FileOutputStream(tmp);
        byte[] buf = new byte[262144]; int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        out.flush(); out.close(); in.close();
        if (tmp.length() != MODEL_SIZE) { tmp.delete(); throw new Exception("model-copy"); }
        if (dest.exists()) dest.delete();
        if (!tmp.renameTo(dest)) { tmp.delete(); throw new Exception("model-copy"); }
        return dest;
    }

    void writeWav(File f, byte[] pcm, int sr) throws Exception {
        FileOutputStream out = new FileOutputStream(f);
        int dataLen = pcm.length;
        byte[] h = new byte[44];
        System.arraycopy("RIFF".getBytes("ASCII"), 0, h, 0, 4);
        putInt(h, 4, 36 + dataLen);
        System.arraycopy("WAVEfmt ".getBytes("ASCII"), 0, h, 8, 8);
        putInt(h, 16, 16); putShort(h, 20, 1); putShort(h, 22, 1);
        putInt(h, 24, sr); putInt(h, 28, sr * 2); putShort(h, 32, 2); putShort(h, 34, 16);
        System.arraycopy("data".getBytes("ASCII"), 0, h, 36, 4);
        putInt(h, 40, dataLen);
        out.write(h); out.write(pcm); out.close();
    }
    void putInt(byte[] b, int off, int v) { b[off] = (byte) v; b[off + 1] = (byte) (v >> 8); b[off + 2] = (byte) (v >> 16); b[off + 3] = (byte) (v >> 24); }
    void putShort(byte[] b, int off, int v) { b[off] = (byte) v; b[off + 1] = (byte) (v >> 8); }

    @Override protected void onDestroy() {
        recording = false;
        recGen++; tasmeeGen++;
        stopAudio(); stopTts();
        try { transcribeExec.shutdownNow(); } catch (Exception e) { }
        try { if (toneGen != null) { toneGen.release(); toneGen = null; } } catch (Exception e) { }
        try { if (tts != null) tts.shutdown(); } catch (Exception e) { }
        try { if (recorder != null) { recorder.stop(); recorder.release(); } } catch (Exception e) { }
        super.onDestroy();
    }

    // ===== الأذكار =====
    static final String[][][] ADHKAR = {
        {{"آية الكرسي: ٱللَّهُ لَآ إِلَٰهَ إِلَّا هُوَ ٱلْحَىُّ ٱلْقَيُّومُ ۚ لَا تَأْخُذُهُۥ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُۥ مَا فِى ٱلسَّمَٰوَٰتِ وَمَا فِى ٱلْأَرْضِ ۗ مَن ذَا ٱلَّذِى يَشْفَعُ عِندَهُۥٓ إِلَّا بِإِذْنِهِۦ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَىْءٍ مِّنْ عِلْمِهِۦٓ إِلَّا بِمَا شَآءَ ۚ وَسِعَ كُرْسِيُّهُ ٱلسَّمَٰوَٰتِ وَٱلْأَرْضَ ۖ وَلَا يَـُٔودُهُۥ حِفْظُهُمَا ۚ وَهُوَ ٱلْعَلِىُّ ٱلْعَظِيمُ","1"},{"سيد الاستغفار: اللهم أنت ربي لا إله إلا أنت خلقتني وأنا عبدك وأنا على عهدك ووعدك ما استطعت، أعوذ بك من شر ما صنعت، أبوء لك بنعمتك عليّ، وأبوء بذنبي فاغفر لي، فإنه لا يغفر الذنوب إلا أنت","1"},
         {"سبحان الله وبحمده","100"},{"لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير","10"},
         {"رضيت بالله ربًا وبالإسلام دينًا وبمحمد ﷺ نبيًا","3"},{"بسم الله الذي لا يضر مع اسمه شيء في الأرض ولا في السماء وهو السميع العليم","3"},
         {"اللهم بك أصبحنا وبك أمسينا وبك نحيا وبك نموت وإليك النشور","1"},{"حسبي الله لا إله إلا هو عليه توكلت وهو رب العرش العظيم","7"}},
        {{"آية الكرسي: ٱللَّهُ لَآ إِلَٰهَ إِلَّا هُوَ ٱلْحَىُّ ٱلْقَيُّومُ ۚ لَا تَأْخُذُهُۥ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُۥ مَا فِى ٱلسَّمَٰوَٰتِ وَمَا فِى ٱلْأَرْضِ ۗ مَن ذَا ٱلَّذِى يَشْفَعُ عِندَهُۥٓ إِلَّا بِإِذْنِهِۦ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَىْءٍ مِّنْ عِلْمِهِۦٓ إِلَّا بِمَا شَآءَ ۚ وَسِعَ كُرْسِيُّهُ ٱلسَّمَٰوَٰتِ وَٱلْأَرْضَ ۖ وَلَا يَـُٔودُهُۥ حِفْظُهُمَا ۚ وَهُوَ ٱلْعَلِىُّ ٱلْعَظِيمُ","1"},{"سيد الاستغفار: اللهم أنت ربي لا إله إلا أنت خلقتني وأنا عبدك وأنا على عهدك ووعدك ما استطعت، أعوذ بك من شر ما صنعت، أبوء لك بنعمتك عليّ، وأبوء بذنبي فاغفر لي، فإنه لا يغفر الذنوب إلا أنت","1"},
         {"سبحان الله وبحمده","100"},{"أعوذ بكلمات الله التامات من شر ما خلق","3"},
         {"رضيت بالله ربًا وبالإسلام دينًا وبمحمد ﷺ نبيًا","3"},{"بسم الله الذي لا يضر مع اسمه شيء في الأرض ولا في السماء وهو السميع العليم","3"},
         {"اللهم بك أمسينا وبك أصبحنا وبك نحيا وبك نموت وإليك المصير","1"},{"حسبي الله لا إله إلا هو عليه توكلت وهو رب العرش العظيم","7"}},
        {{"باسمك اللهم أموت وأحيا","1"},{"اللهم قني عذابك يوم تبعث عبادك","3"},
         {"سبحان الله","33"},{"الحمد لله","33"},{"الله أكبر","34"},
         {"آخر آيتين من سورة البقرة","1"},{"سورة الملك","1"},{"سورة الإخلاص والفلق والناس","3"}},
        {{"أستغفر الله","3"},{"اللهم أنت السلام ومنك السلام تباركت يا ذا الجلال والإكرام","1"},
         {"سبحان الله","33"},{"الحمد لله","33"},{"الله أكبر","33"},
         {"لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير","1"},{"آية الكرسي: ٱللَّهُ لَآ إِلَٰهَ إِلَّا هُوَ ٱلْحَىُّ ٱلْقَيُّومُ ۚ لَا تَأْخُذُهُۥ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُۥ مَا فِى ٱلسَّمَٰوَٰتِ وَمَا فِى ٱلْأَرْضِ ۗ مَن ذَا ٱلَّذِى يَشْفَعُ عِندَهُۥٓ إِلَّا بِإِذْنِهِۦ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَىْءٍ مِّنْ عِلْمِهِۦٓ إِلَّا بِمَا شَآءَ ۚ وَسِعَ كُرْسِيُّهُ ٱلسَّمَٰوَٰتِ وَٱلْأَرْضَ ۖ وَلَا يَـُٔودُهُۥ حِفْظُهُمَا ۚ وَهُوَ ٱلْعَلِىُّ ٱلْعَظِيمُ","1"}},
        {{"سبحان الله وبحمده، سبحان الله العظيم","100"},{"أستغفر الله وأتوب إليه","100"},
         {"اللهم صلِّ وسلم على نبينا محمد","100"},{"لا حول ولا قوة إلا بالله","100"},
         {"سبحان الله والحمد لله ولا إله إلا الله والله أكبر","100"}}};
    static final String[] ADHKAR_TITLES = {"الصباح", "المساء", "النوم", "بعد الصلاة", "مسبحة"};


    void buildAdhkar() {
        adhkarPanel.addView(topBar("الأذكار"));
        LinearLayout cats = row();
        cats.setBackground(round(CARD2, HAIR, 20));
        cats.setPadding(dp(4), dp(4), dp(4), dp(4));
        final Button[] catBtns = new Button[ADHKAR_TITLES.length];
        for (int i = 0; i < ADHKAR_TITLES.length; i++) {
            catBtns[i] = btn(ADHKAR_TITLES[i], i == 0 ? GOLD : 0x00000000, i == 0 ? DARK : MUTED);
            catBtns[i].setTextSize(13); catBtns[i].setPadding(dp(2), dp(10), dp(2), dp(10)); weight(catBtns[i], 1f);
            cats.addView(catBtns[i]);
        }
        adhkarPanel.addView(cats);
        final ScrollView sc = new ScrollView(this);
        sc.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        final LinearLayout list = col();
        sc.addView(list);
        adhkarPanel.addView(sc);
        for (int i = 0; i < catBtns.length; i++) {
            final int ci = i;
            catBtns[i].setOnClickListener(v -> {
                for (int j = 0; j < catBtns.length; j++) {
                    catBtns[j].setBackground(round(j == ci ? GOLD : 0x00000000, 0, 16));
                    catBtns[j].setTextColor(j == ci ? DARK : MUTED);
                }
                fillAdhkar(list, ci);
                sc.scrollTo(0, 0);
            });
        }
        fillAdhkar(list, 0);
    }

    void fillAdhkar(LinearLayout list, int cat) {
        list.removeAllViews();
        int idx = 0;
        for (String[] d : ADHKAR[cat]) {
            final int total = Integer.parseInt(d[1]);
            final String countKey = "adhkar_" + cat + "_" + (idx++);
            final int[] left = {Math.max(0, Math.min(total, prefs.getInt(countKey, total)))};
            LinearLayout card = col();
            card.setBackground(round(PANEL, HAIR, 22));
            card.setElevation(dp(1));
            card.setPadding(dp(18), dp(16), dp(18), dp(16));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(2), dp(5), dp(2), dp(5));
            card.setLayoutParams(lp);
            TextView t = tv(d[0], 20, TEXT, false);
            t.setGravity(Gravity.START);
            t.setLineSpacing(dp(5), 1.5f);
            card.addView(t);
            final Button counter = btn(left[0] == 0 ? "خلصت - تقبل الله - دوس تعيد" : "اضغط للعد - باقي " + left[0] + " من " + total, GOLD, DARK);
            counter.setBackground(round(left[0] == 0 ? CARD2 : GOLD, 0, 16));
            if (left[0] == 0) counter.setTextColor(GREEN);
            counter.setOnClickListener(v -> {
                if (left[0] == 0) left[0] = total; // إعادة من الأول
                else left[0]--;
                prefs.edit().putInt(countKey, left[0]).apply();
                if (left[0] == 0) {
                    counter.setText("خلصت - تقبل الله - دوس تعيد");
                    counter.setBackground(round(CARD2, GREEN, 16));
                    counter.setTextColor(GREEN);
                    try { Vibrator vb = (Vibrator) getSystemService(VIBRATOR_SERVICE); if (vb != null) vb.vibrate(80); } catch (Exception e) { }
                } else {
                    counter.setText("اضغط للعد - باقي " + left[0] + " من " + total);
                    counter.setBackground(round(GOLD, 0, 16));
                    counter.setTextColor(DARK);
                }
            });
            card.addView(counter);
            list.addView(card);
        }
    }

    // ===== الإعدادات والألوان =====
    void buildSettings() {
        settingsPanel.addView(topBar("الإعدادات والألوان"));
        ScrollView sc = new ScrollView(this);
        sc.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        LinearLayout body = col();
        sc.addView(body);
        settingsPanel.addView(sc);

        body.addView(sectionTitle("لون صفحة المصحف"));
        LinearLayout[] themeRows = new LinearLayout[(THEME_NAMES.length + 3) / 4];
        for (int r = 0; r < themeRows.length; r++) { themeRows[r] = row(); body.addView(themeRows[r]); }
        final Button[] themeBtns = new Button[THEME_NAMES.length];
        for (int i = 0; i < THEME_NAMES.length; i++) {
            final int ti = i;
            themeBtns[i] = btn(THEME_NAMES[i], THEMES[i][0], THEMES[i][1]);
            themeBtns[i].setTextSize(12); themeBtns[i].setPadding(dp(3), dp(10), dp(3), dp(10)); weight(themeBtns[i], 1f);
            themeBtns[i].setBackground(round(THEMES[i][0], i == theme ? GOLD_L : HAIR, 16));
            themeBtns[i].setOnClickListener(v -> {
                theme = ti; prefs.edit().putInt("theme", theme).apply();
                for (int j = 0; j < themeBtns.length; j++)
                    themeBtns[j].setBackground(round(THEMES[j][0], j == theme ? GOLD_L : HAIR, 16));
                renderPage(false); render();
                Toast.makeText(this, "لون الصفحة: " + THEME_NAMES[ti], Toast.LENGTH_SHORT).show();
            });
            themeRows[i / 4].addView(themeBtns[i]);
        }

        body.addView(sectionTitle("القارئ"));
        final Button[] recBtns = new Button[RECITERS.length];
        LinearLayout[] recRows = new LinearLayout[4];
        for (int r = 0; r < 4; r++) { recRows[r] = row(); body.addView(recRows[r]); }
        for (int i = 0; i < RECITERS.length; i++) {
            final int ri = i;
            recBtns[i] = btn(RECITERS[i], i == reciter() ? GOLD : CARD, i == reciter() ? DARK : TEXT);
            recBtns[i].setTextSize(14); weight(recBtns[i], 1f);
            recBtns[i].setOnClickListener(v -> {
                prefs.edit().putInt("reciter", ri).apply();
                for (int j = 0; j < recBtns.length; j++) {
                    recBtns[j].setBackground(round(j == ri ? GOLD : CARD, j == ri ? 0 : HAIR, 16));
                    recBtns[j].setTextColor(j == ri ? DARK : TEXT);
                }
            });
            recRows[i / 2].addView(recBtns[i]);
        }

        body.addView(sectionTitle("العلامة المرجعية"));
        LinearLayout bmRow = row();
        Button bmSet = btn("علّم على الصفحة الحالية", CARD, GOLD_L); weight(bmSet, 1f);
        Button bmGo = btn("روح للعلامة", CARD, GOLD_L); weight(bmGo, 1f);
        bmRow.addView(bmSet); bmRow.addView(bmGo);
        body.addView(bmRow);
        bmSet.setOnClickListener(v -> toggleBookmark(page));
        bmGo.setOnClickListener(v -> showBookmarks());

        body.addView(sectionTitle("التسميع"));
        Button hideBtn = btn("", CARD, GOLD_L);
        hideBtn.setText(hideMode ? "الكلمات مخفية أثناء التسميع" : "الكلمات ظاهرة أثناء التسميع");
        hideBtn.setOnClickListener(v -> {
            hideMode = !hideMode; prefs.edit().putBoolean("hide", hideMode).apply();
            hideBtn.setText(hideMode ? "الكلمات مخفية أثناء التسميع" : "الكلمات ظاهرة أثناء التسميع");
            render(); updateLabels();
        });
        body.addView(hideBtn);

        body.addView(sectionTitle("عن التطبيق"));
        TextView about = tv("المصحف: مصحف المدينة النبوية بخطوط QCF4 من مجمع الملك فهد لطباعة المصحف الشريف، خط عثمان طه - 604 صفحة، 15 سطر في الصفحة، بنفس تخطيط المطبوع وعناوين السور وعلامات الآيات والأجزاء.\n"
                + "التفسير: التفسير الميسر، شغال بدون نت.\n"
                + "التسميع بيشتغل على التليفون نفسه بدون نت وبيقبل الكلمة الشبيهة وبيعلّم على المنسية بس، "
                + "ومش بيكشف أخطاء التشكيل والتجويد بدقة - دي محتاجة شيخ.\n"
                + "القرّاء التمانية تقدر تسمع منهم الآية أو الصفحة أو السورة. السماع بالنت على طول، والسورة اللي تنزّلها من قسم القرّاء تشتغل بدون نت وهتلاقيها في التنزيلات.", 14, MUTED, false);
        about.setLineSpacing(dp(4), 1.45f);
        about.setPadding(dp(8), dp(4), dp(8), dp(16));
        body.addView(about);
    }

    TextView sectionTitle(String s) {
        TextView t = tv(s, 15, GOLD_L, true);
        fitLine(t, 11, 15);
        t.setGravity(Gravity.START);
        t.setLetterSpacing(0.04f);
        t.setPadding(dp(6), dp(24), dp(6), dp(10));
        return t;
    }
}
