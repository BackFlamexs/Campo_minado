package com.example.campominado_p2

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.ViewTreeObserver
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import kotlin.random.Random

class GameActivity : AppCompatActivity() {

    private lateinit var tvNomeJogador: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvPontuacao: TextView
    private lateinit var tvBombas: TextView        // 💣 novo: contador de bombas
    private lateinit var gridTabuleiro: GridLayout
    private lateinit var btnNovoJogo: Button

    private val SIZE = 64
    private val COLS = 8
    private var mineCount = 10
    private var cellSize = 0

    private val mines    = BooleanArray(SIZE)
    private val revealed = BooleanArray(SIZE)
    private val flagged  = BooleanArray(SIZE)      // 🚩 novo: células com bandeira

    private val cellButtons = arrayOfNulls<Button>(SIZE)

    private var gameOver       = false
    private var currentScore   = 1000
    private var elapsedSeconds = 0
    private var playerName     = ""
    private var flagsPlaced    = 0                 // 🚩 novo: quantas bandeiras foram colocadas

    private val handler = Handler(Looper.getMainLooper())
    private var timerRunnable: Runnable? = null

    // Cores
    private val colorHidden       = Color.parseColor("#455A64")
    private val colorRevealed     = Color.parseColor("#263238")
    private val colorMineClicked  = Color.parseColor("#E53935")
    private val colorMineOther    = Color.parseColor("#B71C1C")
    private val colorFlagged      = Color.parseColor("#F57F17") // 🚩 laranja escuro para bandeira
    private val colorStatusPlaying = Color.parseColor("#90CAF9")
    private val colorStatusWin    = Color.parseColor("#4CAF50")
    private val colorStatusLose   = Color.parseColor("#EF5350")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        playerName = intent.getStringExtra("nome") ?: ""
        mineCount  = intent.getIntExtra("minas", 10)

        tvNomeJogador = findViewById(R.id.tvNomeJogador)
        tvStatus      = findViewById(R.id.tvStatus)
        tvPontuacao   = findViewById(R.id.tvPontuacao)
        tvBombas      = findViewById(R.id.tvBombas)    // 💣 certifique-se de ter esse TextView no XML
        gridTabuleiro = findViewById(R.id.gridTabuleiro)
        btnNovoJogo   = findViewById(R.id.btnNovoJogo)

        val btnVoltar = findViewById<Button>(R.id.btnVoltar)

        tvNomeJogador.text = "Jogador: $playerName"
        btnNovoJogo.setOnClickListener { initGame() }
        btnVoltar.setOnClickListener { finish() }

        gridTabuleiro.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                gridTabuleiro.viewTreeObserver.removeOnGlobalLayoutListener(this)
                cellSize = gridTabuleiro.width / COLS
                val lp = gridTabuleiro.layoutParams as LinearLayout.LayoutParams
                lp.height = cellSize * COLS
                lp.weight = 0f
                gridTabuleiro.layoutParams = lp
                initGame()
            }
        })
    }

    private fun initGame() {
        stopTimer()
        gameOver       = false
        elapsedSeconds = 0
        currentScore   = 1000
        flagsPlaced    = 0                          // 🚩 reseta bandeiras
        mines.fill(false)
        revealed.fill(false)
        flagged.fill(false)                         // 🚩 reseta array de bandeiras

        tvStatus.text = "Jogo em andamento"
        tvStatus.setTextColor(colorStatusPlaying)
        tvPontuacao.text = "1000 pts"
        updateBombCounter()                         // 💣 atualiza contador inicial
        gridTabuleiro.removeAllViews()

        var placed = 0
        while (placed < mineCount) {
            val pos = Random.nextInt(SIZE)
            if (!mines[pos]) { mines[pos] = true; placed++ }
        }

        gridTabuleiro.columnCount = COLS
        gridTabuleiro.rowCount    = COLS

        for (i in 0 until SIZE) {
            val button = Button(this)
            button.text     = ""
            button.textSize = 10f
            button.setPadding(0, 0, 0, 0)
            button.minHeight    = 0
            button.minimumHeight = 0
            setCellBackground(button, colorHidden)

            val params = GridLayout.LayoutParams()
            params.rowSpec    = GridLayout.spec(i / COLS)
            params.columnSpec = GridLayout.spec(i % COLS)
            params.width  = cellSize - 6
            params.height = cellSize - 6
            params.setMargins(3, 3, 3, 3)
            button.layoutParams = params

            val pos = i

            // Toque simples → revelar célula
            button.setOnClickListener { onCellClick(pos) }

            // 🚩 Toque longo → colocar / remover bandeira
            button.setOnLongClickListener {
                onCellLongClick(pos)
                true
            }

            cellButtons[i] = button
            gridTabuleiro.addView(button)
        }

        startTimer()
    }

    // ── Toque simples ──────────────────────────────────────────────────────────
    private fun onCellClick(pos: Int) {
        if (gameOver) return
        if (revealed[pos]) return
        if (flagged[pos]) {                         // 🚩 célula com bandeira não pode ser revelada
            Toast.makeText(this, "Remova a bandeira antes de revelar!", Toast.LENGTH_SHORT).show()
            return
        }

        if (mines[pos]) {
            revealed[pos] = true
            setCellBackground(cellButtons[pos]!!, colorMineClicked)
            cellButtons[pos]?.setTextColor(Color.WHITE)
            cellButtons[pos]?.text = "✕"
            gameOver = true
            stopTimer()
            revealAllMines()
            tvStatus.text = "Você perdeu!"
            tvStatus.setTextColor(colorStatusLose)
            currentScore = 0
            tvPontuacao.text = "0 pts"
            saveGame("derrota")
        } else {
            floodFill(pos)
            if (checkWin()) {
                gameOver = true
                stopTimer()
                tvStatus.text = "Você ganhou!"
                tvStatus.setTextColor(colorStatusWin)
                saveGame("vitoria")
            }
        }
    }

    // 🚩 Toque longo → alterna bandeira ────────────────────────────────────────
    private fun onCellLongClick(pos: Int) {
        if (gameOver) return
        if (revealed[pos]) return                   // célula já revelada não recebe bandeira

        if (flagged[pos]) {
            // Remove bandeira
            flagged[pos] = false
            flagsPlaced--
            setCellBackground(cellButtons[pos]!!, colorHidden)
            cellButtons[pos]?.text = ""
            cellButtons[pos]?.setTextColor(Color.WHITE)
        } else {
            // Coloca bandeira — não deixa colocar mais bandeiras que o total de minas
            if (flagsPlaced >= mineCount) {
                Toast.makeText(this, "Limite de bandeiras atingido!", Toast.LENGTH_SHORT).show()
                return
            }
            flagged[pos] = true
            flagsPlaced++
            setCellBackground(cellButtons[pos]!!, colorFlagged)
            cellButtons[pos]?.text = "🚩"
            cellButtons[pos]?.textSize = 12f
            cellButtons[pos]?.setTextColor(Color.WHITE)
        }

        updateBombCounter()                         // 💣 atualiza contador após cada bandeira
    }

    // 💣 Atualiza o TextView de bombas restantes ───────────────────────────────
    private fun updateBombCounter() {
        val restantes = mineCount - flagsPlaced
        tvBombas.text = "💣 $restantes"

        // Muda a cor conforme o número diminui
        tvBombas.setTextColor(when {
            restantes <= 0           -> Color.parseColor("#EF5350") // vermelho: sem mais bombas
            restantes <= mineCount / 3 -> Color.parseColor("#FFA726") // laranja: poucas restantes
            else                     -> Color.parseColor("#F9A825") // amarelo padrão
        })
    }

    // ── Flood fill (cascata) ───────────────────────────────────────────────────
    private fun floodFill(startPos: Int) {
        val stack = ArrayDeque<Int>()
        stack.add(startPos)
        while (stack.isNotEmpty()) {
            val current = stack.removeLast()
            if (current < 0 || current >= SIZE || revealed[current] || mines[current]) continue
            revealed[current] = true

            // 🚩 Se havia bandeira, remove ela visualmente ao revelar em cascata
            if (flagged[current]) {
                flagged[current] = false
                flagsPlaced--
                updateBombCounter()
            }

            val btn = cellButtons[current]!!
            val adj = adjacentMines(current)
            setCellBackground(btn, colorRevealed)
            if (adj > 0) {
                btn.text = adj.toString()
                btn.setTextColor(numberColor(adj))
            } else {
                btn.text = ""
                btn.setTextColor(Color.WHITE)
                for (n in getNeighbors(current)) {
                    if (!revealed[n] && !mines[n]) stack.add(n)
                }
            }
        }
    }

    private fun revealAllMines() {
        for (i in 0 until SIZE) {
            if (mines[i] && !revealed[i]) {
                setCellBackground(cellButtons[i]!!, colorMineOther)
                cellButtons[i]?.setTextColor(Color.parseColor("#FFCDD2"))
                cellButtons[i]?.text = "✕"
            }
        }
    }

    private fun adjacentMines(pos: Int): Int = getNeighbors(pos).count { mines[it] }

    private fun getNeighbors(pos: Int): List<Int> {
        val row = pos / COLS
        val col = pos % COLS
        val result = mutableListOf<Int>()
        for (dr in -1..1) for (dc in -1..1) {
            if (dr == 0 && dc == 0) continue
            val r = row + dr; val c = col + dc
            if (r in 0 until COLS && c in 0 until COLS) result.add(r * COLS + c)
        }
        return result
    }

    private fun checkWin(): Boolean {
        for (i in 0 until SIZE) {
            if (!mines[i] && !revealed[i]) return false
        }
        return true
    }

    private fun numberColor(n: Int): Int = when (n) {
        1    -> Color.parseColor("#64B5F6")
        2    -> Color.parseColor("#81C784")
        3    -> Color.parseColor("#EF5350")
        4    -> Color.parseColor("#7986CB")
        5    -> Color.parseColor("#FF7043")
        6    -> Color.parseColor("#4DB6AC")
        7    -> Color.parseColor("#F06292")
        else -> Color.parseColor("#90A4AE")
    }

    private fun setCellBackground(button: Button, color: Int) {
        val drawable = GradientDrawable()
        drawable.setColor(color)
        drawable.cornerRadius = 3f
        button.background = drawable
    }

    private fun startTimer() {
        timerRunnable = object : Runnable {
            override fun run() {
                if (!gameOver) {
                    elapsedSeconds++
                    currentScore = maxOf(0, 1000 - elapsedSeconds * 5)
                    tvPontuacao.text = "$currentScore pts"
                    handler.postDelayed(this, 1000)
                }
            }
        }
        handler.postDelayed(timerRunnable!!, 1000)
    }

    private fun stopTimer() {
        timerRunnable?.let { handler.removeCallbacks(it) }
        timerRunnable = null
    }

    private fun saveGame(resultado: String) {
        val partida = Partida(playerName, currentScore, resultado)
        RetrofitClient.api.salvarPartida(partida).enqueue(object : Callback<RespostaApi> {
            override fun onResponse(call: Call<RespostaApi>, response: Response<RespostaApi>) {
                if (!isDestroyed && response.isSuccessful)
                    Toast.makeText(this@GameActivity, "Partida salva!", Toast.LENGTH_SHORT).show()
            }
            override fun onFailure(call: Call<RespostaApi>, t: Throwable) {
                if (!isDestroyed)
                    Toast.makeText(this@GameActivity, "Erro ao salvar partida", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        stopTimer()
    }
}