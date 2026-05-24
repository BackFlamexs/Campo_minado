package com.example.campominado_p2

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButtonToggleGroup

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etNome = findViewById<EditText>(R.id.etNome)
        val tvNomeExibido = findViewById<TextView>(R.id.tvNomeExibido)
        val btnJogar = findViewById<Button>(R.id.btnJogar)
        val btnHistorico = findViewById<Button>(R.id.btnHistorico)
        val toggleDificuldade = findViewById<MaterialButtonToggleGroup>(R.id.toggleDificuldade)

        toggleDificuldade.check(R.id.btnMedio)

        etNome.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                tvNomeExibido.text = if (s.isNullOrEmpty()) "" else "Ola, $s!"
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnJogar.setOnClickListener {
            val nome = etNome.text.toString().trim()
            if (nome.isEmpty()) {
                Toast.makeText(this, "Digite seu nome para jogar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val minas = when (toggleDificuldade.checkedButtonId) {
                R.id.btnFacil -> 5
                R.id.btnDificil -> 20
                else -> 10
            }
            val intent = Intent(this, GameActivity::class.java)
            intent.putExtra("nome", nome)
            intent.putExtra("minas", minas)
            startActivity(intent)
        }

        btnHistorico.setOnClickListener {
            val nome = etNome.text.toString().trim()
            val intent = Intent(this, HistoryActivity::class.java)
            intent.putExtra("nome", nome)
            startActivity(intent)
        }
    }
}
