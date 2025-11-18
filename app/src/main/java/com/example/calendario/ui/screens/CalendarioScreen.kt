package com.example.calendario.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.calendario.model.EventoCalendario
import com.example.calendario.ui.Screen
import com.example.calendario.viewmodel.EventoViewModel
import java.text.SimpleDateFormat
import java.util.*

// A anotação `@OptIn` é usada para nos permitir usar APIs que são marcadas como experimentais.
// Neste caso, `ExperimentalMaterial3Api` é necessária para usar componentes como `DatePicker` e `TopAppBar`.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarioScreen(navController: NavController, viewModel: EventoViewModel) {
    // `collectAsState()` é uma função de extensão crucial que converte um `StateFlow` do ViewModel
    // em um `State` do Compose. Isso significa que, sempre que a lista de eventos no ViewModel mudar,
    // este Composable será automaticamente "recomposto" (redesenhado) com os novos dados.
    val eventos by viewModel.eventos.collectAsState()

    // `rememberDatePickerState()` cria e "lembra" o estado para o Composable `DatePicker`.
    // Ele gerencia qual data está selecionada, o mês exibido, etc.
    val datePickerState = rememberDatePickerState()

    // Lógica para extrair a data selecionada do `datePickerState`.
    // O DatePicker retorna a data em milissegundos e em fuso horário UTC (Tempo Universal Coordenado).
    // É essencial converter este valor para o fuso horário local do dispositivo para evitar
    // que a data mude para o dia anterior, dependendo da hora.
    val selectedDateMillis = datePickerState.selectedDateMillis?.let {
        val calendarUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        calendarUtc.timeInMillis = it

        val calendarLocal = Calendar.getInstance()
        calendarLocal.set(
            calendarUtc.get(Calendar.YEAR),
            calendarUtc.get(Calendar.MONTH),
            calendarUtc.get(Calendar.DAY_OF_MONTH)
        )
        calendarLocal.timeInMillis
    } ?: System.currentTimeMillis() // Se nenhuma data for selecionada, usa a data/hora atual como padrão.

    // Esta variável `remember` é otimizada. Ela recalcula `eventosDoDia` apenas se `selectedDateMillis` ou `eventos` mudarem.
    // Isso evita o re-cálculo desnecessário a cada recomposição, melhorando a performance.
    val eventosDoDia = remember(selectedDateMillis, eventos) {
        // Pega a data selecionada e a zera para o início do dia para comparação.
        val calSelecionado = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
        // Filtra a lista completa de eventos, retornando apenas aqueles que ocorrem no mesmo dia do que o `calSelecionado`.
        eventos.filter { evento ->
            val calEvento = Calendar.getInstance().apply { timeInMillis = evento.data }
            calSelecionado.get(Calendar.YEAR) == calEvento.get(Calendar.YEAR) &&
                    calSelecionado.get(Calendar.DAY_OF_YEAR) == calEvento.get(Calendar.DAY_OF_YEAR)
        }
    }

    // Estrutura principal da tela com a barra superior e o botão de ação flutuante.
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meu Calendário") },
                actions = { // `actions` são os ícones/botões que aparecem no lado direito da barra.
                    IconButton(onClick = { navController.navigate(Screen.Settings.route) }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Configurações"
                        )
                    }
                }
            )
        },
        floatingActionButton = { // O botão redondo que "flutua" sobre o conteúdo.
            FloatingActionButton(onClick = {
                // Navega para a tela de criação, passando a data atualmente selecionada no calendário.
                navController.navigate(Screen.CriarEvento.createRoute(selectedDateMillis, null))
            }) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar Evento")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues) // Garante que o conteúdo não fique sobreposto pela TopAppBar.
        ) {
            // O Composable `DatePicker` do Material 3, que mostra o calendário.
            DatePicker(
                state = datePickerState, // O estado que controla o calendário.
                title = null, // Remove o texto do título padrão.
                headline = null, // Remove o texto do cabeçalho padrão.
                showModeToggle = false, // Esconde o botão para alternar entre calendário e seletor de texto.
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            // Uma linha divisória para separar o calendário da lista de eventos.
            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // Lógica condicional para a UI.
            if (eventosDoDia.isEmpty()) {
                // Se não houver eventos para o dia selecionado, mostra uma mensagem centralizada.
                Box(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nenhum evento para este dia.\nToque em '+' para adicionar um.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Se houver eventos, mostra-os em uma `LazyColumn`.
                // `LazyColumn` é a versão do Compose para `RecyclerView`. Ela é "preguiçosa" (lazy),
                // o que significa que ela só renderiza os itens que estão atualmente visíveis na tela,
                // tornando-a extremamente eficiente para listas longas.
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    // A função `items` é o coração da `LazyColumn`. Ela recebe uma lista
                    // e executa o bloco de código para cada item da lista.
                    items(eventosDoDia) { evento ->
                        // Para cada evento, renderiza nosso Composable reutilizável `EventoItem`.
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

@Composable
fun EventoItem(evento: EventoCalendario, onClick: () -> Unit) {
    val dataFormatada = remember(evento.data) {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        sdf.format(Date(evento.data))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = evento.titulo, style = MaterialTheme.typography.titleMedium)
            Text(text = dataFormatada, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
