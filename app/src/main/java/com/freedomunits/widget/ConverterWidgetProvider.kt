package com.freedomunits.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews

class ConverterWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(context, manager, it) }
    }

    override fun onDeleted(context: Context, ids: IntArray) {
        ids.forEach { WidgetState(context, it).clear() }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val state = WidgetState(context, id)
        when (intent.action) {
            ACTION_CATEGORY -> state.category =
                Category.entries.getOrElse(intent.getIntExtra(EXTRA_ARG, 0)) { Category.SPEED }
            ACTION_CYCLE_FROM -> state.cycleFrom()
            ACTION_CYCLE_TO -> state.cycleTo()
            ACTION_SWAP -> state.swap()
            else -> return
        }
        update(context, AppWidgetManager.getInstance(context), id)
    }

    companion object {
        private const val ACTION_CATEGORY = "com.freedomunits.widget.CATEGORY"
        private const val ACTION_CYCLE_FROM = "com.freedomunits.widget.CYCLE_FROM"
        private const val ACTION_CYCLE_TO = "com.freedomunits.widget.CYCLE_TO"
        private const val ACTION_SWAP = "com.freedomunits.widget.SWAP"
        private const val EXTRA_ARG = "arg"

        private val CHIP_IDS = intArrayOf(
            R.id.chip_speed, R.id.chip_distance, R.id.chip_height, R.id.chip_weight,
            R.id.chip_volume, R.id.chip_temperature, R.id.chip_area,
        )

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            manager.getAppWidgetIds(ComponentName(context, ConverterWidgetProvider::class.java))
                .forEach { update(context, manager, it) }
        }

        fun update(context: Context, manager: AppWidgetManager, id: Int) {
            val state = WidgetState(context, id)
            val cat = state.category
            val from = state.fromUnit(cat)
            val to = state.toUnit(cat)
            val value = state.value(cat)
            val result = Converter.convert(value, from, to)

            val views = RemoteViews(context.packageName, R.layout.widget_converter)

            // Pestañas de categoría
            Category.entries.forEachIndexed { i, c ->
                val chip = CHIP_IDS[i]
                val selected = c == cat
                views.setTextViewText(chip, c.shortLabel)
                views.setContentDescription(chip, c.label)
                views.setInt(chip, "setBackgroundResource",
                    if (selected) R.drawable.chip_selected else R.drawable.chip_unselected)
                views.setTextColor(chip, context.getColor(
                    if (selected) R.color.widget_on_accent else R.color.widget_text_secondary))
                views.setOnClickPendingIntent(chip, broadcast(context, id, ACTION_CATEGORY, i))
            }

            // Origen
            views.setTextViewText(R.id.from_value, Converter.format(value, from))
            views.setTextViewText(R.id.from_unit, unitLabel(from, cat, state.reversed, isFrom = true))
            views.setOnClickPendingIntent(R.id.from_value, inputActivity(context, id))
            views.setOnClickPendingIntent(R.id.from_unit, broadcast(context, id, ACTION_CYCLE_FROM))

            // Destino
            views.setTextViewText(R.id.to_value, Converter.format(result, to))
            views.setTextViewText(R.id.to_unit, unitLabel(to, cat, state.reversed, isFrom = false))
            views.setOnClickPendingIntent(R.id.to_unit, broadcast(context, id, ACTION_CYCLE_TO))
            views.setOnClickPendingIntent(R.id.to_value, inputActivity(context, id))

            views.setOnClickPendingIntent(R.id.swap, broadcast(context, id, ACTION_SWAP))

            // Línea de referencia: "1 mph = 1,609 km/h", "1′ 0″ = 30,48 cm", "32 °F = 0 °C"
            val ref = Converter.referenceValue(cat, from)
            views.setTextViewText(R.id.formula,
                "${Converter.withUnit(ref, from)} = ${Converter.withUnit(Converter.convert(ref, from, to), to)}")

            manager.updateAppWidget(id, views)
        }

        /** Añade "▾" solo si hay más de una unidad para elegir en ese lado. */
        private fun unitLabel(unit: UnitDef, cat: Category, reversed: Boolean, isFrom: Boolean): String {
            val imperialSide = isFrom != reversed
            val options = if (imperialSide) cat.imperial.size else cat.metric.size
            return if (options > 1) "${unit.symbol} ▾" else unit.symbol
        }

        private fun broadcast(context: Context, id: Int, action: String, arg: Int = 0): PendingIntent {
            val intent = Intent(context, ConverterWidgetProvider::class.java).apply {
                this.action = action
                // URI único para que Android no reutilice PendingIntents de otros botones/widgets
                data = Uri.parse("freedomunits://widget/$id/$action/$arg")
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                putExtra(EXTRA_ARG, arg)
            }
            return PendingIntent.getBroadcast(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }

        private fun inputActivity(context: Context, id: Int): PendingIntent {
            val intent = Intent(context, InputActivity::class.java).apply {
                data = Uri.parse("freedomunits://input/$id")
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            return PendingIntent.getActivity(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
    }
}
