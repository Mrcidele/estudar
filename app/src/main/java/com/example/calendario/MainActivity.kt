package com.example.calendario

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.calendario.ui.AppNavigation
import com.example.calendario.ui.theme.CalendarioTheme
import com.google.firebase.Firebase
import com.google.firebase.initialize

// `MainActivity` é a porta de entrada para a sua aplicação Android.
// Ela herda de `ComponentActivity`, que é a classe base para atividades que usam Jetpack Compose.
class MainActivity : ComponentActivity() {

    // `onCreate` é o primeiro método a ser chamado quando a sua atividade é criada.
    // É aqui que toda a configuração inicial da sua aplicação acontece.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState) // Chama a implementação da classe pai.

        // Esta é uma linha CRÍTICA para aplicações que usam Firebase.
        // `Firebase.initialize(this)` inicializa todas as bibliotecas do Firebase que você adicionou
        // ao projeto, usando o contexto da aplicação. Sem esta linha, qualquer tentativa de
        // acessar o Firebase (como `Firebase.auth` ou `Firebase.firestore`) resultaria em um crash.
        Firebase.initialize(this)

        // `enableEdgeToEdge()` é um recurso moderno que permite que o conteúdo do seu app
        // se estenda por toda a tela, incluindo as áreas atrás das barras de status e navegação,
        // proporcionando uma experiência mais imersiva.
        enableEdgeToEdge()

        // `setContent` é a função principal do Jetpack Compose em uma atividade.
        // O bloco de código dentro dela define qual será a UI (User Interface) desta atividade.
        setContent {
            // `CalendarioTheme` é um Composable que aplica o tema visual (cores, fontes, formas)
            // a todos os Composables filhos. É aqui que você define o design da sua aplicação.
            CalendarioTheme {
                // `AppNavigation()` é o Composable que definimos para gerenciar todas as telas
                // e a navegação entre elas. Ao colocar ele aqui, estamos efetivamente entregando
                // o controle da UI para o nosso sistema de navegação.
                AppNavigation()
            }
        }
    }
}
