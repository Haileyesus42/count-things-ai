package com.countai.app

import com.countai.app.count.Counter
import com.countai.app.count.Det
import com.countai.app.count.Models
import com.countai.app.count.OrtEngine
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.abs

/**
 * Runs the rebar model the app ships on real rebar photos, through the same Kotlin code the app uses.
 * Checks it against RF-DETR run from Python on the same photos, and against the photos' real bar counts.
 */
class CounterTest {
    companion object {
        private val engine by lazy { OrtEngine(File("src/main/assets/${Models.rebar.file}").readBytes()) }
        private val counter by lazy { Counter { engine } }

        @JvmStatic @AfterClass fun close() = engine.close()
    }

    private fun resource(name: String) = javaClass.getResourceAsStream("/photos/$name")!!

    private fun photo(name: String): Triple<IntArray, Int, Int> {
        // javax.imageio is in the JVM that runs the test but not in the Android stubs it compiles against.
        val img = Class.forName("javax.imageio.ImageIO").getMethod("read", java.io.InputStream::class.java).invoke(null, resource(name))
        val k = img.javaClass
        val w = k.getMethod("getWidth").invoke(img) as Int
        val h = k.getMethod("getHeight").invoke(img) as Int
        val px = k.getMethod("getRGB", Int::class.java, Int::class.java, Int::class.java, Int::class.java, IntArray::class.java, Int::class.java, Int::class.java)
            .invoke(img, 0, 0, w, h, null, 0, w) as IntArray
        return Triple(px, w, h)
    }

    private fun count(name: String): List<Det> {
        val (px, w, h) = photo(name)
        return counter.count(px, w, h, Models.rebar, null)
    }

    /** "bars" from rebar-truth.json: distinct labelled boxes (the dataset repeats many labels). */
    private fun realBars(name: String): Int =
        Regex("\"$name\": \\{\\s*\"bars\": (\\d+)").find(resource("rebar-truth.json").reader().readText())!!.groupValues[1].toInt()

    private fun pythonDets(name: String): List<List<Float>> {
        val json = resource("reference-rebar.json").reader().readText()
        val block = Regex("\"$name\": \\{\"before_dedup\": \\d+, \"dets\": \\[(.*?)\\]\\]\\}").find(json)!!.groupValues[1] + "]"
        return Regex("\\[([^\\[\\]]+)\\]").findAll(block).map { m -> m.groupValues[1].split(",").map { it.trim().toFloat() } }.toList()
    }

    private fun assertMatchesPython(name: String) {
        val want = pythonDets(name)
        val got = count(name)
        val (_, w, h) = photo(name)
        val tol = 0.005f * maxOf(w, h)
        assertTrue("$name: Kotlin ${got.size} vs Python ${want.size}", abs(got.size - want.size) <= maxOf(1, want.size / 100))
        // Every Python box has a Kotlin box at the same place.
        val missing = want.count { p -> got.none { abs(it.x - p[0]) < tol && abs(it.y - p[1]) < tol } }
        assertTrue("$name: $missing of ${want.size} Python boxes have no Kotlin box nearby", missing <= maxOf(1, want.size / 100))
        println("$name: Kotlin ${got.size}, Python ${want.size}, real ${realBars(name)}")
    }

    @Test fun smallBundleMatchesPython() = assertMatchesPython("rebar-low.png")
    @Test fun mediumBundleMatchesPython() = assertMatchesPython("rebar-mid.png")
    @Test fun largeBundleMatchesPython() = assertMatchesPython("rebar-high.png")

    /** Accuracy on real photos, as measured when this model was added. A drop means something broke. */
    @Test fun countsRealRebarBundles() {
        val results = listOf("rebar-low.png", "rebar-mid.png", "rebar-high.png").map { it to (count(it).size to realBars(it)) }
        results.forEach { (f, r) -> println("$f: counted ${r.first}, real ${r.second}") }
        val (low, mid, high) = results.map { it.second }
        assertEquals("46-bar bundle", low.second, low.first)
        assertTrue("247-bar bundle within 2%: ${mid.first}", abs(mid.first - mid.second) <= 0.02 * mid.second)
        assertTrue("272-bar bundle within 5%: ${high.first}", abs(high.first - high.second) <= 0.05 * high.second)
    }

    @Test fun onlyRebarHasAModel() {
        assertEquals(setOf("rebar_ends"), Models.byTemplate.keys)
    }
}
