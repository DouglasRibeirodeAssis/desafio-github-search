package br.com.igorbag.githubsearch.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import br.com.igorbag.githubsearch.R
import br.com.igorbag.githubsearch.data.GitHubService
import br.com.igorbag.githubsearch.domain.Repository
import br.com.igorbag.githubsearch.ui.adapter.RepositoryAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {
    private lateinit var nomeUsuario: EditText
    private lateinit var btnConfirmar: Button
    private lateinit var btnRedefinir: Button
    private lateinit var listaRepositories: RecyclerView
    private lateinit var status: TextView
    private lateinit var progresso: ProgressBar
    private lateinit var githubApi: GitHubService
    private var chamada: Call<List<Repository>>? = null
    private var buscaId = 0
    private val preferencias by lazy { getSharedPreferences("github_search", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        setupView()
        setupRetrofit()
        setupListeners()
        showUserName()
        if (nomeUsuario.text.isNotBlank()) getAllReposByUserName()
    }

    private fun setupView() {
        nomeUsuario = findViewById(R.id.et_nome_usuario)
        btnConfirmar = findViewById(R.id.btn_confirmar)
        btnRedefinir = findViewById(R.id.btn_redefinir)
        listaRepositories = findViewById(R.id.rv_lista_repositories)
        status = findViewById(R.id.tv_status)
        progresso = findViewById(R.id.progresso)
        listaRepositories.layoutManager = LinearLayoutManager(this)
        setupAdapter(emptyList())
    }

    private fun setupListeners() {
        btnConfirmar.setOnClickListener {
            val usuario = nomeUsuario.text.toString().trim()
            if (!usuario.matches(Regex("[A-Za-z0-9](?:[A-Za-z0-9-]{0,37}[A-Za-z0-9])?")) || usuario.contains("--")) {
                nomeUsuario.error = getString(R.string.usuario_invalido)
                return@setOnClickListener
            }
            nomeUsuario.setText(usuario)
            saveUserLocal()
            (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                .hideSoftInputFromWindow(nomeUsuario.windowToken, 0)
            nomeUsuario.clearFocus()
            getAllReposByUserName()
        }
        btnRedefinir.setOnClickListener {
            cancelarBusca()
            preferencias.edit().remove("usuario").apply()
            nomeUsuario.text.clear()
            nomeUsuario.error = null
            setupAdapter(emptyList())
            mostrarStatus(getString(R.string.instrucao))
            nomeUsuario.requestFocus()
        }
    }

    private fun saveUserLocal() {
        preferencias.edit().putString("usuario", nomeUsuario.text.toString().trim()).apply()
    }

    private fun showUserName() {
        nomeUsuario.setText(preferencias.getString("usuario", ""))
    }

    private fun setupRetrofit() {
        githubApi = Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(GitHubService::class.java)
    }

    private fun cancelarBusca() {
        buscaId++
        chamada?.cancel()
        chamada = null
    }

    private fun getAllReposByUserName() {
        cancelarBusca()
        setupAdapter(emptyList())
        mostrarStatus(getString(R.string.carregando), true)
        buscarPagina(nomeUsuario.text.toString().trim(), 1, buscaId, mutableListOf())
    }

    private fun buscarPagina(usuario: String, pagina: Int, id: Int, acumulados: MutableList<Repository>) {
        chamada = githubApi.getAllRepositoriesByUser(usuario, pagina)
        chamada!!.enqueue(object : Callback<List<Repository>> {
            override fun onResponse(call: Call<List<Repository>>, response: Response<List<Repository>>) {
                if (id != buscaId || call.isCanceled) return
                val repos = response.body()
                if (!response.isSuccessful || repos == null) {
                    val mensagem = when (response.code()) {
                        404 -> R.string.usuario_nao_encontrado
                        403, 429 -> R.string.limite_api
                        else -> R.string.erro_busca
                    }
                    mostrarStatus(getString(mensagem))
                    return
                }
                acumulados.addAll(repos)
                val temProxima = response.headers()["Link"]?.contains("rel=\"next\"") == true
                if (temProxima) {
                    buscarPagina(usuario, pagina + 1, id, acumulados)
                } else {
                    setupAdapter(acumulados.toList())
                    mostrarStatus(if (acumulados.isEmpty()) getString(R.string.sem_repositorios)
                        else resources.getQuantityString(R.plurals.total_repositorios, acumulados.size, acumulados.size))
                }
            }

            override fun onFailure(call: Call<List<Repository>>, t: Throwable) {
                if (id != buscaId || call.isCanceled) return
                mostrarStatus(getString(R.string.erro_conexao))
            }
        })
    }

    private fun mostrarStatus(mensagem: String, carregando: Boolean = false) {
        status.text = mensagem
        progresso.visibility = if (carregando) View.VISIBLE else View.GONE
    }

    private fun setupAdapter(list: List<Repository>) {
        listaRepositories.adapter = RepositoryAdapter(list).apply {
            carItemLister = { openBrowser(it.htmlUrl) }
            btnShareLister = { shareRepositoryLink(it.htmlUrl) }
        }
    }

    private fun shareRepositoryLink(urlRepository: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, urlRepository)
            type = "text/plain"
        }
        startActivity(Intent.createChooser(sendIntent, getString(R.string.compartilhar)))
    }

    private fun openBrowser(urlRepository: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(urlRepository)))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.sem_navegador, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        cancelarBusca()
        super.onDestroy()
    }
}
