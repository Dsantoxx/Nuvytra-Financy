package com.example.myfinance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.google.firebase.auth.FirebaseAuth
import com.example.myfinance.database.AppDatabase
import com.example.myfinance.dashboard.DashboardScreen
import com.example.myfinance.historico.HistoricoScreen
import com.example.myfinance.login.LoginScreen
import com.example.myfinance.model.Movimentacao
import com.example.myfinance.movimentacoes.NovaMovimentacaoScreen
import com.example.myfinance.relatorios.RelatoriosScreen
import com.example.myfinance.metas.MetaScreen
import com.example.myfinance.perfil.PerfilScreen
import com.example.myfinance.utils.*

import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Verde,
                    secondary = VerdeDestaque,
                    background = Fundo,
                    surface = Branco,
                    onPrimary = Branco,
                    onBackground = TextoPrincipal
                )
            ) {

                val auth = remember {
                    FirebaseAuth.getInstance()
                }

                var usuarioId by remember {
                    mutableStateOf(auth.currentUser?.uid)
                }

                DisposableEffect(auth) {

                    val listener = FirebaseAuth.AuthStateListener {
                        usuarioId = it.currentUser?.uid
                    }

                    auth.addAuthStateListener(listener)

                    onDispose {
                        auth.removeAuthStateListener(listener)
                    }
                }

                val uid = usuarioId

                if (uid != null) {

                    key(uid) {

                        NuvytraApp(
                            usuarioId = uid,
                            onLogout = {
                                auth.signOut()
                                usuarioId = null
                            }
                        )
                    }

                } else {

                    LoginScreen(
                        onLoginSuccess = {
                            usuarioId = auth.currentUser?.uid
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun NuvytraApp(
    usuarioId: String,
    onLogout: () -> Unit
) {

    val context = LocalContext.current

    val database = remember(context) {
        AppDatabase.getDatabase(context)
    }

    val movimentacaoDao = remember(database) {
        database.movimentacaoDao()
    }

    val scope = rememberCoroutineScope()

    var telaAtual by remember {
        mutableStateOf("dashboard")
    }

    var salvando by remember {
        mutableStateOf(false)
    }

    var erroBanco by remember {
        mutableStateOf("")
    }

    // Carrega os dados do usuario autenticado
    val fluxoMovimentacoes = remember(
        movimentacaoDao,
        usuarioId
    ) {
        movimentacaoDao.listarPorUsuario(usuarioId)
    }

    val movimentacoes by fluxoMovimentacoes.collectAsState(
        initial = emptyList<Movimentacao>()
    )

    // Executa as operacoes do banco de dados
    fun executarOperacao(
        mensagemErro: String,
        operacao: suspend () -> Unit
    ) {
        if (salvando) return

        salvando = true
        erroBanco = ""

        scope.launch {
            try {

                operacao()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                erroBanco = mensagemErro

            } finally {

                salvando = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fundo)
    ) {

        // CABECALHO
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Verde)
                .padding(
                    horizontal = 20.dp,
                    vertical = 18.dp
                )
        ) {

            Text(
                text = "Nuvytra Financy",
                color = Branco,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text = "Seu dinheiro, seu controle.",
                color = VerdeClaro,
                fontSize = 13.sp
            )
        }

        // MENU DE NAVEGACAO
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Branco)
                .horizontalScroll(rememberScrollState())
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            val telas = listOf(
                "dashboard" to "Início",
                "historico" to "Histórico",
                "nova" to "Nova movimentação",
                "relatorios" to "Relatórios",
                "metas" to "Metas",
                "perfil" to "Perfil"
            )

            telas.forEach { (rota, titulo) ->

                Button(
                    onClick = {
                        erroBanco = ""
                        telaAtual = rota
                    },
                    enabled = !salvando,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            if (telaAtual == rota) {
                                Verde
                            } else {
                                VerdeClaro
                            },
                        contentColor =
                            if (telaAtual == rota) {
                                Branco
                            } else {
                                Verde
                            }
                    )
                ) {
                    Text(titulo)
                }
            }
        }

        if (salvando) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (erroBanco.isNotEmpty()) {
            Text(
                text = erroBanco,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(12.dp)
            )
        }

        // CONTEUDO DAS TELAS
        Box(
            modifier = Modifier.weight(1f)
        ) {

            when (telaAtual) {

                "dashboard" -> {
                    DashboardScreen(movimentacoes)
                }

                "historico" -> {

                    HistoricoScreen(
                        movimentacoes = movimentacoes,

                        onEditar = { movimentacao ->

                            executarOperacao(
                                mensagemErro =
                                    "Não foi possível editar a movimentação."
                            ) {

                                if (movimentacao.usuarioId == usuarioId) {
                                    movimentacaoDao.atualizar(
                                        movimentacao
                                    )
                                }
                            }
                        },

                        onExcluir = { movimentacao ->

                            executarOperacao(
                                mensagemErro =
                                    "Não foi possível excluir a movimentação."
                            ) {

                                movimentacaoDao.excluir(
                                    id = movimentacao.id,
                                    usuarioId = usuarioId
                                )
                            }
                        }
                    )
                }

                "nova" -> {

                    NovaMovimentacaoScreen(

                        onSalvar = { novaMovimentacao ->

                            executarOperacao(
                                mensagemErro =
                                    "Não foi possível salvar a movimentação."
                            ) {

                                movimentacaoDao.inserir(
                                    novaMovimentacao.copy(
                                        id = 0,
                                        usuarioId = usuarioId
                                    )
                                )

                                telaAtual = "historico"
                            }
                        },

                        onCancelar = {
                            if (!salvando) {
                                erroBanco = ""
                                telaAtual = "dashboard"
                            }
                        }
                    )
                }

                "relatorios" -> {
                    RelatoriosScreen(movimentacoes)
                }

                "metas" -> {
                    MetaScreen()
                }

                "perfil" -> {
                    PerfilScreen(
                        onLogout = {
                            if (!salvando) {
                                onLogout()
                            }
                        }
                    )
                }
            }
        }

        // SAIR DA CONTA
        Button(
            onClick = onLogout,
            enabled = !salvando,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),
            colors = ButtonDefaults.buttonColors(
                containerColor = Verde
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Sair da conta")
        }
    }
}
