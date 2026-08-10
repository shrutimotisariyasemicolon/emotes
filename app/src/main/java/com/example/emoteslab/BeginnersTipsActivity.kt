package com.example.emoteslab

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat

/** Kept for compatibility; redirects to TipListActivity beginners catalog. */
class BeginnersTipsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        startActivity(TipListActivity.beginnersIntent(this))
        finish()
    }
}
