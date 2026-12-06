package com.freedomunits.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.TextView

/** Diálogo que se abre al tocar el número del widget para escribir una cantidad. */
class InputActivity : Activity() {

    private lateinit var state: WidgetState

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID) { finish(); return }
        state = WidgetState(this, id)
        val cat = state.category
        val from = state.fromUnit(cat)
        val to = state.toUnit(cat)

        setContentView(R.layout.activity_input)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)

        findViewById<TextView>(R.id.input_title).text =
            getString(R.string.input_title, cat.label, from.name)
        findViewById<TextView>(R.id.input_unit).text = from.symbol
        val preview = findViewById<TextView>(R.id.input_preview)
        val edit = findViewById<EditText>(R.id.input_value)

        edit.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or
            (if (cat.allowNegative) InputType.TYPE_NUMBER_FLAG_SIGNED else 0)
        edit.setText(Converter.editable(state.value(cat)))
        edit.selectAll()

        fun refresh() {
            val v = Converter.parse(edit.text.toString())
            preview.text = if (v == null) "" else
                "= ${Converter.format(Converter.convert(v, from, to))} ${to.symbol}"
        }
        refresh()
        edit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) = refresh()
        })

        fun accept() {
            val v = Converter.parse(edit.text.toString())
            if (v == null) { edit.error = getString(R.string.input_invalid); return }
            state.setValue(cat, v)
            ConverterWidgetProvider.update(this, AppWidgetManager.getInstance(this), id)
            finish()
        }
        edit.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_DONE) { accept(); true } else false
        }
        findViewById<Button>(R.id.input_ok).setOnClickListener { accept() }
        findViewById<Button>(R.id.input_cancel).setOnClickListener { finish() }
    }
}
