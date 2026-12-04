
package com.example.myfinance.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.myfinance.R
import com.example.myfinance.utils.*

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {

    val auth = remember { FirebaseAuth.getInstance() }

    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var mostrarSenha by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(false) }
    var modoCadastro by remember { mutableStateOf(false) }

    fun autenticar() {
        val emailInformado = email.trim()

        if (emailInformado.isBlank() || senha.isBlank()) {
            erro = "Preencha o e-mail e a senha."
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(emailInformado).matches()) {
            erro = "Digite um e-mail válido."
            return
        }

        if (modoCadastro && senha.length < 6) {
            erro = "A senha precisa ter pelo menos 6 caracteres."
            return
        }

        carregando = true
        erro = ""

        val tarefa = if (modoCadastro) {
            auth.createUserWithEmailAndPassword(emailInformado, senha)
        } else {
            auth.signInWithEmailAndPassword(emailInformado, senha)
        }

        tarefa.addOnCompleteListener { resultado ->
            carregando = false

            if (resultado.isSuccessful) {
                onLoginSuccess()
            } else {
                erro = when (val excecao = resultado.exception) {
                    is FirebaseAuthWeakPasswordException ->
                        "Escolha uma senha mais segura."

                    is FirebaseAuthUserCollisionException ->
                        "Este e-mail já possui uma conta."

                    is FirebaseAuthException -> when (excecao.errorCode) {
                        "ERROR_INVALID_EMAIL" ->
                            "O e-mail informado é inválido."

                        "ERROR_USER_DISABLED" ->
                            "Esta conta foi desativada."

                        "ERROR_TOO_MANY_REQUESTS" ->
                            "Muitas tentativas. Tente novamente mais tarde."

                        "ERROR_NETWORK_REQUEST_FAILED" ->
                            "Verifique sua conexão com a internet."

                        "ERROR_INVALID_CREDENTIAL",
                        "ERROR_WRONG_PASSWORD",
                        "ERROR_USER_NOT_FOUND" ->
                            "E-mail ou senha incorretos."

                        else ->
                            "Não foi possível autenticar. Tente novamente."
                    }

                    else ->
                        "Não foi possível conectar ao Firebase. Tente novamente."
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fundo)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Spacer(modifier = Modifier.height(30.dp))

        Image(
            painter = painterResource(id = R.drawable.logo_nuvytra),
            contentDescription = "Logo Nuvytra Financy",
            modifier = Modifier.size(130.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Nuvytra Financy",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Verde
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "Seu dinheiro, seu controle.",
            fontSize = 14.sp,
            color = TextoSecundario
        )

        Spacer(modifier = Modifier.height(45.dp))

        Text(
            text = if (modoCadastro) "Crie sua conta" else "Bem-vindo de volta!",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TextoPrincipal,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (modoCadastro) {
                "Cadastre-se para organizar suas finanças."
            } else {
                "Entre na sua conta para continuar."
            },
            fontSize = 14.sp,
            color = TextoSecundario,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(25.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                erro = ""
            },
            label = { Text("E-mail") },
            placeholder = { Text("seuemail@exemplo.com") },
            singleLine = true,
            enabled = !carregando,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Verde,
                focusedLabelColor = Verde,
                cursorColor = Verde
            )
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = senha,
            onValueChange = {
                senha = it
                erro = ""
            },
            label = { Text("Senha") },
            singleLine = true,
            enabled = !carregando,
            visualTransformation = if (mostrarSenha) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                TextButton(
                    onClick = { mostrarSenha = !mostrarSenha }
                ) {
                    Text(
                        text = if (mostrarSenha) "Ocultar" else "Mostrar",
                        color = Verde,
                        fontSize = 12.sp
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Verde,
                focusedLabelColor = Verde,
                cursorColor = Verde
            )
        )

        if (erro.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = erro,
                color = Vermelho,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(25.dp))

        Button(
            onClick = { autenticar() },
            enabled = !carregando,
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Verde,
                contentColor = Branco
            )
        ) {
            if (carregando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Branco,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = if (modoCadastro) "Criar conta" else "Entrar",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(
            onClick = {
                modoCadastro = !modoCadastro
                erro = ""
                senha = ""
            },
            enabled = !carregando
        ) {
            Text(
                text = if (modoCadastro) {
                    "Já possui uma conta? Entrar"
                } else {
                    "Não possui uma conta? Cadastre-se"
                },
                color = Verde
            )
        }

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Organize suas finanças com tranquilidade.",
            fontSize = 12.sp,
            color = TextoSecundario,
            textAlign = TextAlign.Center
        )
    }
}
