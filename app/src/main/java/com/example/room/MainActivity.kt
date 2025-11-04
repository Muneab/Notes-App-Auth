package com.example.room

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.room.activites.AddEditActivity
import com.example.room.adaptors.NoteAdaptor
import com.example.room.utils.Constants
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar   // ✅ correct import


class MainActivity : AppCompatActivity(), NoteAdaptor.OnClickListener {

    @Suppress("UNCHECKED_CAST")
    private val factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NoteViewModel(application) as T
        }
    }

    private lateinit var noteViewModel: NoteViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var notesAdaptor: NoteAdaptor
    private lateinit var addNoteButton: FloatingActionButton
    private lateinit var getResult: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // ✅ Toolbar ko ActionBar banate hain
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        title = "My Notes"

        addNoteButton = findViewById(R.id.add_note_button)
        recyclerView = findViewById(R.id.recycler_View)
        notesAdaptor = NoteAdaptor(this)

        recyclerView.adapter = notesAdaptor
        recyclerView.layoutManager = LinearLayoutManager(this)

        // ✅ ViewModel setup
        noteViewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory(application)
        )[NoteViewModel::class.java]

        noteViewModel.allNotes.observe(this) {
            notesAdaptor.submitList(it)
        }

        // ✅ Get result from AddEditActivity
         getResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                if (it.resultCode == Constants.REQUEST_CODE) {
                    val title = it.data?.getStringExtra(Constants.EXTRA_TITLE)
                    val description = it.data?.getStringExtra(Constants.EXTRA_DESCRIPTION)
                    val priority = it.data?.getIntExtra(Constants.EXTRA_PRIORITY, -1)

                    val note = Note(title!!,description!!,priority!!)
                    noteViewModel.addNote(note)

                    }else if (it.resultCode == Constants.EDIT_REQUEST_CODE){
                        val title = it.data?.getStringExtra(Constants.EXTRA_TITLE)
                        val description = it.data?.getStringExtra(Constants.EXTRA_DESCRIPTION)
                        val priority = it.data?.getIntExtra(Constants.EXTRA_PRIORITY, -1)
                        val id = it.data?.getIntExtra(Constants.EXTRA_ID,-1)

                        val note = Note(title!!,description!!,priority!!)
                        note.id= id!!
                        noteViewModel.updatenote(note)
                    }
                }


        addNoteButton.setOnClickListener {
            val intent = Intent(this@MainActivity, AddEditActivity::class.java)
            getResult.launch(intent)
        }

        // ✅ Swipe to delete individual note
        ItemTouchHelper(object :
            ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            @SuppressLint("ShowToast")
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val removeItems = notesAdaptor.getNoteAt(viewHolder.adapterPosition)

                noteViewModel.deleteNote(notesAdaptor.getNoteAt(viewHolder.adapterPosition))

                Snackbar.make(this@MainActivity,recyclerView, "Delete note", Snackbar.LENGTH_LONG).setAction("UNDO"){
                    noteViewModel.addNote(removeItems)
                }.show()
            }
        }).attachToRecyclerView(recyclerView)
    }

    // ✅ Menu inflate
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    // ✅ Menu item actions
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.delete_all_note_menu -> {
                noteViewModel.deleteAllNotes()
                Toast.makeText(this, "All notes deleted", Toast.LENGTH_SHORT).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onClickListener(note: Note) {
        val title = note.title
        val description = note.description
        val priority = note.priority
        val id = note.id

       val intent = Intent(this@MainActivity, AddEditActivity::class.java)
        intent.putExtra(Constants.EXTRA_TITLE,title)
        intent.putExtra(Constants.EXTRA_DESCRIPTION,description)
        intent.putExtra(Constants.EXTRA_PRIORITY,priority)
        intent.putExtra(Constants.EXTRA_ID,id)
        getResult.launch(intent)
    }
}
