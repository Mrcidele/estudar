package com.example.calendario.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.calendario.viewmodel.EventoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
// Este Composable define a tela de "Configurações".
fun SettingsScreen(navController: NavController, viewModel: EventoViewModel) {

    // `remember` para uma variável de estado que controla a visibilidade do diálogo de confirmação.
    // A tela "lembra" se o diálogo deve estar visível ou não entre as recomposições.
    var showDialog by remember { mutableStateOf(false) }

    // Estrutura condicional: O `AlertDialog` só será "composto" (adicionado à árvore de UI)
    // se a variável `showDialog` for `true`.
    if (showDialog) {
        // `AlertDialog` é um Composable do Material Design para mostrar diálogos de alerta importantes.
        AlertDialog(
            onDismissRequest = { showDialog = false }, // Define o que acontece quando o usuário clica fora do diálogo ou aperta o botão "Voltar".
            title = { Text("Confirmar Exclusão") },
            text = { Text("Você tem certeza de que deseja apagar TODOS os eventos? Esta ação não pode ser desfeita.") },
            confirmButton = { // O botão de confirmação, para a ação principal.
                TextButton(
                    onClick = {
                        // O listener de clique que executa a ação destrutiva.
                        viewModel.deletarTodosEventos() // Chama a função no ViewModel para apagar os dados.
                        showDialog = false // Fecha o diálogo após a confirmação.
                    }
                ) {
                    Text("Apagar Tudo")
                }
            },
            dismissButton = { // O botão de dispensa, para cancelar a ação.
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // `Scaffold` para a estrutura principal da tela.
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configurações") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { paddingValues ->
        // `Column` para organizar os itens de configuração verticalmente.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Título para a primeira seção de configurações.
            Text(
                text = "Gerenciamento de Dados",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Chama nosso item de configuração reutilizável.
            SettingsItem(
                icon = Icons.Default.Delete, // Ícone de lixeira.
                title = "Limpar todos os eventos",
                subtitle = "Apaga permanentemente todos os eventos do calendário.",
                onClick = {
                    // O listener `onClick` para este item muda o estado `showDialog` para `true`,
                    // o que faz com que o `AlertDialog` definido acima seja exibido.
                    showDialog = true
                }
            )

            Spacer(modifier = Modifier.height(24.dp)) // Espaço vertical entre as seções.

            // Título para a segunda seção.
            Text(
                text = "Sobre",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            SettingsItem(
                icon = Icons.Default.Build,
                title = "Versão do Aplicativo",
                subtitle = "1.0.0",
                onClick = { /* Não faz nada ao clicar */ }
            )
        }
    }
}

@Composable
// Este é um Composable reutilizável para criar um item de configuração padrão.
// Receber os dados (ícone, título, etc.) como parâmetros o torna flexível e fácil de usar em qualquer lugar.
// O `onClick` é uma função lambda, permitindo que quem chama o `SettingsItem` defina o que acontece ao clicar.
fun SettingsItem(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    // O `Card` é usado como um container para o item, dando uma leve separação visual.
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick), // O `clickable` torna todo o card clicável e executa a função `onClick`.
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp), // Sem elevação para um visual mais plano.
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface) // Cor de fundo sutil.
    ) {
        // `Row` para alinhar o ícone e os textos horizontalmente.
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically // Alinha o ícone e a coluna de textos verticalmente ao centro.
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null, // Nula porque o texto ao lado descreve a ação.
                tint = MaterialTheme.colorScheme.primary // Cor do ícone.
            )
            Spacer(modifier = Modifier.width(16.dp)) // Espaço entre o ícone e os textos.
            // `Column` para empilhar o título e o subtítulo verticalmente.
            Column {
                Text(text = title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant // Uma cor mais suave para o subtítulo.
                )
            }
        }
    }
}
