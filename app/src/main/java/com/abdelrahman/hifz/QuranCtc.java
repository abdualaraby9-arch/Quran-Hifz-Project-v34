package com.abdelrahman.hifz;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;

import java.io.File;
import java.nio.FloatBuffer;
import java.nio.LongBuffer;
import java.util.HashMap;
import java.util.Map;

// نموذج تعرف صوت متخصص في تلاوة القرآن (Conformer-CTC، ٣٣ مليون معامل، int8)
// بيكتب حروف عربية من غير تشكيل. الفك سريع جدًا فبيتعاد على الجزء الحالي
// كل ٣٠٠ مللي ثانية أثناء الكلام، فالكلمة تظهر وهو بيخلّص نطقها.
public class QuranCtc {
    static final String[] TOKENS = {"", "ء", "ا", "ب", "ت", "ث", "ج", "ح", "خ", "د", "ذ", "ر",
            "ز", "س", "ش", "ص", "ض", "ط", "ظ", "ع", "غ", "ف", "ق", "ك", "ل", "م", "ن", "ه",
            "و", "ي", " "};
    static final int SR = 16000, FRAME_LEN = 400, FRAME_SHIFT = 160, FFT_SIZE = 512, NUM_BINS = 80;

    OrtEnvironment env;
    OrtSession session;
    final float[] window = new float[FRAME_LEN];
    // مرشحات ميل متناثرة: بداية ونهاية وأوزان كل مرشح
    final int[] melStart = new int[NUM_BINS], melEnd = new int[NUM_BINS];
    final float[][] melWeights = new float[NUM_BINS][];

    public QuranCtc(File modelFile) throws Exception {
        env = OrtEnvironment.getEnvironment();
        OrtSession.SessionOptions opts = new OrtSession.SessionOptions();
        int threads = Math.min(4, Math.max(2, Runtime.getRuntime().availableProcessors() / 2));
        opts.setIntraOpNumThreads(threads);
        opts.setInterOpNumThreads(1);
        opts.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT);
        session = env.createSession(modelFile.getAbsolutePath(), opts);
        for (int n = 0; n < FRAME_LEN; n++)
            window[n] = (float) Math.pow(0.5 - 0.5 * Math.cos(2 * Math.PI * n / (FRAME_LEN - 1)), 0.85);
        buildMel();
    }

    static double melScale(double f) { return 1127.0 * Math.log(1.0 + f / 700.0); }

    void buildMel() {
        double melLow = melScale(20.0), melHigh = melScale(7600.0);
        int[] bins = new int[NUM_BINS + 2];
        for (int i = 0; i < bins.length; i++) {
            double mel = melLow + (melHigh - melLow) * i / (NUM_BINS + 1);
            double freq = 700.0 * (Math.exp(mel / 1127.0) - 1.0);
            bins[i] = (int) Math.floor((FFT_SIZE + 1) * freq / SR);
        }
        for (int j = 0; j < NUM_BINS; j++) {
            int left = bins[j], center = bins[j + 1], right = bins[j + 2];
            melStart[j] = left; melEnd[j] = right;
            melWeights[j] = new float[Math.max(0, right - left)];
            for (int i = left; i < center; i++)
                if (center > left) melWeights[j][i - left] = (float) (i - left) / (center - left);
            for (int i = center; i < right; i++)
                if (right > center) melWeights[j][i - left] = (float) (right - i) / (right - center);
        }
    }

    // خصائص fbank على طريقة Kaldi: نافذة povey، إزالة DC، تأكيد مسبق ٠.٩٧، لوغاريتم
    // بفرات معاد استخدامها (الدوال متزامنة على النموذج فمفيش سباق)
    float[] featsBuf = new float[0];
    final float[] frameBuf = new float[FRAME_LEN];
    final float[] reBuf = new float[FFT_SIZE], imBuf = new float[FFT_SIZE];
    final float[] powerBuf = new float[FFT_SIZE / 2 + 1];

    float[] fbank(short[] samples, int count) {
        int numFrames = count > 0 ? 1 + (count - 1) / FRAME_SHIFT : 0;
        if (featsBuf.length < numFrames * NUM_BINS)
            featsBuf = new float[numFrames * NUM_BINS];
        float[] out = featsBuf;
        float[] frame = frameBuf;
        float[] re = reBuf, im = imBuf;
        float[] power = powerBuf;
        int pad = FRAME_LEN / 2;
        for (int f = 0; f < numFrames; f++) {
            int start = f * FRAME_SHIFT - pad;
            double mean = 0;
            for (int i = 0; i < FRAME_LEN; i++) {
                int idx = start + i;
                float v = (idx >= 0 && idx < count) ? samples[idx] / 32768f : 0f;
                frame[i] = v; mean += v;
            }
            mean /= FRAME_LEN;
            float prev = frame[0] - (float) mean;
            frame[0] = prev - 0.97f * prev;
            for (int i = 1; i < FRAME_LEN; i++) {
                float cur = frame[i] - (float) mean;
                frame[i] = cur - 0.97f * prev;
                prev = cur;
            }
            for (int i = 0; i < FFT_SIZE; i++) {
                re[i] = i < FRAME_LEN ? frame[i] * window[i] : 0f;
                im[i] = 0f;
            }
            fft(re, im);
            for (int i = 0; i < power.length; i++) power[i] = re[i] * re[i] + im[i] * im[i];
            for (int j = 0; j < NUM_BINS; j++) {
                double sum = 0;
                float[] w = melWeights[j];
                for (int i = 0; i < w.length; i++) sum += w[i] * power[melStart[j] + i];
                out[f * NUM_BINS + j] = (float) Math.log(Math.max(sum, 1e-10));
            }
        }
        return out;
    }

    static void fft(float[] re, float[] im) {
        int n = re.length;
        for (int i = 1, j = 0; i < n; i++) {
            int bit = n >> 1;
            for (; (j & bit) != 0; bit >>= 1) j ^= bit;
            j ^= bit;
            if (i < j) {
                float t = re[i]; re[i] = re[j]; re[j] = t;
                t = im[i]; im[i] = im[j]; im[j] = t;
            }
        }
        for (int len = 2; len <= n; len <<= 1) {
            double ang = -2 * Math.PI / len;
            float wr = (float) Math.cos(ang), wi = (float) Math.sin(ang);
            for (int i = 0; i < n; i += len) {
                float cwr = 1f, cwi = 0f;
                for (int k = 0; k < len / 2; k++) {
                    int u = i + k, v = u + len / 2;
                    float vr = re[v] * cwr - im[v] * cwi;
                    float vi = re[v] * cwi + im[v] * cwr;
                    re[v] = re[u] - vr; im[v] = im[u] - vi;
                    re[u] += vr; im[u] += vi;
                    float nwr = cwr * wr - cwi * wi;
                    cwi = cwr * wi + cwi * wr; cwr = nwr;
                }
            }
        }
    }

    // تسخين النموذج قبل الميكروفون: أول فك على الهاتف بيبقى أبطأ،
    // فبنفك صمت بنفس شكل نافذة التسميع (٢٫٨ث + ٠٫٣٥ث) في الخلفية
    public synchronized void warmup() {
        try { transcribeTimed(new short[50400], 50400); } catch (Exception e) { }
    }

    // فك CTC مع توقيت وثقة كل كلمة: كل سطر {بداية، نهاية، كلمة، ثقة}
    // الثقة = متوسط احتمال الحرف الأقوى على كل إطارات حروف الكلمة؛
    // في صوته التلاوة الصح حوالين ٠.٩٣+ والشرح المشوش غالبًا تحت ٠.٨٧
    public synchronized java.util.List<String[]> transcribeTimed(short[] samples, int count) throws Exception {
        java.util.List<String[]> words = new java.util.ArrayList<>();
        if (count < 1600) return words;
        float[] feats = fbank(samples, count);
        int numFrames = count > 0 ? 1 + (count - 1) / FRAME_SHIFT : 0;
        Map<String, OnnxTensor> inputs = new HashMap<>();
        OnnxTensor x = OnnxTensor.createTensor(env,
                FloatBuffer.wrap(feats, 0, numFrames * NUM_BINS),
                new long[]{1, numFrames, NUM_BINS});
        OnnxTensor lens = OnnxTensor.createTensor(env, LongBuffer.wrap(new long[]{numFrames}),
                new long[]{1});
        inputs.put("x", x);
        inputs.put("x_lens", lens);
        try (OrtSession.Result result = session.run(inputs)) {
            // قراءة المخرجات من FloatBuffer مباشرة من غير نسخ مصفوفة كاملة
            OnnxTensor outT = (OnnxTensor) result.get(0);
            long[] shape = outT.getInfo().getShape();
            int outFrames = shape.length > 1 ? (int) shape[1] : 0;
            int vocab = shape.length > 2 ? (int) shape[2] : TOKENS.length;
            FloatBuffer lp = outT.getFloatBuffer();
            double secPerFrame = outFrames > 0 ? (count / (double) SR) / outFrames : 0.04;
            int prev = -1;
            StringBuilder cur = new StringBuilder();
            double curStart = 0, confSum = 0; int confN = 0, lastLetter = 0;
            for (int f = 0; f < outFrames; f++) {
                int base = f * vocab;
                int best = 0;
                float bestV = lp.get(base);
                for (int i = 1; i < vocab; i++) {
                    float v = lp.get(base + i);
                    if (v > bestV) { bestV = v; best = i; }
                }
                // الثقة على كل إطارات حروف الكلمة (بما فيها التكرار)،
                // مش أول إطار لكل حرف بس: كلمة الشرح المشوشة ثقتها
                // بتنزل بوضوح عن كلمة التلاوة الصح
                if (cur.length() > 0 && best != 0 && best != TOKENS.length - 1
                        && best < TOKENS.length) {
                    confSum += Math.exp(bestV); confN++; lastLetter = f;
                }
                if (best != prev && best < TOKENS.length) {
                    String tok = TOKENS[best];
                    if (tok.equals(" ")) {
                        if (cur.length() > 0) {
                            // نهاية الكلمة عند آخر حرف + هامش، مش عند
                            // المسافة بعد وقفة/مد طويل يضخّم مدتها
                            double end = Math.min(f * secPerFrame,
                                    (lastLetter + 1) * secPerFrame + 0.24);
                            words.add(new String[]{String.valueOf(curStart),
                                    String.valueOf(end), cur.toString(),
                                    String.valueOf(confN > 0 ? confSum / confN : 0)});
                            cur.setLength(0); confSum = 0; confN = 0;
                        }
                    } else if (!tok.isEmpty()) {
                        if (cur.length() == 0) {
                            curStart = f * secPerFrame;
                            confSum = Math.exp(bestV); confN = 1; lastLetter = f;
                        }
                        cur.append(tok);
                    }
                }
                prev = best;
            }
            if (cur.length() > 0) {
                double end = Math.min(outFrames * secPerFrame,
                        (lastLetter + 1) * secPerFrame + 0.24);
                words.add(new String[]{String.valueOf(curStart),
                        String.valueOf(end), cur.toString(),
                        String.valueOf(confN > 0 ? confSum / confN : 0)});
            }
        } finally {
            x.close(); lens.close();
        }
        return words;
    }

    // فك CTC جشع: يرجع النص بالحروف العربية من غير تشكيل
    public synchronized String transcribe(short[] samples, int count) throws Exception {
        if (count < 1600) return "";
        float[] feats = fbank(samples, count);
        int numFrames = count > 0 ? 1 + (count - 1) / FRAME_SHIFT : 0;
        Map<String, OnnxTensor> inputs = new HashMap<>();
        OnnxTensor x = OnnxTensor.createTensor(env,
                FloatBuffer.wrap(feats, 0, numFrames * NUM_BINS),
                new long[]{1, numFrames, NUM_BINS});
        OnnxTensor lens = OnnxTensor.createTensor(env, LongBuffer.wrap(new long[]{numFrames}),
                new long[]{1});
        inputs.put("x", x);
        inputs.put("x_lens", lens);
        StringBuilder sb = new StringBuilder();
        try (OrtSession.Result result = session.run(inputs)) {
            OnnxTensor outT = (OnnxTensor) result.get(0);
            long[] shape = outT.getInfo().getShape();
            int outFrames = shape.length > 1 ? (int) shape[1] : 0;
            int vocab = shape.length > 2 ? (int) shape[2] : TOKENS.length;
            FloatBuffer lp = outT.getFloatBuffer();
            int prev = -1;
            for (int f = 0; f < outFrames; f++) {
                int base = f * vocab;
                int best = 0;
                float bestV = lp.get(base);
                for (int i = 1; i < vocab; i++) {
                    float v = lp.get(base + i);
                    if (v > bestV) { bestV = v; best = i; }
                }
                if (best != prev && best != 0 && best < TOKENS.length) sb.append(TOKENS[best]);
                prev = best;
            }
        } finally {
            x.close(); lens.close();
        }
        return sb.toString().trim();
    }
}
