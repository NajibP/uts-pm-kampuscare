package com.example.kampuscare.ui

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity

/** Mencatat lifecycle ke Logcat. Filter Logcat: tag:KampusCareLifecycle */
abstract class LifecycleLogActivity : AppCompatActivity() {
    private fun log(event: String) {
        Log.d("KampusCareLifecycle", "${javaClass.simpleName}: $event")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        log("onCreate (state tersimpan: ${savedInstanceState != null})")
    }

    override fun onStart() { super.onStart(); log("onStart") }
    override fun onResume() { super.onResume(); log("onResume") }
    override fun onPause() { log("onPause"); super.onPause() }
    override fun onStop() { log("onStop"); super.onStop() }
    override fun onRestart() { super.onRestart(); log("onRestart") }
    override fun onDestroy() { log("onDestroy"); super.onDestroy() }

    override fun onSaveInstanceState(outState: Bundle) {
        log("onSaveInstanceState")
        super.onSaveInstanceState(outState)
    }
}
