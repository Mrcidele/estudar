package com.example.calendario.model

import com.google.firebase.firestore.DocumentId

// A palavra-chave `open` na frente de `class` é crucial. Por padrão, as classes em Kotlin são `final`,
// o que significa que elas não podem ser herdadas. `open` permite que outras classes (como EventoAniversario)
// estendam esta classe, reutilizando suas propriedades e funções.
open class EventoCalendario(
    // A anotação `@DocumentId` é uma ferramenta poderosa do Firestore. Ela diz ao Firestore para
    // preencher automaticamente esta propriedade `id` com o ID do documento quando os dados são lidos.
    // Isso nos poupa de ter que extrair o ID manualmente.
    @DocumentId
    var id: String? = null,
    var titulo: String = "",
    var data: Long = 0L, // Armazenar a data como Long (timestamp em milissegundos) é uma prática comum e eficiente.
    var tipo: String = "GERAL" // Um campo para identificar o tipo de evento. Ajuda na deserialização.
) {
    // O Firestore, ao converter um documento do banco de dados em um objeto Kotlin (deserialização),
    // precisa de um construtor vazio (sem argumentos) para criar uma instância inicial do objeto.
    // Depois de criar a instância, ele preenche as propriedades (id, titulo, data, etc.) usando os setters.
    // Sem este construtor, o app crasharia ao tentar ler dados do Firestore.
    constructor() : this(null, "", 0L, "GERAL")

    // Esta função também é `open`, o que significa que as classes filhas podem fornecer sua
    // própria implementação (versão) dela. Isso é polimorfismo.
    // Ela define um comportamento padrão para todos os eventos.
    open fun exibirDetalhes(): String {
        return if (titulo.isNotBlank()) "Evento Padrão: $titulo" else "Evento Padrão"
    }
}

// `data class` é uma classe especial em Kotlin otimizada para armazenar dados.
// Ela gera automaticamente funções úteis como `equals()`, `hashCode()`, e `toString()`.
// `EventoAniversario` herda de `EventoCalendario` usando o operador `:`. Isso significa que
// ela automaticamente possui todas as propriedades e funções de `EventoCalendario` (id, titulo, data, etc.).
data class EventoAniversario(
    var aniversariante: String = ""
) : EventoCalendario() {

    // O bloco `init` é executado no momento em que um objeto `EventoAniversario` é criado.
    // É o lugar perfeito para definir o valor da propriedade `tipo`, que foi herdada da classe pai.
    init {
        tipo = "ANIVERSARIO"
    }

    // A palavra-chave `override` indica que esta função está substituindo a função `exibirDetalhes` da classe pai.
    // Agora, quando chamarmos `exibirDetalhes()` em uma instância de `EventoAniversario`, este código será executado,
    // em vez do código da classe `EventoCalendario`. Isso é polimorfismo em ação.
    override fun exibirDetalhes(): String {
        return "Hoje é dia de festa! Aniversário de $aniversariante! 🥳"
    }
}

// `EventoReuniao` é outra especialização de `EventoCalendario`.
data class EventoReuniao(
    var local: String = "",
    val participantes: List<String> = emptyList()
) : EventoCalendario() {

    init {
        tipo = "REUNIAO"
    }

    // Novamente, sobrescrevemos a função para fornecer detalhes específicos de uma reunião.
    override fun exibirDetalhes(): String {
        // `joinToString` é uma função de extensão útil do Kotlin para formatar os itens de uma lista em uma única String.
        // Ela pega cada nome na lista de `participantes` e os une com uma vírgula e um espaço.
        val listaDeNomes = participantes.joinToString(separator = ", ")
        // Retorna a string final formatada com os detalhes da reunião.
        return "Reunião em '$local'. Participantes: $listaDeNomes."
    }
}
