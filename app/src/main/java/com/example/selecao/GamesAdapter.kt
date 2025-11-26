package com.example.selecao // <-- PACOTE CORRIGIDO: selecao

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat.startActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.selecao.databinding.ItemGameBinding

class GamesAdapter(
    private val onNotifyClick: (Jogo) -> Unit
) : RecyclerView.Adapter<GamesAdapter.ViewHolder>() {

    private var games: List<Jogo> = emptyList()

    fun submitList(list: List<Jogo>) {
        games = list
        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: ItemGameBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(jogo: Jogo) {
            binding.textGameName.text = jogo.nome
            binding.textGameDate.text = jogo.data

            binding.buttonNotify.setOnClickListener {
                onNotifyClick(jogo)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ItemGameBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = games.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(games[position])
    }
}
