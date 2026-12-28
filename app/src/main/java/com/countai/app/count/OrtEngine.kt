package com.countai.app.count

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import java.nio.FloatBuffer

/** RF-DETR through ONNX Runtime. The same class runs on the phone and in JVM unit tests. */
class OrtEngine(modelBytes: ByteArray) : Engine, AutoCloseable {
    private val env = OrtEnvironment.getEnvironment()
    private val session: OrtSession = env.createSession(modelBytes, OrtSession.SessionOptions())

    override fun run(chw: FloatArray, size: Int): Pair<FloatArray, FloatArray> {
        OnnxTensor.createTensor(env, FloatBuffer.wrap(chw), longArrayOf(1, 3, size.toLong(), size.toLong())).use { input ->
            session.run(mapOf("input" to input)).use { out ->
                val dets = (out.get("dets").get() as OnnxTensor).floatBuffer
                val labels = (out.get("labels").get() as OnnxTensor).floatBuffer
                return FloatArray(dets.remaining()).also { dets.get(it) } to FloatArray(labels.remaining()).also { labels.get(it) }
            }
        }
    }

    override fun close() = session.close()
}
