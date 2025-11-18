package com.example.calendario.repository

import com.example.calendario.model.EventoAniversario
import com.example.calendario.model.EventoCalendario
import com.example.calendario.model.EventoReuniao
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

// A classe `EventoRepository` segue o "Repository Pattern" (Padrão de Repositório).
// Sua única responsabilidade é gerenciar a fonte de dados (neste caso, o Firebase Firestore).
// A UI e o ViewModel não sabem como os dados são salvos; eles apenas pedem ao repositório.
// Isso torna o código mais limpo, organizado e fácil de manter ou até mesmo trocar de banco de dados no futuro.
class EventoRepository {

    // Esta função privada é um atalho para obter a coleção de eventos específica do usuário que está logado.
    // A estrutura do banco de dados é: /usuarios/{userId}/eventos/{eventId}
    // Isso garante que um usuário só possa ver e modificar seus próprios eventos.
    private fun getDbCollection() = FirebaseFirestore.getInstance()
        .collection("usuarios") // Acessa a coleção principal "usuarios".
        .document(Firebase.auth.currentUser!!.uid) // Pega o documento do usuário logado usando seu UID.
        .collection("eventos") // Acessa a sub-coleção "eventos" dentro do documento do usuário.

    // Todas as funções que interagem com o Firestore são `suspend`.
    // Isso significa que elas são funções de longa duração (operações de rede) que podem ser pausadas
    // e retomadas, e só podem ser chamadas de dentro de uma corrotina (como `viewModelScope.launch`).
    suspend fun adicionarEvento(evento: EventoCalendario) {
        try {
            // `getDbCollection().add(evento)` envia o objeto do evento para o Firebase.
            // O Firestore o serializa (converte em seu formato de documento) e o salva, gerando um ID único.
            // `.await()` pausa a corrotina até que a operação de salvamento seja concluída.
            getDbCollection().add(evento).await()
        } catch (e: Exception) {
            // Um bloco `try-catch` é essencial ao lidar com operações de rede.
            // Se o dispositivo estiver offline ou houver um erro no Firebase, a exceção é capturada
            // e uma mensagem é impressa, evitando que o aplicativo crashe.
            println("Erro ao adicionar evento: ${e.message}")
        }
    }

    suspend fun buscarTodosEventos(): List<EventoCalendario> {
        return try {
            // `get()` busca todos os documentos da coleção. `orderBy("data")` os organiza por data.
            val snapshot = getDbCollection().orderBy("data", Query.Direction.ASCENDING).get().await()

            // `mapNotNull` itera sobre cada documento retornado pelo Firebase.
            snapshot.documents.mapNotNull { document ->
                try {
                    // Validações essenciais para robustez.
                    val documentId = document.id // Guarda o ID único do documento.
                    val titulo = document.getString("titulo") ?: return@mapNotNull null // Se não houver título, ignora este evento.
                    val data = document.getLong("data") ?: return@mapNotNull null // Se não houver data, ignora.
                    val tipo = document.getString("tipo")

                    // O coração do polimorfismo na deserialização.
                    // Com base no campo "tipo" do documento, decidimos qual classe Kotlin criar.
                    val evento: EventoCalendario = when (tipo) {
                        "ANIVERSARIO" -> {
                            // `toObject()` é a mágica do Firestore que converte o documento de volta em um objeto Kotlin.
                            EventoAniversario(
                                aniversariante = document.getString("aniversariante") ?: ""
                            )
                        }
                        "REUNIAO" -> {
                            EventoReuniao(
                                local = document.getString("local") ?: "",
                                participantes = (document.get("participantes") as? List<*>)?.mapNotNull { it.toString() } ?: emptyList()
                            )
                        }
                        else -> {
                            EventoCalendario()
                        }
                    }

                    // Passo CRÍTICO que foi melhorado.
                    // Após criar o objeto, preenchemos suas propriedades herdadas (id, titulo, data).
                    // `apply` é uma função de escopo do Kotlin que nos permite fazer isso de forma concisa.
                    return@mapNotNull evento.apply {
                        this.id = documentId
                        this.titulo = titulo
                        this.data = data
                    }

                } catch (e: Exception) {
                    println("Falha ao processar documento ${document.id}: ${e.message}")
                    return@mapNotNull null // Se um documento específico for inválido, ele é ignorado e o resto da lista é carregado.
                }
            }
        } catch (e: Exception) {
            println("Erro ao buscar coleção de eventos: ${e.message}")
            emptyList() // Se a busca inteira falhar, retorna uma lista vazia para não travar o app.
        }
    }

    suspend fun atualizarEvento(evento: EventoCalendario) {
        // O `let` garante que o código só será executado se o `evento.id` não for nulo.
        evento.id?.let { id ->
            try {
                // `document(id)` seleciona o documento específico para atualizar.
                // `set(evento)` substitui completamente o conteúdo do documento no Firebase pelos novos dados do objeto `evento`.
                getDbCollection().document(id).set(evento).await()
            } catch (e: Exception) {
                println("Erro ao atualizar evento: ${e.message}")
            }
        }
    }

    suspend fun deletarEvento(eventoId: String) {
        try {
            // `document(eventoId).delete()` encontra o documento pelo seu ID e o apaga do banco de dados.
            getDbCollection().document(eventoId).delete().await()
        } catch (e: Exception) {
            println("Erro ao deletar evento: ${e.message}")
        }
    }
}
