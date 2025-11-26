package com.example.selecao

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.selecao.databinding.ActivityGamesBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GamesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGamesBinding

    // agora o Adapter aceita um callback
    private lateinit var gamesAdapter: GamesAdapter

    companion object {
        const val EXTRA_SELECAO = "extra_selecao"
        private const val TAG = "GamesActivity"
        private const val FIVE_MINUTES_IN_MILLIS = 5 * 60 * 1000L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        askNotificationPermission()

        binding = ActivityGamesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val selecao = getSelecaoFromIntent()

        if (selecao == null) {
            Toast.makeText(this, "Erro: seleção não encontrada.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        setupUI(selecao)
        setupGeneralButton(selecao)
    }

    // ---------------------------------------------
    // PERMISSÃO DE NOTIFICAÇÃO
    // ---------------------------------------------
    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }
    }

    // ---------------------------------------------
    // RECEBE OBJETO DO INTENT
    // ---------------------------------------------
    private fun getSelecaoFromIntent(): Selecao? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra(EXTRA_SELECAO, Selecao::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra(EXTRA_SELECAO) as? Selecao
        }
    }

    // ---------------------------------------------
    // UI
    // ---------------------------------------------
    private fun setupUI(selecao: Selecao) {

        binding.toolbar.title = "Jogos de ${selecao.nome}"
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }

        // adapter agora recebe callback por item
        gamesAdapter = GamesAdapter { jogo ->
            scheduleSingleGameNotification(selecao, jogo)
        }

        binding.recyclerViewGames.apply {
            layoutManager = LinearLayoutManager(this@GamesActivity)
            adapter = gamesAdapter
        }

        gamesAdapter.submitList(selecao.jogos)
    }

    // ---------------------------------------------
    // BOTÃO GERAL
    // ---------------------------------------------
    private fun setupGeneralButton(selecao: Selecao) {
        binding.buttonScheduleNotifications.setOnClickListener {
            scheduleAllGameNotifications(selecao)
        }
    }

    // ---------------------------------------------
    // CONVERSÃO DE DATA
    // ---------------------------------------------
    private fun convertStringDateToMillis(dateString: String): Long? {
        return try {
            val formatter = SimpleDateFormat(
                "dd 'de' MMMM, yyyy",
                Locale("pt", "BR")
            )
            formatter.parse(dateString.trim())?.time
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao converter data: $dateString", e)
            null
        }
    }

    // ---------------------------------------------
    // AGENDAR UM ÚNICO JOGO
    // ---------------------------------------------
    private fun scheduleSingleGameNotification(selecao: Selecao, jogo: Jogo) {

        val matchDateMillis = convertStringDateToMillis(jogo.data)
            ?: return Toast.makeText(this, "Data inválida", Toast.LENGTH_SHORT).show()

        val notifyTime = matchDateMillis - FIVE_MINUTES_IN_MILLIS

        if (notifyTime <= System.currentTimeMillis()) {
            return Toast.makeText(this, "Esse jogo já passou.", Toast.LENGTH_SHORT).show()
        }

        val title = "⚽ Lembrete de Jogo!"
        val content = "${jogo.nome} começa em 5 minutos!"

        scheduleNotification(this, notifyTime, title, content)

        Toast.makeText(this, "🔔 Notificação agendada para ${jogo.nome}", Toast.LENGTH_LONG).show()
    }

    // ---------------------------------------------
    // AGENDAR TODOS OS JOGOS
    // ---------------------------------------------
    private fun scheduleAllGameNotifications(selecao: Selecao) {
        var count = 0

        for (jogo in selecao.jogos) {
            val matchDateMillis = convertStringDateToMillis(jogo.data)

            val notifyTime = matchDateMillis?.minus(FIVE_MINUTES_IN_MILLIS)

            if (notifyTime != null && notifyTime > System.currentTimeMillis()) {

                val title = "⚽ Lembrete de Jogo!"
                val content = "${jogo.nome} começa em 5 minutos!"

                scheduleNotification(this, notifyTime, title, content)
                count++
            }
        }

        Toast.makeText(
            this,
            "🔔 $count notificações agendadas.",
            Toast.LENGTH_LONG
        ).show()
    }

    // ---------------------------------------------
    // AGENDAMENTO REAL VIA ALARM MANAGER
    // ---------------------------------------------
    private fun scheduleNotification(
        context: Context,
        timeMillis: Long,
        title: String,
        content: String
    ) {
        val intent = Intent(context, NotificationReceiver::class.java)
        intent.putExtra("title", title)
        intent.putExtra("content", content)
        intent.putExtra("whenMillis", timeMillis)

        val requestCode = (timeMillis xor (timeMillis.ushr(32))).toInt()

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        Log.d(
            TAG,
            "Agendando notificação: $title request=$requestCode data=${Date(timeMillis)}"
        )

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            timeMillis,
            pendingIntent
        )
    }
}
