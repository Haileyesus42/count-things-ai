package com.countai.app.count

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.exifinterface.media.ExifInterface
import com.countai.app.data.Template
import com.countai.app.data.Templates
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max

/** The photo being counted, what the model found, and the user's corrections. One at a time. */
object CountSession {
    enum class Status { IDLE, RUNNING, DONE, NO_MODEL, NOTHING_FOUND, ERROR }

    var status by mutableStateOf(Status.IDLE)
    /** Progress while RUNNING: 0 opening photo, 1 loading model, 2 counting, 3 done. */
    var step by mutableIntStateOf(0)
    var photo by mutableStateOf<ImageBitmap?>(null)
    /** What was counted: the chosen template, or the one Auto settled on. */
    var counted by mutableStateOf<Template?>(null)
    var spec by mutableStateOf<ModelSpec?>(null)
    var millis by mutableLongStateOf(0L)
    var error by mutableStateOf<String?>(null)
    val dets = mutableStateListOf<Det>()

    /** Corrections, in photo pixels: indices into [dets] the user removed, and marks they added. */
    val removed = mutableStateListOf<Int>()
    val added = mutableStateListOf<Offset>()

    val total: Int get() = dets.size - removed.size + added.size
    fun unsure(i: Int): Boolean = spec?.let { dets[i].score < it.unsureBelow } ?: false
    val unsureCount: Int get() = dets.indices.count { unsure(it) && it !in removed }
    /** The model returned (almost) as many as it can for one photo, so there may be more than it marked. */
    val atLimit: Boolean get() = spec?.let { raw >= it.limit - 5 } ?: false
    /** Boxes before duplicate removal: what tells whether the model ran out of room. */
    var raw by mutableIntStateOf(0)

    private var job: Job? = null
    /** Lives as long as the app, so counting carries on while the screen changes. */
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val engines = HashMap<String, OrtEngine>()

    fun cancel() {
        job?.cancel()
        status = Status.IDLE
    }

    fun resetCorrections() {
        removed.clear()
        added.clear()
    }

    /** Opens the photo at [uri] and counts it with the template chosen in [Templates]. */
    fun start(context: Context, uri: Uri) {
        job?.cancel()
        status = Status.RUNNING
        step = 0
        error = null
        dets.clear()
        raw = 0
        resetCorrections()
        photo = null
        counted = null
        spec = null
        val app = context.applicationContext
        job = scope.launch {
            try {
                val bmp = withContext(Dispatchers.IO) { loadPhoto(app, uri) }
                photo = bmp.asImageBitmap()
                val result = withContext(Dispatchers.Default) {
                    val w = bmp.width
                    val h = bmp.height
                    val px = IntArray(w * h).also { bmp.getPixels(it, 0, w, 0, 0, w, h) }
                    count(px, w, h) { name -> app.assets.open(name).use { it.readBytes() } }
                }
                if (result == null) {
                    counted = Templates.selected
                    spec = null
                    status = Status.NO_MODEL
                    return@launch
                }
                dets.addAll(result.dets)
                raw = result.raw
                status = if (result.dets.isEmpty()) Status.NOTHING_FOUND else Status.DONE
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Throwable) {
                error = e.message ?: e.javaClass.simpleName
                status = Status.ERROR
            }
        }
    }

    class Result(val template: Template, val spec: ModelSpec, val dets: List<Det>, val raw: Int = dets.size)

    /**
     * Counts pixels with the chosen template's model. Auto tries every template in the chosen job that has a model
     * and keeps the one that found the most.
     * Returns null when the chosen template has no model yet. Also used by tests, with a file-backed [read].
     */
    fun count(px: IntArray, w: Int, h: Int, read: (String) -> ByteArray): Result? {
        val chosen = Templates.selected
        val candidates: List<Template> = if (chosen == Templates.auto) {
            // Only templates of the chosen job: Auto never counts things from another job.
            Templates.byCategory[Templates.category.intValue].filter { Models.forTemplate(it.key) != null }
        } else {
            listOf(chosen).filter { Models.forTemplate(it.key) != null }
        }
        if (candidates.isEmpty()) return null
        step = 1
        val counter = Counter { s -> engines.getOrPut(s.id) { OrtEngine(read(s.file)) } }
        step = 2
        val t0 = System.nanoTime()
        // One pass per model over all classes, then each template takes its own classes.
        val perModel = candidates.map { Models.forTemplate(it.key)!!.first }.distinct()
            .associateWith { s -> counter.count(px, w, h, s, null) to counter.lastRaw }
        val best = candidates.map { t ->
            val (s, classes) = Models.forTemplate(t.key)!!
            val (found, raw) = perModel.getValue(s)
            Result(t, s, found.filter { classes == null || it.cls in classes }, raw)
        }.maxBy { it.dets.size }.let { r ->
            // Auto that found nothing must not claim it was looking for one particular thing.
            if (r.dets.isEmpty() && chosen == Templates.auto) Result(Templates.auto, r.spec, r.dets, r.raw) else r
        }
        millis = (System.nanoTime() - t0) / 1_000_000
        counted = best.template
        spec = best.spec
        step = 3
        return best
    }

    /** Decodes, turns upright from EXIF, and shrinks to at most 1600 px on the long side. */
    private fun loadPhoto(context: Context, uri: Uri): Bitmap {
        val cr = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        cr.openInputStream(uri)!!.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 1600) sample *= 2
        val raw = cr.openInputStream(uri)!!.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample; inPreferredConfig = Bitmap.Config.ARGB_8888 })
        } ?: error("This photo can't be opened")
        val rotation = cr.openInputStream(uri)!!.use { ExifInterface(it).rotationDegrees }
        val scale = minOf(1f, 1600f / max(raw.width, raw.height))
        if (rotation == 0 && scale == 1f) return raw
        val m = Matrix().apply { postRotate(rotation.toFloat()); postScale(scale, scale) }
        return Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, true)
    }

    /** For screenshot tests: show a photo and detections without running a coroutine. */
    fun showForTest(image: ImageBitmap, result: Result?) {
        photo = image
        dets.clear()
        resetCorrections()
        if (result == null) {
            counted = Templates.selected; spec = null; status = Status.NO_MODEL
        } else {
            counted = result.template; spec = result.spec; dets.addAll(result.dets); raw = result.raw
            status = if (result.dets.isEmpty()) Status.NOTHING_FOUND else Status.DONE
        }
    }
}
