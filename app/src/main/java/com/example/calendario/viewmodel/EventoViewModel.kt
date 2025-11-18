package com.example.calendario.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calendario.model.EventoCalendario
import com.example.calendario.repository.EventoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// O `ViewModel` é um componente crucial da arquitetura Android moderna. Sua principal função é
// armazenar e gerenciar dados relacionados à UI de uma forma que sobreviva a mudanças de configuração,
// como a rotação da tela. Quando a Activity ou o Composable é destruído e recriado,
// o ViewModel associado a ele permanece intacto, preservando o estado.
class EventoViewModel : ViewModel() {

    // Cria uma instância do nosso repositório. O ViewModel não fala diretamente com o Firebase;
    // ele delega todas as operações de dados (buscar, adicionar, deletar) para o repositório.
    // Isso separa as responsabilidades e torna o código mais limpo e testável.
    private val repository = EventoRepository()

    // `_eventos` é um `MutableStateFlow`. Pense nele como uma "caixa" que contém a lista de eventos.
    // A palavra "Mutable" significa que seu valor pode ser alterado (pelo próprio ViewModel).
    // A palavra "Flow" significa que ele é um fluxo de dados assíncrono. A UI pode "observar" esse fluxo
    // para ser notificada sempre que a lista de eventos mudar.
    // É privado (`_`) para que apenas o ViewModel possa modificar a lista.
    private val _eventos = MutableStateFlow<List<EventoCalendario>>(emptyList())
    
    // `eventos` é a versão pública e somente leitura (`asStateFlow()`) do `_eventos`.
    // A UI (nossas telas) vai observar esta variável. `asStateFlow` a transforma em um `StateFlow`,
    // que não pode ser modificado de fora, garantindo que apenas o ViewModel controle o estado.
    val eventos = _eventos.asStateFlow()

    // A função para carregar os eventos do repositório.
    // Ela é chamada pela UI (CalendarioScreen) de forma segura, quando o usuário está logado.
    fun carregarEventos() {
        // `viewModelScope` é um CoroutineScope especial fornecido pela biblioteca do ViewModel.
        // Qualquer corrotina lançada neste escopo é automaticamente cancelada quando o ViewModel é destruído.
        // Isso evita memory leaks e trabalho desnecessário.
        viewModelScope.launch {
            // Chama a função `suspend` do repositório para buscar os dados do Firebase.
            // O resultado (a lista de eventos) é então colocado dentro do `_eventos`.flow.
            // Qualquer Composable que esteja observando `eventos` com `collectAsState()` será
            // automaticamente recomposto (redesenhado) para exibir a nova lista.
            _eventos.value = repository.buscarTodosEventos()
        }
    }

    // Busca um único evento da lista já carregada na memória. Não precisa de chamada ao banco.
    fun buscarEventoPorId(id: String): EventoCalendario? {
        return _eventos.value.find { it.id == id }
    }

    // Adiciona um novo evento.
    fun adicionarEvento(evento: EventoCalendario) {
        viewModelScope.launch {
            repository.adicionarEvento(evento) // Primeiro, envia o novo evento para o repositório (que o salvará no Firebase).
            carregarEventos() // Depois, recarrega a lista inteira para garantir que a UI mostre o novo item.
        }
    }

    // Atualiza um evento existente.
    fun atualizarEvento(evento: EventoCalendario) {
        viewModelScope.launch {
            repository.atualizarEvento(evento)
            carregarEventos() // Recarrega a lista para refletir a atualização.
        }
    }

    // Deleta um evento.
    fun deletarEvento(eventoId: String) {
        viewModelScope.launch {
            repository.deletarEvento(eventoId)
            carregarEventos() // Recarrega a lista para remover o item deletado.
        }
    }

    // Função para limpar a lista de eventos. É útil ao fazer logout,
    // para garantir que os dados do usuário anterior não "vazem" para a tela de login.
    fun limparEventos() {
        _eventos.value = emptyList()
    }
}
