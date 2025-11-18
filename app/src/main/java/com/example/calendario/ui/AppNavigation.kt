package com.example.calendario.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.calendario.ui.screens.CalendarioScreen
import com.example.calendario.ui.screens.CriarEventoScreen
import com.example.calendario.ui.screens.DetalheEventoScreen
import com.example.calendario.ui.screens.SettingsScreen
import com.example.calendario.viewmodel.EventoViewModel

// A classe `Screen` é uma "sealed class" (classe selada). Isso é uma boa prática para navegação em Compose.
// Ela nos permite definir todas as telas da nossa aplicação como um conjunto finito e bem definido de objetos.
// Cada objeto representa uma rota (uma string única) e fornece uma maneira segura e sem erros de se referir a essa rota no código,
// evitando erros de digitação como navController.navigate("calendarioo_em_vez_de_calendario").
sealed class Screen(val route: String) {
    // Objeto para a tela principal do calendário.
    object Calendario : Screen("calendario")
    // Objeto para a tela de configurações.
    object Settings : Screen("settings")
    
    // Objeto para a tela de detalhes. A rota inclui um "argumento" (`{eventoId}`).
    // Isso significa que, para navegar para esta tela, DEVEMOS fornecer um ID de evento.
    // Ex: "detalhe_evento/12345"
    object DetalheEvento : Screen("detalhe_evento/{eventoId}") {
        // Esta função auxiliar é uma conveniência para construir a rota completa de forma segura.
        // Em vez de construir a string manualmente, chamamos `Screen.DetalheEvento.createRoute("12345")`.
        fun createRoute(eventoId: String) = "detalhe_evento/$eventoId"
    }
    
    // Objeto para a tela de criação/edição. A rota inclui argumentos opcionais (`?dataSelecionada=...&eventoId=...`).
    // O `?` indica que são "query parameters", semelhantes aos de uma URL da web.
    // Eles são opcionais; a tela pode ser aberta sem eles.
    object CriarEvento : Screen("criar_evento?dataSelecionada={dataSelecionada}&eventoId={eventoId}") {
        // Função auxiliar para construir a rota de criação/edição.
        // Recebe a data (como um Long) e um ID de evento (que pode ser nulo, se estivermos criando um novo evento).
        fun createRoute(dataSelecionada: Long, eventoId: String?) = "criar_evento?dataSelecionada=$dataSelecionada&eventoId=$eventoId"
    }
}

// Este é o Composable principal que gerencia toda a navegação do aplicativo.
@Composable
fun AppNavigation() {
    // `rememberNavController()` cria e "lembra" o controlador de navegação. Ele é o cérebro que gerencia a pilha de telas.
    val navController = rememberNavController()
    // `viewModel()` é uma função de extensão do Compose que busca ou cria uma instância do nosso `EventoViewModel`.
    // O ViewModel sobrevive a mudanças de configuração (como rotação de tela) e é compartilhado entre os Composables
    // que o solicitam, garantindo que todos acessem a mesma fonte de dados.
    val eventoViewModel: EventoViewModel = viewModel()
    // Define a tela inicial do nosso aplicativo. Neste caso, a tela do calendário.
    val startDestination = Screen.Calendario.route

    // `NavHost` é o container que exibe o Composable da rota atual.
    // Ele precisa do `navController` para saber qual tela mostrar e do `startDestination` para saber por onde começar.
    NavHost(navController = navController, startDestination = startDestination) {

        // `composable` define uma rota e o Composable que deve ser exibido para essa rota.
        composable(Screen.Calendario.route) {
            // Quando a rota atual for "calendario", o `NavHost` renderizará o `CalendarioScreen`.
            // Passamos o `navController` e o `viewModel` para que a tela possa navegar e acessar os dados.
            CalendarioScreen(
                navController = navController,
                viewModel = eventoViewModel
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                navController = navController,
                viewModel = eventoViewModel
            )
        }

        // Definição da rota para a tela de criação/edição. Esta é mais complexa porque recebe argumentos.
        composable(
            route = Screen.CriarEvento.route,
            // `arguments` define os parâmetros que esta rota espera receber.
            // Precisamos definir o tipo de cada argumento (String, Long, etc.) e se eles são opcionais.
            arguments = listOf(
                navArgument("dataSelecionada") {
                    type = NavType.LongType
                    defaultValue = -1L // Um valor padrão para indicar que nenhuma data foi passada.
                },
                navArgument("eventoId") {
                    type = NavType.StringType
                    nullable = true // O ID do evento é opcional (nulo ao criar um novo evento).
                    defaultValue = null
                }
            )
        ) { backStackEntry -> // `backStackEntry` é um objeto que contém as informações da rota atual, incluindo os argumentos.
            // Extraímos os argumentos do `backStackEntry`.
            val eventoId = backStackEntry.arguments?.getString("eventoId")
            val dataSelecionada = backStackEntry.arguments?.getLong("dataSelecionada")
            
            // Chamamos o Composable da tela, passando os argumentos que extraímos.
            CriarEventoScreen(
                navController = navController,
                viewModel = eventoViewModel,
                eventoId = eventoId,
                dataSelecionada = if (dataSelecionada == -1L) null else dataSelecionada
            )
        }

        // Definição da rota para a tela de detalhes, que também recebe um argumento.
        composable(
            route = Screen.DetalheEvento.route,
            arguments = listOf(navArgument("eventoId") { type = NavType.StringType })
        ) { backStackEntry ->
            val eventoId = backStackEntry.arguments?.getString("eventoId")
            DetalheEventoScreen(
                navController = navController,
                viewModel = eventoViewModel,
                eventoId = eventoId
            )
        }
    }
}
