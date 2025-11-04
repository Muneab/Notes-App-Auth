package com.example.room.activites

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.NumberPicker
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.room.R
import com.example.room.utils.Constants


class AddEditActivity : AppCompatActivity() {

    private lateinit var editTextTitle: EditText
    private lateinit var editTextDescription: EditText
    private lateinit var numberPicker: NumberPicker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_edit)

        // ✅ Toolbar yahan initialize karo (not in onCreateOptionsMenu)
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        editTextDescription = findViewById(R.id.edit_text_description)
        editTextTitle = findViewById(R.id.edit_text_title)
        numberPicker = findViewById(R.id.number_Picker_Priority)

        numberPicker.minValue = 0
        numberPicker.maxValue = 100

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeAsUpIndicator(R.drawable.ic_close)
        if (intent.hasExtra(Constants.EXTRA_ID))  {
            title= "Edit text"
            editTextTitle.setText(intent.getStringExtra(Constants.EXTRA_TITLE))
            editTextDescription.setText(intent.getStringExtra(Constants.EXTRA_DESCRIPTION))
            numberPicker.value= intent.getIntExtra(Constants.EXTRA_PRIORITY, -1)
        }else{
            title = "Add Note"
        }

        title = "Add Notes"
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        // ❌ Toolbar yahan mat lagao
        menuInflater.inflate(R.menu.save_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.save_menu_item -> {
                saveNotes()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun saveNotes() {
        val title = editTextTitle.text.toString()
        val description = editTextDescription.text.toString()
        val priority = numberPicker.value

        if (title.trim().isEmpty() || description.trim().isEmpty()) {
            Toast.makeText(this, "Please insert Item and Description", Toast.LENGTH_LONG).show()
            return
        }

        val id = intent.getIntExtra(Constants.EXTRA_ID,-1)
        if (id !=  -1) {
            setResult(Constants.EDIT_REQUEST_CODE, Intent().apply {
                putExtra(Constants.EXTRA_TITLE, title)
                putExtra(Constants.EXTRA_DESCRIPTION, description)
                putExtra(Constants.EXTRA_PRIORITY, priority)
                putExtra(Constants.EXTRA_ID, id)

            })
        }   else{

            setResult(Constants.REQUEST_CODE, Intent().apply {
                putExtra(Constants.EXTRA_TITLE, title)
                putExtra(Constants.EXTRA_DESCRIPTION, description)
                putExtra(Constants.EXTRA_PRIORITY, priority)
            })
        }
        finish()
    }
}
