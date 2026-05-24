package com.example.campominado_p2

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PartidaAdapter(private val partidas: List<Partida>) :
    RecyclerView.Adapter<PartidaAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNome: TextView      = view.findViewById(R.id.tvNome)
        val tvPontuacao: TextView = view.findViewById(R.id.tvPontuacao)
        val tvData: TextView      = view.findViewById(R.id.tvData)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_partida, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val partida = partidas[position]
        holder.tvNome.text      = partida.nome
        holder.tvPontuacao.text = "${partida.pontuacao} pts"

        val resultado = if (partida.resultado == "vitoria") "vitória" else "derrota"
        val dataStr   = partida.data ?: "-"          // trata o nullable com segurança
        holder.tvData.text = "$resultado  ·  $dataStr"

        val scoreColor = if (partida.resultado == "vitoria")
            Color.parseColor("#4CAF50")
        else
            Color.parseColor("#EF5350")
        holder.tvPontuacao.setTextColor(scoreColor)
    }

    override fun getItemCount(): Int = partidas.size
}