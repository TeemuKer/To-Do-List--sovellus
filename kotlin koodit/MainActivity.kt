package com.example.kauppalista

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.io.File

class MainActivity : AppCompatActivity() {
    lateinit var tieto: EditText
    lateinit var tallenna: Button
    lateinit var tulosLayout: LinearLayout

    private val items = mutableListOf<String>()
    private lateinit var file: File // Tiedoston refrenssi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initioidaan bottom navi
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        // Bottom navin toiminnallisuus
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.mainActivity -> {
                    // Olet jo täällä, ei tarve mennä mihinkään
                    true
                }
                R.id.apiTiedot -> {
                    startActivity(Intent(this, ApiTiedot::class.java))
                    true
                }
                R.id.toDoList -> {
                    startActivity(Intent(this, ToDoList::class.java))
                    true
                }
                else -> false
            }
        }

        tieto = findViewById(R.id.editTieto) // Tuotteen kirjoitus kenttä
        tallenna = findViewById(R.id.btnTallenna) // Tuotteen tallennus nappi
        tulosLayout = findViewById(R.id.tulosLayout) // Tuotteiden esittely kenttä

        file = File(getExternalFilesDir(null), "test.txt")

        // Kutsutaan tuotteet tiedostosta
        loadItemsFromFile()

        // nappi listeneri tuotteiden tallennukselle listaan
        tallenna.setOnClickListener {
            val text = tieto.text.toString().trim()
            if (text.isNotEmpty()) {
                items.add(text)
                saveItemsToFile()
                addItemToView(text)
                tieto.text.clear()
            }
        }

        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            items.clear()
            saveItemsToFile()
            tulosLayout.removeAllViews()
        }
    }

    private fun loadItemsFromFile() {
        if (file.exists()) {
            items.addAll(file.readLines())
            for (item in items) {
                addItemToView(item)
            }
        }
    }

    private fun saveItemsToFile() {
        file.writeText(items.joinToString("\n"))
    }

    private fun addItemToView(item: String) {
        val itemView = layoutInflater.inflate(R.layout.item_with_delete, tulosLayout, false)

        val textView = itemView.findViewById<TextView>(R.id.itemText)
        val deleteButton = itemView.findViewById<Button>(R.id.deleteButton)

        textView.text = item
        deleteButton.setOnClickListener {
            tulosLayout.removeView(itemView)
            items.remove(item)
            saveItemsToFile()
        }

        tulosLayout.addView(itemView)
    }
}


