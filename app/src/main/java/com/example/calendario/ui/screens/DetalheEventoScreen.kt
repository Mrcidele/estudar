package com.example.calendario.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.calendario.model.EventoAniversario
import com.example.calendario.model.EventoCalendario
import com.example.calendario.model.EventoReuniao
import com.example.calendario.ui.Screen 
import com.example.calendario.viewmodel.EventoViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
// A função principal (Composable) que constrói a tela de detalhes.
// Recebe o NavController para navegar entre telas, o ViewModel para acessar os dados
// e o eventoId, que é o ID do evento específico que queremos mostrar.
fun DetalheEventoScreen(
    navController: NavController,
    viewModel: EventoViewModel,
    eventoId: String?
) {
    // Cria uma variável de estado para armazenar os detalhes do evento.
    // `remember` garante que o estado `evento` sobreviva a recomposições da tela.
    // `mutableStateOf` torna a variável observável; qualquer mudança nela fará a UI redesenhar.
    var evento by remember { mutableStateOf<EventoCalendario?>(null) }

    // `LaunchedEffect` é um Composable para executar "side-effects" (efeitos colaterais),
    // como chamadas de rede ou de banco de dados, de forma segura no ciclo de vida da UI.
    // Ele executa o bloco de código quando a "key" (neste caso, `eventoId`) muda.
    // Isso garante que, se um novo eventoId for recebido, os dados serão recarregados.
    // Esta é a maneira correta de carregar dados de forma assíncrona ao entrar na tela.
    LaunchedEffect(eventoId) {
        if (eventoId != null) {
            // Busca o evento no ViewModel usando o ID e atualiza a variável de estado `evento`.
            // A atualização de `evento` aciona uma recomposição, mostrando os dados na tela.
            evento = viewModel.buscarEventoPorId(eventoId)
        }
    }

    // `Scaffold` é um layout básico do Material Design que fornece estrutura para a tela,
    // como a TopAppBar (barra superior) e a área de conteúdo principal.
    Scaffold(
        topBar = {
            // `TopAppBar` é o Composable para a barra no topo da tela.
            TopAppBar(
                // O título da barra é dinâmico: mostra o título do evento ou "Detalhes" se o evento ainda não carregou.
                title = { Text(evento?.titulo ?: "Detalhes") },
                // O `navigationIcon` é o ícone à esquerda no TopAppBar, geralmente para voltar.
                navigationIcon = {
                    // `IconButton` cria um botão clicável que contém um ícone.
                    IconButton(onClick = { navController.popBackStack() }) { // O listener `onClick` define o que acontece ao clicar.
                        // `navController.popBackStack()` é a ação de navegação que remove a tela atual da pilha e volta para a anterior.
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar") // O `Icon` exibe uma imagem vetorial. `Icons.AutoMirrored` garante que a seta aponte para a direção certa em layouts da direita para a esquerda.
                    }
                }
            )
        }
    ) { paddingValues -> // `paddingValues` contém o preenchimento necessário para que o conteúdo não fique embaixo da TopAppBar.
        // `Box` é um container simples que permite empilhar ou alinhar seus filhos.
        Box(
            modifier = Modifier
                .fillMaxSize() // Ocupa todo o espaço disponível.
                .padding(paddingValues) // Aplica o preenchimento seguro do Scaffold.
                .padding(16.dp) // Adiciona um preenchimento extra de 16dp nas bordas.
        ) {
            // `Column` arranja seus filhos verticalmente, um abaixo do outro.
            Column(modifier = Modifier.fillMaxSize()) {
                // Estrutura de controle: se o evento ainda não foi carregado (`evento == null`), mostra um texto de "carregando".
                if (evento == null) {
                    Text("Evento não encontrado ou carregando...")
                } else {
                    // Se o evento já foi carregado, chama o Composable `DetalheConteudo` para mostrar os detalhes.
                    // O operador `!!` (not-null assertion) é usado aqui porque temos certeza que `evento` não é nulo dentro deste `else`.
                    DetalheConteudo(evento!!)

                    // `Spacer` com `weight` é um truque de layout poderoso.
                    // Em uma `Column`, ele cria um espaço flexível que empurra todo o conteúdo abaixo dele para o fundo da tela.
                    Spacer(modifier = Modifier.weight(1f))

                    // `Row` arranja seus filhos horizontalmente, um ao lado do outro.
                    Row(modifier = Modifier.fillMaxWidth()) {
                        // Primeiro botão: Editar
                        Button(
                            // O `onClick` (listener) é acionado quando o botão é clicado.
                            onClick = {
                                // Navega para a tela de criação/edição. A rota é construída dinamicamente.
                                // Passamos a data do evento (`evento!!.data`) e o ID do evento (`evento?.id`)
                                // como parâmetros na rota, para que a outra tela saiba o que editar.
                                navController.navigate(Screen.CriarEvento.createRoute(evento!!.data, evento?.id))
                            },
                            modifier = Modifier.weight(1f) // `weight(1f)` em uma `Row` faz o botão ocupar uma parte igual do espaço horizontal disponível.
                        ) {
                            Icon(Icons.Default.Edit, "Editar") // Adiciona o ícone de lápis ao botão.
                            Spacer(modifier = Modifier.width(8.dp)) // Um pequeno espaço entre o ícone e o texto.
                            Text("Editar")
                        }

                        Spacer(modifier = Modifier.width(16.dp)) // Espaço entre os dois botões.

                        // Segundo botão: Excluir
                        Button(
                            onClick = {
                                // O `let` é uma forma segura de executar código apenas se `eventoId` não for nulo.
                                eventoId?.let {
                                    viewModel.deletarEvento(it) // Chama a função para deletar o evento no ViewModel.
                                    navController.popBackStack() // Volta para a tela anterior após a exclusão.
                                }
                            },
                            // `colors` permite customizar a aparência do botão.
                            // Aqui, usamos `MaterialTheme.colorScheme.error` para dar ao botão uma cor vermelha, indicando uma ação destrutiva.
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Delete, "Excluir")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Excluir")
                        }
                    }
                }
            }
        }
    }
}

// Este é um Composable "burro" e reutilizável. Ele não tem lógica, apenas recebe um objeto `evento` e o exibe.
// Isso é uma boa prática para separar a lógica de estado da lógica de UI.
@Composable
fun DetalheConteudo(evento: EventoCalendario) {
    // `remember` com uma chave (`evento.data`) é uma otimização.
    // O bloco de código só será re-executado se a chave (`evento.data`) mudar.
    // Como formatar datas pode ser custoso, evitamos fazer isso em toda recomposição.
    val dataFormatada = remember(evento.data) {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        sdf.format(Date(evento.data))
    }

    // Uma série de `Text` Composables para exibir as informações do evento.
    Text(text = "Título: ${evento.titulo}", style = MaterialTheme.typography.titleLarge)
    Text(text = "Data: $dataFormatada", style = MaterialTheme.typography.bodyMedium)
    Text(text = "Tipo: ${evento.tipo}", style = MaterialTheme.typography.bodyMedium)

    // `exibirDetalhes()` é um método do próprio objeto `EventoCalendario`.
    // Isso demonstra polimorfismo: cada tipo de evento (Aniversario, Reuniao) pode ter sua própria implementação dessa função.
    Text(text = "Detalhes: ${evento.exibirDetalhes()}", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 16.dp))

    // A estrutura `when` é o "switch-case" do Kotlin. É uma forma poderosa de tratar diferentes tipos.
    // Aqui, verificamos o tipo real do objeto `evento` em tempo de execução.
    when (evento) {
        // Se o evento for do tipo `EventoAniversario`, mostra um campo extra.
        is EventoAniversario -> {
            Text("Aniversariante: ${evento.aniversariante}", style = MaterialTheme.typography.bodyMedium)
        }
        // Se for do tipo `EventoReuniao`, mostra dois campos extras.
        is EventoReuniao -> {
            Text("Local: ${evento.local}", style = MaterialTheme.typography.bodyMedium)
            Text("Participantes: ${evento.participantes.joinToString()}", style = MaterialTheme.typography.bodyMedium)
        }
    }

}
