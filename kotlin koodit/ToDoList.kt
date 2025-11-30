package com.example.kauppalista

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.io.File

class ToDoList : AppCompatActivity() {
    lateinit var taskInput: EditText
    lateinit var addTaskButton: Button
    lateinit var taskListLayout: LinearLayout

    private val tasks = mutableListOf<String>()
    private lateinit var file: File // Tiedosto refrenssi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_to_do_list)

        // Initiodaan bottom navi
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        // Varmistetaan, että oikea kohta on korostettu bottom navissa
        bottomNavigationView.selectedItemId = R.id.toDoList //

        // Bottom navin toiminnallisuus
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.mainActivity -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.apiTiedot -> {
                    startActivity(Intent(this, ApiTiedot::class.java))
                    finish()
                    true
                }
                R.id.toDoList -> {
                    // Olet jo täällä, jotenka ei tarvetta siirtyä
                    true
                }
                else -> false
            }
        }

        taskInput = findViewById(R.id.editTask) // Tehtävien lisäys kenttä
        addTaskButton = findViewById(R.id.btnAddTask) // Tehtävän lisäys nappi
        taskListLayout = findViewById(R.id.taskListLayout) // Tehtävälista

        file = File(getExternalFilesDir(null), "tasks.txt")

        // Haetaan tehtäviä tiedostosta
        loadTasksFromFile()

        // Nappi listeneri tehtävien lisäykselle
        addTaskButton.setOnClickListener {
            val taskText = taskInput.text.toString().trim()
            if (taskText.isNotEmpty()) {
                tasks.add(taskText)
                saveTasksToFile()
                addTaskToView(taskText)
                taskInput.text.clear()
            }
        }

        findViewById<Button>(R.id.btnClearTasks).setOnClickListener {
            tasks.clear()
            saveTasksToFile()
            taskListLayout.removeAllViews()
        }
    }

    private fun loadTasksFromFile() {
        if (file.exists()) {
            tasks.addAll(file.readLines())
            for (task in tasks) {
                addTaskToView(task)
            }
        }
    }

    private fun saveTasksToFile() {
        file.writeText(tasks.joinToString("\n"))
    }

    // lisätään tehtävä listaan
    private fun addTaskToView(task: String) {
        val taskView = layoutInflater.inflate(R.layout.item_with_checkbox, taskListLayout, false)

        val textView = taskView.findViewById<TextView>(R.id.itemText)
        val deleteButton = taskView.findViewById<Button>(R.id.deleteButton) // Tehtävän poistonappi
        val checkBox = taskView.findViewById<CheckBox>(R.id.checkBox) // tehtävän kuittausnappi

        textView.text = task

        // Tehtävän poisto napin listeneri
        deleteButton.setOnClickListener {
            taskListLayout.removeView(taskView)
            tasks.remove(task)
            saveTasksToFile()
        }

        // Fade animaatio, kun tehtävä merkitään tehdyksi listassa
        checkBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                textView.alpha = 0.5f
                textView.paintFlags = textView.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                // Tehtävän palautus, jos nappia painetaan uudestaan
                textView.alpha = 1.0f
                textView.paintFlags = textView.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }
        }

        taskListLayout.addView(taskView)
    }
}

