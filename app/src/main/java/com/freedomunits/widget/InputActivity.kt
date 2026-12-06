package com.freedomunits.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.TextView

/**
 * Diálogo que se abre al tocar el número del widget para escribir una cantidad.
 * Para la altura en pies + pulgadas muestra dos casillas (5 ft 9 in).
 */
class InputActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID) { finish(); return }
        val state = WidgetState(this, id)
        val cat = state.category
        val from = state.fromUnit(cat)
        val to = state.toUnit(cat)

        setContentView(R.layout.activity_input)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)

        findViewById<TextView>(R.id.input_title).text =
            getString(R.string.input_title, cat.label, from.name)
        val unit1 = findViewById<TextView>(R.id.input_unit)
        val preview = findViewById<TextView>(R.id.input_preview)
        val edit = findViewById<EditText>(R.id.input_value)
        val edit2 = findViewById<EditText>(R.id.input_value2)
        val current = state.value(cat)

        val numberType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        if (from.feetInches) {
            val (ft, inches) = Converter.splitFeetInches(current)
            edit.inputType = InputType.TYPE_CLASS_NUMBER
            edit.hint = getString(R.string.input_hint_feet)
            edit.setText(ft.toString())
            unit1.text = "ft"
            edit2.inputType = numberType
            edit2.setText(Converter.editable(inches))
            edit2.visibility = View.VISIBLE
            findViewById<View>(R.id.input_unit2).visibility = View.VISIBLE
        } else {
            edit.inputType = numberType or (if (cat.allowNegative) InputType.TYPE_NUMBER_FLAG_SIGNED else 0)
            edit.imeOptions = EditorInfo.IME_ACTION_DONE
            edit.setText(Converter.editable(current))
            unit1.text = from.symbol
        }
        edit.selectAll()

        fun read(): Double? =
            if (from.feetInches) Converter.parseFeetInches(edit.text.toString(), edit2.text.toString())
            else Converter.parse(edit.text.toString())

        fun refresh() {
            val v = read()
            preview.text = if (v == null) "" else "= ${Converter.withUnit(Converter.convert(v, from, to), to)}"
        }
        refresh()
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) = refresh()
        }
        edit.addTextChangedListener(watcher)
        edit2.addTextChangedListener(watcher)

        fun accept() {
            val v = read()
            if (v == null) { edit.error = getString(R.string.input_invalid); return }
            state.setValue(cat, v)
            ConverterWidgetProvider.update(this, AppWidgetManager.getInstance(this), id)
            finish()
        }
        val onDone = TextView.OnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_DONE) { accept(); true } else false
        }
        edit.setOnEditorActionListener(onDone)
        edit2.setOnEditorActionListener(onDone)
        findViewById<Button>(R.id.input_ok).setOnClickListener { accept() }
        findViewById<Button>(R.id.input_cancel).setOnClickListener { finish() }
    }
}
