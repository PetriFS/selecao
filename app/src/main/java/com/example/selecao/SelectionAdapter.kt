package com.example.selecao

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.example.selecao.databinding.ItemSelectionBinding
import java.util.Locale

// O adapter deve implementar Filterable para permitir a filtragem da lista
class SelectionAdapter(
    private val clickListener: (Selecao) -> Unit
) : RecyclerView.Adapter<SelectionAdapter.SelectionViewHolder>(), Filterable {

    // Lista completa de dados originais
    private var originalList: List<Selecao> = emptyList()
    // Lista de dados atualmente visível (filtrada)
    private var filteredList: List<Selecao> = emptyList()

    // Função para atualizar os dados, mantendo uma cópia do original para filtragem
    fun submitList(list: List<Selecao>) {
        originalList = list
        filteredList = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SelectionViewHolder {
        val binding = ItemSelectionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SelectionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SelectionViewHolder, position: Int) {
        holder.bind(filteredList[position], clickListener)
    }

    override fun getItemCount(): Int = filteredList.size

    // ViewHolder que detém a referência ao layout de cada item
    class SelectionViewHolder(private val binding: ItemSelectionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(selecao: Selecao, clickListener: (Selecao) -> Unit) {
            binding.tvSelectionName.text = selecao.nome
            // Define o listener de clique no item inteiro
            binding.root.setOnClickListener {
                clickListener(selecao)
            }
        }
    }

    // Implementação da interface Filterable
    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val charSearch = constraint.toString().lowercase(Locale.ROOT)
                // Se a string de pesquisa estiver vazia, retorna a lista original
                filteredList = if (charSearch.isEmpty()) {
                    originalList
                } else {
                    // Caso contrário, filtra a lista original
                    originalList.filter {
                        it.nome.lowercase(Locale.ROOT).contains(charSearch)
                    }
                }
                val filterResults = FilterResults()
                filterResults.values = filteredList
                return filterResults
            }

            @Suppress("UNCHECKED_CAST")
            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                // Atualiza a lista filtrada e notifica o adapter
                filteredList = results?.values as List<Selecao>
                notifyDataSetChanged()
            }
        }
    }
}