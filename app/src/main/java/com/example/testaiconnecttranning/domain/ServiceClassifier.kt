package com.example.testaiconnecttranning.domain

interface ServiceClassifier: AutoCloseable {

    fun classifier(text: String) : Pair<String, Float>?

}