package com.freedomunits.widget

import android.content.Context
import android.content.SharedPreferences

/**
 * Estado de cada instancia del widget (puede haber varias en la pantalla de inicio),
 * guardado en SharedPreferences con claves prefijadas por el id del widget.
 * Cada categoría recuerda su propio valor y sus unidades.
 */
class WidgetState(context: Context, private val widgetId: Int) {

    private val prefs = context.getSharedPreferences("widget_state", Context.MODE_PRIVATE)

    private fun key(name: String) = "w${widgetId}_$name"
    private fun catKey(cat: Category, name: String) = key("${cat.name}_$name")

    var category: Category
        get() = Category.entries.firstOrNull { it.name == prefs.getString(key("category"), null) } ?: Category.SPEED
        set(v) = prefs.edit { putString(key("category"), v.name) }

    /** false: imperial → métrico (por defecto); true: métrico → imperial. */
    var reversed: Boolean
        get() = prefs.getBoolean(key("rev"), false)
        set(v) = prefs.edit { putBoolean(key("rev"), v) }

    fun imperialIndex(cat: Category) =
        prefs.getInt(catKey(cat, "imp"), 0).coerceIn(cat.imperial.indices)

    fun metricIndex(cat: Category) =
        prefs.getInt(catKey(cat, "met"), cat.defaultMetric[imperialIndex(cat)])
            .coerceIn(cat.metric.indices)

    fun value(cat: Category): Double =
        prefs.getString(catKey(cat, "val"), null)?.toDoubleOrNull() ?: cat.defaultValue

    fun setValue(cat: Category, v: Double) =
        prefs.edit { putString(catKey(cat, "val"), v.toString()) }

    /** Al cambiar la unidad imperial se elige automáticamente la métrica más natural. */
    fun setImperialIndex(cat: Category, index: Int) = prefs.edit {
        val i = Math.floorMod(index, cat.imperial.size)
        putInt(catKey(cat, "imp"), i)
        putInt(catKey(cat, "met"), cat.defaultMetric[i])
    }

    fun setMetricIndex(cat: Category, index: Int) =
        prefs.edit { putInt(catKey(cat, "met"), Math.floorMod(index, cat.metric.size)) }

    // --- Vista "desde/hacia", que tiene en cuenta la dirección ---

    fun fromUnit(cat: Category = category): UnitDef =
        if (reversed) cat.metric[metricIndex(cat)] else cat.imperial[imperialIndex(cat)]

    fun toUnit(cat: Category = category): UnitDef =
        if (reversed) cat.imperial[imperialIndex(cat)] else cat.metric[metricIndex(cat)]

    fun cycleFrom(cat: Category = category) =
        if (reversed) setMetricIndex(cat, metricIndex(cat) + 1)
        else setImperialIndex(cat, imperialIndex(cat) + 1)

    fun cycleTo(cat: Category = category) =
        if (reversed) setImperialIndex(cat, imperialIndex(cat) + 1)
        else setMetricIndex(cat, metricIndex(cat) + 1)

    fun result(cat: Category = category): Double =
        Converter.convert(value(cat), fromUnit(cat), toUnit(cat))

    /** Invierte la dirección y conserva la cantidad: 60 mph = 96,56 km/h → 96,56 km/h = 60 mph. */
    fun swap() {
        val cat = category
        val carried = result(cat)
        reversed = !reversed
        setValue(cat, carried)
    }

    fun clear() = prefs.edit {
        prefs.all.keys.filter { it.startsWith(key("")) }.forEach { remove(it) }
    }
}

private inline fun SharedPreferences.edit(block: SharedPreferences.Editor.() -> Unit) =
    edit().apply(block).apply()
