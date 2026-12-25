package com.example.testaiconnecttranning.data

import android.content.Context

class TextProcessor(context: Context) {

    private val vocab:Map<String, Int> = context.assets
        .open("vocab.txt")
        .bufferedReader()
        .useLines { line->
            line.mapIndexed { index, string ->
                string to index
            }.toMap()
        }

    fun processor(text: String): Array<IntArray>{

        val tokens = text
            .lowercase()
            .replace('ё','е')
            .split(Regex("[^а-яa-z0-9]+"))
            .filter { it.isNotEmpty() }
            .map{it.take(5)}

        val indexes = tokens.map {
            vocab[it]?: 1
        }.take(32)

        val output = IntArray(32)

        indexes.forEachIndexed { index, i ->
            output[index] = i
        }

        return arrayOf(output)
    }




}