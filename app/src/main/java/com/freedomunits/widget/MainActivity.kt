package com.freedomunits.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.widget.Button
import android.widget.Toast

/** Pantalla mínima: explica cómo añadir el widget y ofrece anclarlo directamente. */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val manager = getSystemService(AppWidgetManager::class.java)
        val button = findViewById<Button>(R.id.add_widget)
        if (manager?.isRequestPinAppWidgetSupported != true) {
            button.isEnabled = false
            return
        }
        button.setOnClickListener {
            manager.requestPinAppWidget(ComponentName(this, ConverterWidgetProvider::class.java), null, null)
            Toast.makeText(this, R.string.pin_requested, Toast.LENGTH_SHORT).show()
        }
    }
}
