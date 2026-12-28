package com.countai.app.count

import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/** One counted item, in pixels of the original photo. [x], [y] is the centre. */
data class Det(val x: Float, val y: Float, val w: Float, val h: Float, val score: Float, val cls: Int)

/** Runs a model: takes a normalised CHW image of [size]×[size], returns RF-DETR's raw "dets" and "labels". */
fun interface Engine {
    fun run(chw: FloatArray, size: Int): Pair<FloatArray, FloatArray>
}

/**
 * RF-DETR pre- and post-processing, written to match the rfdetr Python package exactly
 * (checked against its predict() on real photos, see CounterTest).
 */
object Rfdetr {
    private val MEAN = floatArrayOf(0.485f, 0.456f, 0.406f)
    private val STD = floatArrayOf(0.229f, 0.224f, 0.225f)

    /**
     * ARGB pixels -> normalised CHW floats at [size]×[size].
     * Bilinear resize without antialiasing, half-pixel centres, like torch.nn.functional.interpolate(align_corners=False).
     */
    fun preprocess(argb: IntArray, w: Int, h: Int, size: Int): FloatArray {
        val out = FloatArray(3 * size * size)
        val sx = w.toFloat() / size
        val sy = h.toFloat() / size
        val plane = size * size
        for (oy in 0 until size) {
            val fy = max((oy + 0.5f) * sy - 0.5f, 0f)
            val y0 = min(floor(fy).toInt(), h - 1)
            val y1 = min(y0 + 1, h - 1)
            val ly = fy - y0
            for (ox in 0 until size) {
                val fx = max((ox + 0.5f) * sx - 0.5f, 0f)
                val x0 = min(floor(fx).toInt(), w - 1)
                val x1 = min(x0 + 1, w - 1)
                val lx = fx - x0
                val p00 = argb[y0 * w + x0]; val p01 = argb[y0 * w + x1]
                val p10 = argb[y1 * w + x0]; val p11 = argb[y1 * w + x1]
                val o = oy * size + ox
                for (ch in 0 until 3) {
                    val shift = 16 - 8 * ch
                    val a = (p00 shr shift and 0xFF).toFloat(); val b = (p01 shr shift and 0xFF).toFloat()
                    val c = (p10 shr shift and 0xFF).toFloat(); val d = (p11 shr shift and 0xFF).toFloat()
                    val top = a + (b - a) * lx
                    val bot = c + (d - c) * lx
                    val v = (top + (bot - top) * ly) / 255f
                    out[ch * plane + o] = (v - MEAN[ch]) / STD[ch]
                }
            }
        }
        return out
    }

    /**
     * Raw outputs -> detections above [threshold], highest score first.
     * Each query counts once, as its best-scoring class, so one item can't be counted twice under two labels.
     * [classes] limits the result to those class ids (null = all).
     */
    fun decode(
        boxes: FloatArray, logits: FloatArray, numClasses: Int, imgW: Float, imgH: Float,
        threshold: Float, classes: Set<Int>?,
    ): List<Det> {
        val q = boxes.size / 4
        val found = ArrayList<Det>()
        for (i in 0 until q) {
            var best = -1
            var bestLogit = Float.NEGATIVE_INFINITY
            for (k in 0 until numClasses) {
                if (classes != null && k !in classes) continue
                val v = logits[i * numClasses + k]
                if (v > bestLogit) { bestLogit = v; best = k }
            }
            if (best < 0) continue
            val s = 1f / (1f + exp(-bestLogit))
            if (s <= threshold) continue
            found += Det(boxes[i * 4] * imgW, boxes[i * 4 + 1] * imgH, boxes[i * 4 + 2] * imgW, boxes[i * 4 + 3] * imgH, s, best)
        }
        found.sortByDescending { it.score }
        return found
    }

    /**
     * Drops boxes that overlap a higher-scoring box by more than [iou]: the same item found twice.
     * [dets] must be sorted by score, highest first.
     */
    fun dedup(dets: List<Det>, iou: Float): List<Det> {
        val kept = ArrayList<Det>()
        for (d in dets) if (kept.none { iou(it, d) > iou }) kept += d
        return kept
    }

    private fun iou(a: Det, b: Det): Float {
        val ix = min(a.x + a.w / 2, b.x + b.w / 2) - max(a.x - a.w / 2, b.x - b.w / 2)
        val iy = min(a.y + a.h / 2, b.y + b.h / 2) - max(a.y - a.h / 2, b.y - b.h / 2)
        if (ix <= 0 || iy <= 0) return 0f
        val inter = ix * iy
        return inter / (a.w * a.h + b.w * b.h - inter)
    }
}

/** A model the app ships, and how to run it. */
data class ModelSpec(
    val id: String,
    val file: String,
    val resolution: Int,
    val numClasses: Int,
    val threshold: Float,
    /** Detections below this score are drawn as "check me" rings. */
    val unsureBelow: Float,
    /** Boxes overlapping more than this count as one item; 0 = keep all. */
    val dedupIou: Float = 0f,
    /** Most items the model can return for one photo (RF-DETR's queries). A count this close may be short. */
    val limit: Int = 300,
)

/** Which model, and which of its classes, counts each template. Template keys come from Template.key. */
object Models {
    /**
     * RF-DETR Base trained on the Roboflow rebar dataset (depo-rwawy/rebar-bixqx v6), 50 epochs, int8.
     * That dataset labels many bars 2-4 times, so the model sometimes boxes one bar twice: dedupIou removes those.
     * Threshold and dedupIou were chosen on the validation photos (see training/README.md).
     */
    val rebar = ModelSpec("rebar", "models/rebar-rfdetr-base-int8.onnx", 560, 3, threshold = 0.5f, unsureBelow = 0.7f, dedupIou = 0.5f)

    val byTemplate: Map<String, Pair<ModelSpec, Set<Int>?>> = mapOf(
        "rebar_ends" to (rebar to null),
    )

    fun forTemplate(key: String) = byTemplate[key]
}

/**
 * Counts one photo with one model, in a single pass over the whole photo, the way the model was trained.
 * (Cutting the photo into tiles enlarges the items and the model then miscounts; see training/README.md.)
 * Pure Kotlin, so it runs in unit tests too.
 */
class Counter(private val engines: (ModelSpec) -> Engine) {
    /** Boxes the model returned for the last photo, before duplicates were removed. */
    var lastRaw = 0
        private set

    fun count(argb: IntArray, w: Int, h: Int, spec: ModelSpec, classes: Set<Int>?): List<Det> {
        val (boxes, logits) = engines(spec).run(Rfdetr.preprocess(argb, w, h, spec.resolution), spec.resolution)
        val dets = Rfdetr.decode(boxes, logits, spec.numClasses, w.toFloat(), h.toFloat(), spec.threshold, classes)
        lastRaw = dets.size
        return if (spec.dedupIou > 0f) Rfdetr.dedup(dets, spec.dedupIou) else dets
    }
}
