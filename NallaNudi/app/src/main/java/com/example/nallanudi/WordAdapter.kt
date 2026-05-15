package com.example.nallanudi

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.nallanudi.data.WordEntity

class WordAdapter(private val onWordClick: (WordEntity) -> Unit) :
    ListAdapter<WordEntity, WordAdapter.WordViewHolder>(WordDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_word, parent, false)
        return WordViewHolder(view, onWordClick)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class WordViewHolder(itemView: View, private val onWordClick: (WordEntity) -> Unit) :
        RecyclerView.ViewHolder(itemView) {
        private val txtEnglish: TextView = itemView.findViewById(R.id.txtItemEnglish)
        private val txtKannada: TextView = itemView.findViewById(R.id.txtItemKannada)
        private val txtCategory: TextView = itemView.findViewById(R.id.txtItemCategory)
        private val imgFavorite: ImageView = itemView.findViewById(R.id.imgItemFavorite)

        fun bind(word: WordEntity) {
            txtEnglish.text = word.englishWord
            txtKannada.text = word.kannadaMeaning
            txtCategory.text = word.subjectCategory
            
            if (word.isFavorite) {
                imgFavorite.visibility = View.VISIBLE
            } else {
                imgFavorite.visibility = View.GONE
            }

            itemView.setOnClickListener { onWordClick(word) }
        }
    }

    class WordDiffCallback : DiffUtil.ItemCallback<WordEntity>() {
        override fun areItemsTheSame(oldItem: WordEntity, newItem: WordEntity): Boolean {
            return oldItem.englishWord == newItem.englishWord
        }

        override fun areContentsTheSame(oldItem: WordEntity, newItem: WordEntity): Boolean {
            return oldItem == newItem
        }
    }
}
