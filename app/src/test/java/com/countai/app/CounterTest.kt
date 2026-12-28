package com.countai.app

import com.countai.app.count.Counter
import com.countai.app.count.Det
import com.countai.app.count.Models
import com.countai.app.count.OrtEngine
import com.countai.app.count.Tiling
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.abs

/**
 * Runs the model the app ships on real photos, through the same Kotlin code the app uses,
 * and compares with what RF-DETR's Python package gives on the same photos.
 */
class CounterTest {
    companion object {
        private val engine by lazy { OrtEngine(File("src/main/assets/${Models.coco.file}").readBytes()) }
        private val counter by lazy { Counter { engine } }

        @JvmStatic @AfterClass fun close() = engine.close()
    }

    private fun photo(name: String): Triple<IntArray, Int, Int> {
        // javax.imageio is in the JVM that runs the test but not in the Android stubs it compiles against.
        val io = Class.forName("javax.imageio.ImageIO")
        val img = io.getMethod("read", java.io.InputStream::class.java).invoke(null, javaClass.getResourceAsStream("/photos/$name")!!)
        val k = img.javaClass
        val w = k.getMethod("getWidth").invoke(img) as Int
        val h = k.getMethod("getHeight").invoke(img) as Int
        val px = k.getMethod("getRGB", Int::class.java, Int::class.java, Int::class.java, Int::class.java, IntArray::class.java, Int::class.java, Int::class.java)
            .invoke(img, 0, 0, w, h, null, 0, w) as IntArray
        return Triple(px, w, h)
    }

    private fun count(name: String, classes: Set<Int>?): List<Det> {
        val (px, w, h) = photo(name)
        return counter.count(px, w, h, Models.coco, classes)
    }

    /** Every detection Python found, at the same place and score, and nothing else. */
    private fun assertMatchesPython(name: String) {
        val ref = javaClass.getResourceAsStream("/photos/reference-int8.json")!!.reader().readText()
        val rows = Regex("\"$name\": \\[(.*?)\\n \\]", RegexOption.DOT_MATCHES_ALL).find(ref)!!.groupValues[1]
            .split("],").map { r -> r.replace(Regex("[\\[\\]\\s]"), "").split(",").map { it.toFloat() } }
        val (_, w, h) = photo(name)
        // Java and Python decode JPEG slightly differently; the int8 model magnifies that a little.
        val tol = 0.005f * maxOf(w, h)
        val got = count(name, null)
        assertEquals("$name: number of detections", rows.size, got.size)
        rows.zip(got).forEach { (r, d) ->
            assertEquals("$name class", r[5].toInt(), d.cls)
            assertTrue("$name centre off by ${abs(r[0] - d.x)},${abs(r[1] - d.y)}", abs(r[0] - d.x) < tol && abs(r[1] - d.y) < tol)
            assertTrue("$name score ${d.score} vs ${r[4]}", abs(r[4] - d.score) < 0.02f)
        }
        println("$name: ${got.size} detections match Python (classes ${got.map { it.cls }})")
    }

    @Test fun busPhotoMatchesPython() = assertMatchesPython("bus.jpg")

    @Test fun footballPhotoMatchesPython() = assertMatchesPython("zidane.jpg")

    @Test fun countsPeopleInRealPhotos() {
        val (_, people) = Models.forTemplate("people")!!
        val bus = count("bus.jpg", people).size
        val zidane = count("zidane.jpg", people).size
        println("People template: bus.jpg = $bus, zidane.jpg = $zidane")
        assertEquals("people visible in bus.jpg", 4, bus)
        assertEquals("people visible in zidane.jpg", 2, zidane)
    }

    @Test fun rebarHasNoModelYet() {
        // Construction -> Rebar ends must not be counted by the COCO model: it has no rebar class.
        assertEquals(null, Models.forTemplate("rebar_ends"))
    }

    @Test fun tilesCoverThePhoto() {
        val tiles = Tiling.plan(1600, 1200, 3)
        val covered = Array(1200) { BooleanArray(1600) }
        tiles.forEach { t -> for (y in t.y until t.y + t.size) for (x in t.x until t.x + t.size) covered[y][x] = true }
        assertTrue("every pixel inside some tile", covered.all { row -> row.all { it } })
        assertTrue("tiles stay inside the photo", tiles.all { it.x + it.size <= 1600 && it.y + it.size <= 1200 })
    }
}
