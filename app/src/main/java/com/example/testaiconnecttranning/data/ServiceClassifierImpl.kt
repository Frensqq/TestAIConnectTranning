package com.example.testaiconnecttranning.data

import android.content.Context
import com.example.testaiconnecttranning.domain.ServiceClassifier
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder

class ServiceClassifierImpl(context: Context): ServiceClassifier {


    val interpreter: Interpreter
    val labels: List<String>

    val preprocessor = TextProcessor(context)


    init {
        val modelByte = context.assets.open("model.tflite")
            .use { it.readBytes() }

        val modelBuffer = ByteBuffer.allocateDirect(modelByte.size)
            .order(ByteOrder.nativeOrder())
            .apply {
                put(modelByte)
                rewind()
            }

        interpreter = Interpreter(modelBuffer)


        labels = context.assets.open("labels.txt")
            .bufferedReader()
            .readLines()
    }


    override fun classifier(text: String): Pair<String, Float>? {
        if (text.isBlank()) return null

        val input = preprocessor.processor(text)
        val outputSize = interpreter.getOutputTensor(0).shape().last()
        val output = Array(1){ FloatArray(outputSize) }

        interpreter.run(input, output)

        val probabilities = output[0]
        val maxIndex = probabilities.indices.maxByOrNull {
            probabilities[it]
        }?: return null
        val probability = probabilities[maxIndex]

        if (probability < 0.6f) return null

        return labels[maxIndex] to probability
    }

    override fun close() {
        interpreter.close()
    }
}