package com.example.projectharish6

import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import java.io.IOException

// Models for your JSON data
data class FormConfig(val fields: List<FormField>)
data class FormField(val type: String, val label: String, val options: List<String>? = null)

class MainActivity : AppCompatActivity() {

    private val viewMap = mutableMapOf<String, View>()
    private val TAG = "FormGenerator"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val container = findViewById<LinearLayout>(R.id.formContainer)

        try {
            // 1. Safe Load JSON
            val jsonString = loadJsonFromAssets("form_config.json")

            if (jsonString != null) {
                val config = Gson().fromJson(jsonString, FormConfig::class.java)

                // 2. Loop through and create UI
                config.fields.forEach { field ->
                    createField(field, container)
                }

                // 3. Add Submit Button
                addSubmitButton(container)
            } else {
                showError("JSON file not found in assets!")
            }

        } catch (e: Exception) {
            Log.e(TAG, "General Error: ${e.message}")
            showError("Crash prevented: ${e.message}")
        }
    }

    private fun loadJsonFromAssets(fileName: String): String? {
        return try {
            assets.open(fileName).bufferedReader().use { it.readText() }
        } catch (ioException: IOException) {
            Log.e(TAG, "File Error: ${ioException.message}")
            null
        }
    }

    private fun createField(field: FormField, container: LinearLayout) {
        // Add Label
        val label = TextView(this).apply {
            text = field.label
            textSize = 16f
            setPadding(0, 30, 0, 10)
        }
        container.addView(label)

        // Add Input
        when (field.type) {
            "text", "number" -> {
                val input = EditText(this).apply {
                    hint = "Enter ${field.label}"
                    if (field.type == "number") inputType = InputType.TYPE_CLASS_NUMBER
                }
                container.addView(input)
                viewMap[field.label] = input
            }
            "dropdown" -> {
                val spinner = Spinner(this)
                val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, field.options ?: listOf("No Options"))
                spinner.adapter = adapter
                container.addView(spinner)
                viewMap[field.label] = spinner
            }
        }
    }

    private fun addSubmitButton(container: LinearLayout) {
        val btn = Button(this).apply {
            text = "Submit Application"
            setOnClickListener {
                val result = StringBuilder()
                viewMap.forEach { (label, view) ->
                    val value = when (view) {
                        is EditText -> view.text.toString()
                        is Spinner -> view.selectedItem.toString()
                        else -> ""
                    }
                    result.append("$label: $value\n")
                }
                Toast.makeText(this@MainActivity, "Data:\n$result", Toast.LENGTH_LONG).show()
            }
        }
        container.addView(btn)
    }

    private fun showError(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
    }
}