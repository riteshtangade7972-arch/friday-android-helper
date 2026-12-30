package com.friday.ai

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.speech.tts.TextToSpeech
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        val text = TextView(this)
        text.text = "Namaskar Ritesh! Mi Friday aahe."
        text.textSize = 22f

        val button = Button(this)
        button.text = "TALK TO FRIDAY"

        button.setOnClickListener {
            tts.speak(
                "Yes Ritesh! Mi tujhi Friday aahe.",
                TextToSpeech.QUEUE_FLUSH,
                null,
                "friday"
            )
        }

        val layout = android.widget.LinearLayout(this)
        layout.orientation = android.widget.LinearLayout.VERTICAL
        layout.setPadding(30, 60, 30, 30)
        layout.addView(text)
        layout.addView(button)

        setContentView(layout)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("en", "IN")
        }
    }

    override fun onDestroy() {
        tts.shutdown()
        super.onDestroy()
    }
}
