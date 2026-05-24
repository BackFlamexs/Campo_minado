package com.example.campominado_p2

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HistoryActivity : AppCompatActivity() {

    private lateinit var tvNomeJogador: TextView
    private lateinit var rvHistorico: RecyclerView
    private lateinit var tvVazio: TextView
    private var playerName = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        playerName = intent.getStringExtra("nome") ?: ""

        tvNomeJogador = findViewById(R.id.tvNomeJogador)
        rvHistorico   = findViewById(R.id.rvHistorico)
        tvVazio       = findViewById(R.id.tvVazio)

        findViewById<Button>(R.id.btnVoltar).setOnClickListener { finish() }

        tvNomeJogador.text = "Histórico de: $playerName"
        rvHistorico.layoutManager = LinearLayoutManager(this)

        loadHistory()
    }

    private fun loadHistory() {
        // Passa o nome do jogador como query param: historico.php?nome=Allan
        RetrofitClient.api.getHistorico(playerName).enqueue(object : Callback<List<Partida>> {
            override fun onResponse(call: Call<List<Partida>>, response: Response<List<Partida>>) {
                if (isDestroyed) return
                if (response.isSuccessful) {
                    val list = response.body() ?: emptyList()
                    if (list.isEmpty()) {
                        tvVazio.visibility    = View.VISIBLE
                        rvHistorico.visibility = View.GONE
                    } else {
                        tvVazio.visibility    = View.GONE
                        rvHistorico.visibility = View.VISIBLE
                        rvHistorico.adapter   = PartidaAdapter(list)
                    }
                } else {
                    Toast.makeText(this@HistoryActivity, "Erro ao carregar histórico", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<Partida>>, t: Throwable) {
                if (!isDestroyed) {
                    Toast.makeText(this@HistoryActivity, "Erro de conexão: ${t.message}", Toast.LENGTH_LONG).show()
                    tvVazio.visibility    = View.VISIBLE
                    rvHistorico.visibility = View.GONE
                }
            }
        })
    }
}