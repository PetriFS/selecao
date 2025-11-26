package com.example.selecao

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.selecao.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var selectionAdapter: SelectionAdapter
    private val allSelections = getSampleSelections() // Dados de exemplo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Inicializa o ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSearchEditText()
    }

    fun scheduleNotification(context: Context, matchDateTimeMillis: Long, title: String, content: String) {
        val intent = Intent(context, NotificationReceiver::class.java)
        intent.putExtra("title", title)
        intent.putExtra("content", content)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            matchDateTimeMillis,
            pendingIntent
        )
    }


    private fun setupRecyclerView() {
        // Inicializa o Adapter, passando a função de callback para o clique no item
        selectionAdapter = SelectionAdapter { selecao ->
            // Ação ao clicar em uma seleção: Abrir GamesActivity
            openGamesActivity(selecao)
        }

        binding.recyclerViewSelections.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = selectionAdapter
        }

        // Carrega os dados iniciais
        selectionAdapter.submitList(allSelections)
    }

    private fun setupSearchEditText() {
        // Configura o TextWatcher para filtrar a lista em tempo real
        binding.editTextSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Chama a função de filtro do adapter
                selectionAdapter.filter.filter(s)
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun openGamesActivity(selecao: Selecao) {
        // Cria o Intent para abrir a GamesActivity
        val intent = Intent(this, GamesActivity::class.java).apply {
            // Usa 'putExtra' para enviar o objeto Selecao completo para a próxima Activity
            // A chave deve ser uma constante para evitar erros de digitação
            putExtra(GamesActivity.EXTRA_SELECAO, selecao)
        }
        startActivity(intent)
    }

}