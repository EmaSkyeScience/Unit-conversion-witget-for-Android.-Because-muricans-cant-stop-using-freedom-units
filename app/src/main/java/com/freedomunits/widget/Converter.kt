package com.freedomunits.widget

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

/**
 * Una unidad definida respecto a la unidad base de su categoría:
 *   base = valor * factor + offset
 * El offset solo hace falta para la temperatura (base: °C).
 */
data class UnitDef(
    val symbol: String,
    val name: String,
    val factor: Double,
    val offset: Double = 0.0,
    /** El valor se guarda en pulgadas pero se muestra y se escribe como pies + pulgadas (5′ 9″). */
    val feetInches: Boolean = false,
) {
    fun toBase(value: Double) = value * factor + offset
    fun fromBase(base: Double) = (base - offset) / factor
}

/**
 * Categorías de conversión. [defaultMetric] indica, para cada unidad imperial,
 * qué unidad métrica es la más natural (pulgadas → cm, millas → km, ...).
 */
enum class Category(
    val label: String,
    /** Etiqueta corta para las pestañas del widget. */
    val shortLabel: String,
    val imperial: List<UnitDef>,
    val metric: List<UnitDef>,
    val defaultMetric: List<Int>,
    val defaultValue: Double,
    val allowNegative: Boolean = false,
) {
    SPEED(
        label = "Velocidad",
        shortLabel = "Vel.",
        imperial = listOf(
            UnitDef("mph", "millas por hora", 0.44704),
            UnitDef("ft/s", "pies por segundo", 0.3048),
            UnitDef("kn", "nudos", 1852.0 / 3600.0),
        ),
        metric = listOf(
            UnitDef("km/h", "kilómetros por hora", 1.0 / 3.6),
            UnitDef("m/s", "metros por segundo", 1.0),
        ),
        defaultMetric = listOf(0, 1, 0),
        defaultValue = 60.0,
    ),
    DISTANCE(
        label = "Distancia",
        shortLabel = "Dist.",
        imperial = listOf(
            UnitDef("in", "pulgadas", 0.0254),
            UnitDef("ft", "pies", 0.3048),
            UnitDef("yd", "yardas", 0.9144),
            UnitDef("mi", "millas", 1609.344),
            UnitDef("nmi", "millas náuticas", 1852.0),
        ),
        metric = listOf(
            UnitDef("mm", "milímetros", 0.001),
            UnitDef("cm", "centímetros", 0.01),
            UnitDef("m", "metros", 1.0),
            UnitDef("km", "kilómetros", 1000.0),
        ),
        defaultMetric = listOf(1, 2, 2, 3, 3),
        defaultValue = 1.0,
    ),
    HEIGHT(
        label = "Altura",
        shortLabel = "Altura",
        imperial = listOf(
            UnitDef("ft + in", "pies y pulgadas", 0.0254, feetInches = true),
        ),
        metric = listOf(
            UnitDef("cm", "centímetros", 0.01),
            UnitDef("m", "metros", 1.0),
        ),
        defaultMetric = listOf(0),
        defaultValue = 69.0, // 5′ 9″
    ),
    WEIGHT(
        label = "Peso",
        shortLabel = "Peso",
        imperial = listOf(
            UnitDef("lb", "libras", 0.45359237),
            UnitDef("oz", "onzas", 0.028349523125),
            UnitDef("ton", "toneladas cortas (EE. UU.)", 907.18474),
        ),
        metric = listOf(
            UnitDef("g", "gramos", 0.001),
            UnitDef("kg", "kilogramos", 1.0),
            UnitDef("t", "toneladas métricas", 1000.0),
        ),
        defaultMetric = listOf(1, 0, 2),
        defaultValue = 150.0,
    ),
    VOLUME(
        label = "Volumen",
        shortLabel = "Vol.",
        // Medidas de EE. UU. (US customary), no las británicas.
        imperial = listOf(
            UnitDef("tsp", "cucharaditas", 0.00492892159375),
            UnitDef("tbsp", "cucharadas", 0.01478676478125),
            UnitDef("fl oz", "onzas líquidas", 0.0295735295625),
            UnitDef("cup", "tazas", 0.2365882365),
            UnitDef("pt", "pintas", 0.473176473),
            UnitDef("qt", "cuartos de galón", 0.946352946),
            UnitDef("gal", "galones", 3.785411784),
            UnitDef("ft³", "pies cúbicos", 28.316846592),
        ),
        metric = listOf(
            UnitDef("mL", "mililitros", 0.001),
            UnitDef("L", "litros", 1.0),
            UnitDef("m³", "metros cúbicos", 1000.0),
        ),
        defaultMetric = listOf(0, 0, 0, 0, 0, 1, 1, 1),
        defaultValue = 1.0,
    ),
    TEMPERATURE(
        label = "Temperatura",
        shortLabel = "Temp.",
        imperial = listOf(
            UnitDef("°F", "grados Fahrenheit", 5.0 / 9.0, -160.0 / 9.0),
        ),
        metric = listOf(
            UnitDef("°C", "grados Celsius", 1.0),
            UnitDef("K", "kelvin", 1.0, -273.15),
        ),
        defaultMetric = listOf(0),
        defaultValue = 72.0,
        allowNegative = true,
    ),
    AREA(
        label = "Área",
        shortLabel = "Área",
        imperial = listOf(
            UnitDef("in²", "pulgadas cuadradas", 0.00064516),
            UnitDef("ft²", "pies cuadrados", 0.09290304),
            UnitDef("yd²", "yardas cuadradas", 0.83612736),
            UnitDef("ac", "acres", 4046.8564224),
            UnitDef("mi²", "millas cuadradas", 2589988.110336),
        ),
        metric = listOf(
            UnitDef("cm²", "centímetros cuadrados", 0.0001),
            UnitDef("m²", "metros cuadrados", 1.0),
            UnitDef("ha", "hectáreas", 10000.0),
            UnitDef("km²", "kilómetros cuadrados", 1_000_000.0),
        ),
        defaultMetric = listOf(0, 1, 1, 2, 3),
        defaultValue = 1000.0,
    );

    init {
        require(defaultMetric.size == imperial.size)
    }
}

object Converter {

    fun convert(value: Double, from: UnitDef, to: UnitDef): Double =
        to.fromBase(from.toBase(value))

    /** Formatea con una precisión razonable según la magnitud. */
    fun format(value: Double, locale: Locale = Locale.getDefault()): String {
        if (value.isNaN() || value.isInfinite()) return "—"
        val a = abs(value)
        val pattern = when {
            a == 0.0 -> "0"
            a >= 1_000_000 -> "#,##0"
            a >= 1000 -> "#,##0.#"
            a >= 1 -> "#,##0.###"
            a >= 0.001 -> "0.#####"
            else -> "0.###E0"
        }
        val text = DecimalFormat(pattern, DecimalFormatSymbols.getInstance(locale)).format(value)
        return if (text == "-0") "0" else text
    }

    /** Formatea un valor en la unidad dada; pies + pulgadas se muestra como 5′ 9″. */
    fun format(value: Double, unit: UnitDef, locale: Locale = Locale.getDefault()): String =
        if (!unit.feetInches) format(value, locale) else {
            val (ft, inches) = splitFeetInches(value)
            val sign = if (value < 0) "-" else ""
            "$sign$ft′ ${DecimalFormat("0.#", DecimalFormatSymbols.getInstance(locale)).format(inches)}″"
        }

    /** 69,4 in → (5, 9,4). Redondea a décimas y evita resultados como 5′ 12″. */
    fun splitFeetInches(totalInches: Double): Pair<Long, Double> {
        val tenths = Math.round(abs(totalInches) * 10)
        return Pair(tenths / 120, (tenths % 120) / 10.0)
    }

    /** "96,561 km/h", o "5′ 9″" para pies + pulgadas (el símbolo ya va en el número). */
    fun withUnit(value: Double, unit: UnitDef, locale: Locale = Locale.getDefault()): String =
        if (unit.feetInches) format(value, unit, locale) else "${format(value, locale)} ${unit.symbol}"

    /** Cantidad de referencia para la línea "1 mph = 1,609 km/h" de cada unidad de origen. */
    fun referenceValue(cat: Category, from: UnitDef): Double = when {
        cat == Category.TEMPERATURE -> convert(0.0, Category.TEMPERATURE.metric[0], from) // punto de congelación
        from.feetInches -> 12.0                       // 1′ 0″
        cat == Category.HEIGHT && from.symbol == "cm" -> 100.0
        else -> 1.0
    }

    /** Pies y pulgadas escritos por separado → pulgadas totales. Un campo vacío cuenta como 0. */
    fun parseFeetInches(feet: String, inches: String): Double? {
        if (feet.isBlank() && inches.isBlank()) return null
        val f = if (feet.isBlank()) 0.0 else parse(feet) ?: return null
        val i = if (inches.isBlank()) 0.0 else parse(inches) ?: return null
        return f * 12 + i
    }

    /** Texto editable sin separadores de miles ni notación científica: 1234.5 → "1234.5". */
    fun editable(value: Double): String =
        java.math.BigDecimal(value).round(java.math.MathContext(10)).stripTrailingZeros().toPlainString()

    /** Acepta tanto "3,5" como "3.5". Devuelve null si no es un número. */
    fun parse(text: String): Double? =
        text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }
}
