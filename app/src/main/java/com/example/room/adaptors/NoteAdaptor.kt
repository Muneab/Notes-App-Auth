package com.example.room.adaptors

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.room.Note
import com.example.room.R

class NoteAdaptor(val listener: OnClickListener):
    ListAdapter<Note, NoteAdaptor.NoteCViewHolder>(DIFF_CALLBACK){


    companion object{
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Note>(){
            override fun areItemsTheSame(
                oldItem: Note,
                newItem: Note
            ): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(
                oldItem: Note,
                newItem: Note
            ): Boolean {
                return oldItem == newItem
            }

        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): NoteCViewHolder {
        return NoteCViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.note_item,parent,false))

    }

    override fun onBindViewHolder(
        holder: NoteCViewHolder,
        position: Int
    ) {
        val note = getItem(position)
        holder.textTitle.text= note.title
        holder.textDescription.text= note.description
        holder.textPriority.text= note.priority.toString()


    }



    fun getNoteAt(position: Int): Note{
        return getItem(position)
    }

    inner class NoteCViewHolder(view: View) : RecyclerView.ViewHolder(view){
        val textTitle: TextView = view.findViewById(R.id.txt_View_Title)
        val textDescription: TextView = view.findViewById(R.id.txt_View_Description)
        val textPriority: TextView = view.findViewById(R.id.txt_View_Priority)

        init {
            view.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION){
                    listener.onClickListener(getItem(adapterPosition))
                }
            }
        }
    }

    interface OnClickListener{
        fun onClickListener(note: Note)
    }
}