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
     * Raw outputs -> detections above [threshold], highest score first, at most [maxDets].
     * Like rfdetr's PostProcess: sigmoid over every (query, class) pair, so one query can count for two classes.
     * [classes] limits the result to those class ids (null = all).
     */
    fun decode(
        boxes: FloatArray, logits: FloatArray, numClasses: Int, imgW: Float, imgH: Float,
        threshold: Float, classes: Set<Int>?, maxDets: Int = 300,
    ): List<Det> {
        val q = boxes.size / 4
        val found = ArrayList<Det>()
        for (i in 0 until q) {
            for (k in 0 until numClasses) {
                if (classes != null && k !in classes) continue
                val s = 1f / (1f + exp(-logits[i * numClasses + k]))
                if (s <= threshold) continue
                found += Det(boxes[i * 4] * imgW, boxes[i * 4 + 1] * imgH, boxes[i * 4 + 2] * imgW, boxes[i * 4 + 3] * imgH, s, k)
            }
        }
        found.sortByDescending { it.score }
        return if (found.size > maxDets) found.subList(0, maxDets) else found
    }
}

/** A square crop of the photo, in photo pixels. */
data class Tile(val x: Int, val y: Int, val size: Int)

object Tiling {
    /**
     * Square tiles covering a [w]×[h] photo, [grid] across the short side, overlapping by [overlap].
     * grid = 1 means one centre-free pass over the whole photo (no tiling).
     */
    fun plan(w: Int, h: Int, grid: Int, overlap: Float = 0.2f): List<Tile> {
        if (grid <= 1) return listOf(Tile(0, 0, -1))
        val short = min(w, h)
        val size = (short / (grid - (grid - 1) * overlap)).toInt().coerceAtLeast(1)
        fun starts(len: Int): List<Int> {
            val n = maxOf(1, Math.ceil(((len - size) / (size * (1 - overlap))).toDouble()).toInt() + 1)
            return if (n == 1) listOf(max(0, (len - size) / 2)) else (0 until n).map { ((len - size).toFloat() * it / (n - 1)).toInt() }
        }
        return starts(h).flatMap { y -> starts(w).map { x -> Tile(x, y, size) } }
    }

    /**
     * Joins detections from overlapping tiles: of two boxes of one class overlapping more than [iou], keep the
     * higher score. Within one tile the model already gives one box per item.
     */
    fun merge(dets: List<Det>, iou: Float = 0.5f): List<Det> {
        val sorted = dets.sortedByDescending { it.score }
        val kept = ArrayList<Det>()
        for (d in sorted) if (kept.none { it.cls == d.cls && iou(it, d) > iou }) kept += d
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
    /** Tiles across the short side; 1 = whole photo in one pass. Dense bundles need more than 300 per photo. */
    val grid: Int = 1,
)

/** Which model, and which of its classes, counts each template. Template keys come from Template.key. */
object Models {
    val coco = ModelSpec("coco", "models/rfdetr-nano-coco-int8.onnx", 384, 91, threshold = 0.5f, unsureBelow = 0.7f)

    /** COCO class ids, as RF-DETR numbers them. */
    val byTemplate: Map<String, Pair<ModelSpec, Set<Int>?>> = mapOf(
        "people" to (coco to setOf(1)),
        "bottles" to (coco to setOf(44)),
        "bottles_and_vials" to (coco to setOf(44)),
        "chairs" to (coco to setOf(62)),
        "chickens" to (coco to setOf(16)),
        "chicks" to (coco to setOf(16)),
        "sheep_and_goats" to (coco to setOf(20)),
        "cattle" to (coco to setOf(21)),
        "fruit" to (coco to setOf(52, 53, 55)),
        // "rebar_ends" to (rebar to null)  <- add when the trained rebar model is in assets/models
    )

    fun forTemplate(key: String) = byTemplate[key]
}

/** Counts one photo with one model: tiles, runs, decodes, merges. Pure Kotlin, so it runs in unit tests too. */
class Counter(private val engines: (ModelSpec) -> Engine) {
    fun count(argb: IntArray, w: Int, h: Int, spec: ModelSpec, classes: Set<Int>?): List<Det> {
        val engine = engines(spec)
        val all = ArrayList<Det>()
        for (t in Tiling.plan(w, h, spec.grid)) {
            val (px, tw, th, ox, oy) = if (t.size < 0) {
                Crop(argb, w, h, 0, 0)
            } else {
                val crop = IntArray(t.size * t.size)
                for (y in 0 until t.size) System.arraycopy(argb, (t.y + y) * w + t.x, crop, y * t.size, t.size)
                Crop(crop, t.size, t.size, t.x, t.y)
            }
            val (boxes, logits) = engine.run(Rfdetr.preprocess(px, tw, th, spec.resolution), spec.resolution)
            Rfdetr.decode(boxes, logits, spec.numClasses, tw.toFloat(), th.toFloat(), spec.threshold, classes)
                .mapTo(all) { it.copy(x = it.x + ox, y = it.y + oy) }
        }
        return if (spec.grid > 1) Tiling.merge(all) else all
    }

    private data class Crop(val px: IntArray, val w: Int, val h: Int, val ox: Int, val oy: Int)
}
