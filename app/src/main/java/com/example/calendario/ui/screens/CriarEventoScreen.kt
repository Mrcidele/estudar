package com.example.calendario.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.calendario.model.EventoAniversario
import com.example.calendario.model.EventoCalendario
import com.example.calendario.model.EventoReuniao
import com.example.calendario.viewmodel.EventoViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
// Este Composable é responsável por duas tarefas: criar um novo evento ou editar um existente.
// Recebe `dataSelecionada` do `CalendarioScreen` para pré-preencher a data ao criar um novo evento.
fun CriarEventoScreen(
    navController: NavController,
    viewModel: EventoViewModel,
    eventoId: String?,
    dataSelecionada: Long?
) {
    // A lógica principal para determinar se estamos em modo de "edição" ou "criação".
    // Se `eventoId` não for nulo, estamos editando.
    val isEditing = eventoId != null
    // `remember` para armazenar o evento que está sendo editado.
    var eventoToEdit by remember { mutableStateOf<EventoCalendario?>(null) }

    // `rememberSaveable` é usado para os campos do formulário. É como `remember`, mas ele também sobrevive
    // a mudanças de configuração mais drásticas, como o processo do app ser morto pelo sistema.
    var titulo by rememberSaveable { mutableStateOf("") }
    var tipo by rememberSaveable { mutableStateOf("GERAL") }
    var detalhesExtras by rememberSaveable { mutableStateOf("") } // Campo genérico para detalhes de Aniversário ou Reunião.

    // Define a data inicial. Se uma `dataSelecionada` foi passada pela navegação, usa ela.
    // Caso contrário (ex: editando), usa a data atual como padrão.
    val dataInicial = dataSelecionada ?: System.currentTimeMillis()
    var selectedDateMillis by rememberSaveable { mutableStateOf<Long?>(dataInicial) }

    // Variáveis de estado para controlar a visibilidade dos diálogos de data e hora.
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    // Cria e "lembra" o estado do DatePicker do Material 3.
    // `initialSelectedDateMillis` define a data que aparecerá selecionada quando o diálogo abrir.
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
    // Cria e "lembra" o estado do TimePicker.
    val timePickerState = rememberTimePickerState(is24Hour = true)

    // Este `LaunchedEffect` é acionado quando `eventoId` muda. É usado para carregar os dados do evento ao entrar no modo de edição.
    LaunchedEffect(eventoId) {
        if (isEditing) {
            eventoToEdit = viewModel.buscarEventoPorId(eventoId!!)
            // O `let` garante que o código só execute se `eventoToEdit` não for nulo.
            eventoToEdit?.let { evento ->
                // Preenche os campos do formulário com os dados do evento carregado.
                titulo = evento.titulo
                tipo = evento.tipo
                selectedDateMillis = evento.data
                detalhesExtras = when (evento) {
                    is EventoAniversario -> evento.aniversariante
                    is EventoReuniao -> evento.local
                    else -> ""
                }
            }
        }
    }

    // Este `LaunchedEffect` garante que, ao abrir o seletor de hora, ele já mostre a hora e minuto do evento, e não a hora atual.
    LaunchedEffect(showTimePicker) {
        if (showTimePicker) {
            val cal = Calendar.getInstance().apply {
                timeInMillis = selectedDateMillis ?: System.currentTimeMillis()
            }
            timePickerState.hour = cal.get(Calendar.HOUR_OF_DAY)
            timePickerState.minute = cal.get(Calendar.MINUTE)
        }
    }

    // Formata a data e hora selecionadas para exibição no campo de texto.
    val dateTimeFormatter = remember(selectedDateMillis) {
        selectedDateMillis?.let {
            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            sdf.format(Date(it))
        } ?: "Selecione a data"
    }

    // Lista dos tipos de evento para o menu dropdown.
    val tiposDeEvento = listOf("GERAL", "ANIVERSARIO", "REUNIAO")
    var tipoExpanded by remember { mutableStateOf(false) } // Controla a visibilidade do menu dropdown.

    // --- DIÁLOGOS --- 
    // O `DatePickerDialog` só é exibido quando `showDatePicker` é `true`.
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false }, // O que acontece quando o usuário clica fora ou aperta "Voltar".
            confirmButton = {
                // Botão de confirmação que pega a data selecionada e a armazena.
                TextButton(onClick = {
                    showDatePicker = false
                    datePickerState.selectedDateMillis?.let {
                        // O DatePicker do Material 3 retorna a data em UTC. É CRUCIAL converter para o fuso horário local
                        // para evitar pegar o dia anterior, dependendo da hora.
                        val calendarUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = it }
                        val calendarLocal = Calendar.getInstance()
                        calendarLocal.set(
                            calendarUtc.get(Calendar.YEAR),
                            calendarUtc.get(Calendar.MONTH),
                            calendarUtc.get(Calendar.DAY_OF_MONTH)
                        )
                        selectedDateMillis = calendarLocal.timeInMillis
                    }
                    showTimePicker = true // Em seguida, abre o seletor de hora.
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // O seletor de hora é exibido dentro de um `AlertDialog` genérico.
    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Selecione a Hora") },
            text = { TimePicker(state = timePickerState, modifier = Modifier.fillMaxWidth()) },
            confirmButton = {
                TextButton(onClick = {
                    showTimePicker = false
                    // Pega a hora e minuto do `timePickerState` e os combina com a data já selecionada.
                    val cal = Calendar.getInstance().apply {
                        timeInMillis = selectedDateMillis ?: System.currentTimeMillis()
                    }
                    cal.set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                    cal.set(Calendar.MINUTE, timePickerState.minute)
                    selectedDateMillis = cal.timeInMillis
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("Cancelar") } }
        )
    }

    // --- UI PRINCIPAL DA TELA ---
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Editar Evento" else "Criar Novo Evento") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar") } }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            OutlinedTextField(value = titulo, onValueChange = { titulo = it }, label = { Text("Título do Evento") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))

            // Este campo de texto é apenas para exibição e é `readOnly`.
            // O modifier `clickable` faz com que o diálogo de data seja aberto ao tocar no campo.
            OutlinedTextField(
                value = dateTimeFormatter,
                onValueChange = {},
                readOnly = true,
                label = { Text("Data e Hora") },
                trailingIcon = { Icon(Icons.Default.DateRange, "Selecionar Data e Hora") },
                modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }
            )
            Spacer(Modifier.height(8.dp))

            // `ExposedDropdownMenuBox` é o container para um menu dropdown do Material 3.
            ExposedDropdownMenuBox(expanded = tipoExpanded, onExpandedChange = { tipoExpanded = !tipoExpanded }, modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = tipo,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo de Evento") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = tipoExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor() // `menuAnchor` ancora o menu dropdown a este campo.
                )
                ExposedDropdownMenu(expanded = tipoExpanded, onDismissRequest = { tipoExpanded = false }) {
                    tiposDeEvento.forEach { tipoItem ->
                        DropdownMenuItem(text = { Text(tipoItem) }, onClick = { tipo = tipoItem; tipoExpanded = false })
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            // UI condicional: mostra um campo de texto diferente dependendo do `tipo` de evento selecionado.
            if (tipo == "ANIVERSARIO") {
                OutlinedTextField(value = detalhesExtras, onValueChange = { detalhesExtras = it }, label = { Text("Nome do Aniversariante") }, modifier = Modifier.fillMaxWidth())
            } else if (tipo == "REUNIAO") {
                OutlinedTextField(value = detalhesExtras, onValueChange = { detalhesExtras = it }, label = { Text("Local da Reunião") }, modifier = Modifier.fillMaxWidth())
            }

            Spacer(Modifier.height(16.dp))

            Button(
                enabled = selectedDateMillis != null, // O botão só é clicável se uma data tiver sido selecionada.
                onClick = {
                    selectedDateMillis?.let { dataFinal ->
                        if (isEditing) {
                            // Se estiver editando, atualiza o objeto `eventoToEdit` com os novos dados.
                            eventoToEdit?.apply {
                                this.titulo = titulo
                                this.data = dataFinal
                                this.tipo = tipo
                                when (this) {
                                    is EventoAniversario -> this.aniversariante = detalhesExtras
                                    is EventoReuniao -> this.local = detalhesExtras
                                }
                            }?.let { viewModel.atualizarEvento(it) } // Envia o objeto atualizado para o ViewModel.
                        } else {
                            // Se estiver criando, cria um novo objeto de evento baseado no tipo selecionado.
                            val novoEvento = when (tipo) {
                                "ANIVERSARIO" -> EventoAniversario(aniversariante = detalhesExtras).apply { this.titulo = titulo; this.data = dataFinal }
                                "REUNIAO" -> EventoReuniao(local = detalhesExtras, participantes = listOf("Eu")).apply { this.titulo = titulo; this.data = dataFinal }
                                else -> EventoCalendario().apply { this.titulo = titulo; this.data = dataFinal }
                            }
                            viewModel.adicionarEvento(novoEvento) // Envia o novo objeto para o ViewModel.
                        }
                        navController.popBackStack() // Volta para a tela anterior.
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEditing) "Atualizar Evento" else "Salvar Evento")
            }
        }
    }
}
