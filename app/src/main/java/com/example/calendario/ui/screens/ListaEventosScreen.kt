package com.example.calendario.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.calendario.ui.Screen
import com.example.calendario.viewmodel.EventoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
// Este Composable define uma tela simples que mostra todos os eventos em uma única lista.
fun ListaEventosScreen(navController: NavController, viewModel: EventoViewModel) {

    // `collectAsState` é a ponte entre o `StateFlow` do ViewModel e a UI do Compose.
    // A variável `eventos` é um `State<List<EventoCalendario>>`, o que significa que
    // sempre que a lista de eventos no ViewModel for atualizada, esta tela será
    // "recomposta" (redesenhada) automaticamente para refletir os novos dados.
    val eventos by viewModel.eventos.collectAsState()

    // Estrutura básica da tela.
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Todos os Eventos") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { paddingValues ->
        // A `Column` contém a lógica principal da UI.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Estrutura condicional: Verifica se a lista de eventos está vazia.
            if (eventos.isEmpty()) {
                // Se estiver vazia, exibe uma mensagem centralizada.
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nenhum evento encontrado.",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Se a lista contiver eventos, usa uma `LazyColumn` para exibi-los.
                // `LazyColumn` é otimizada para performance, renderizando apenas os itens visíveis na tela.
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    // A função `items` recebe a lista de eventos e cria um item de UI para cada um.
                    items(eventos) { evento ->
                        // Para cada `evento` na lista, o Composable `EventoItem` é chamado.
                        // `EventoItem` é um Composable reutilizável que sabe como exibir um único evento.
                        // O `onClick` listener navega para a tela de detalhes daquele evento específico.
                        EventoItem(evento = evento, onClick = {
                            evento.id?.let { id ->
                                navController.navigate(Screen.DetalheEvento.createRoute(id))
                            }
                        })
                    }
                }
            }
        }
    }
}
