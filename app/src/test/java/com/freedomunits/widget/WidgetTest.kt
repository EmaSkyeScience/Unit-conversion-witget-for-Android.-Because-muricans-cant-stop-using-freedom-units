package com.freedomunits.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.view.View
import android.widget.TextView
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "es-rES")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WidgetTest {

    private val context = RuntimeEnvironment.getApplication()
    private val manager = AppWidgetManager.getInstance(context)
    private val id = shadowOf(manager).createWidget(ConverterWidgetProvider::class.java, R.layout.widget_converter)

    private fun view(): View = shadowOf(manager).getViewFor(id)
    private fun text(res: Int) = view().findViewById<TextView>(res).text.toString()

    /** Toca una vista del widget ejecutando su PendingIntent, como haría el launcher. */
    private fun tap(res: Int) {
        view().findViewById<View>(res).performClick()
        shadowOf(android.os.Looper.getMainLooper()).idle()
        // Las difusiones encoladas por el PendingIntent llegan al provider:
        shadowOf(context).broadcastIntents.toList().forEach { ConverterWidgetProvider().onReceive(context, it) }
        shadowOf(context).clearBroadcastIntents()
    }

    private fun snapshot(name: String, widthDp: Int = 360) {
        val v = view()
        val w = (widthDp * context.resources.displayMetrics.density).toInt()
        val h = (170 * context.resources.displayMetrics.density).toInt()
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
        v.layout(0, 0, w, h)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(0xFF505A70.toInt())
        v.draw(Canvas(bmp))
        val dir = File(System.getProperty("snapshotDir") ?: "build/snapshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun defaultsToMphToKmh() {
        assertEquals("60", text(R.id.from_value))
        assertEquals("mph ▾", text(R.id.from_unit))
        assertEquals("96,561", text(R.id.to_value))
        assertEquals("km/h ▾", text(R.id.to_unit))
        snapshot("1_velocidad")
    }

    @Test fun categoriesUnitsAndSwap() {
        tap(R.id.chip_temperature)
        assertEquals("72", text(R.id.from_value))
        assertEquals("°F", text(R.id.from_unit))
        assertEquals("22,222", text(R.id.to_value))
        assertEquals("°C ▾", text(R.id.to_unit))
        snapshot("2_temperatura")

        tap(R.id.chip_distance)
        assertEquals("1", text(R.id.from_value))
        assertEquals("in ▾", text(R.id.from_unit))
        assertEquals("2,54", text(R.id.to_value))
        tap(R.id.from_unit); tap(R.id.from_unit); tap(R.id.from_unit)  // in → ft → yd → mi
        assertEquals("mi ▾", text(R.id.from_unit))
        assertEquals("km ▾", text(R.id.to_unit))
        assertEquals("1,609", text(R.id.to_value))
        snapshot("3_distancia")

        tap(R.id.swap)  // 1,609 km → 1 mi
        assertEquals("km ▾", text(R.id.from_unit))
        assertEquals("1", text(R.id.to_value))
        assertEquals("mi ▾", text(R.id.to_unit))

        tap(R.id.chip_area)
        tap(R.id.chip_volume)
        assertEquals("tsp ▾", text(R.id.to_unit))  // la dirección invertida se mantiene
        tap(R.id.swap)
        snapshot("4_volumen")
    }

    @Test fun heightAndWeight() {
        tap(R.id.chip_height)
        assertEquals("5′ 9″", text(R.id.from_value))
        assertEquals("ft + in", text(R.id.from_unit))
        assertEquals("175,26", text(R.id.to_value))
        assertEquals("cm ▾", text(R.id.to_unit))
        assertEquals("1′ 0″ = 30,48 cm", text(R.id.formula))
        snapshot("5_altura")
        snapshot("5_altura_estrecho", widthDp = 260)

        tap(R.id.swap)  // 175,26 cm → 5′ 9″
        assertEquals("cm ▾", text(R.id.from_unit))
        assertEquals("5′ 9″", text(R.id.to_value))
        assertEquals("100 cm = 3′ 3,4″", text(R.id.formula))

        tap(R.id.chip_weight)
        assertEquals("150", text(R.id.from_value))
        assertEquals("cm ▾".replace("cm", "kg"), text(R.id.from_unit)) // la dirección invertida se mantiene
        tap(R.id.swap)
        assertEquals("lb ▾", text(R.id.from_unit))
        snapshot("6_peso")
    }

    @Test fun valueFromInputIsShown() {
        WidgetState(context, id).setValue(Category.SPEED, 75.0)
        ConverterWidgetProvider.update(context, manager, id)
        assertEquals("75", text(R.id.from_value))
        assertEquals("120,701", text(R.id.to_value))
    }
}
