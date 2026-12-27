package io.github.johnniemattos.petshopcrm.contato;

/**
 * Situação de um contato. Os nomes são idênticos aos valores aceitos pela
 * restrição {@code contato_status_check} (docs/dicionario-de-dados.md, seção 9),
 * por isso estão em minúsculas: o valor gravado no banco é o próprio nome.
 */
public enum StatusContato {

    /** Contato a ser realizado (estado inicial). */
    pendente,

    /** Contato realizado com o cliente. */
    realizado,

    /** Tentativa realizada, sem contato com o cliente. */
    nao_atendeu,

    /** Contato dispensado (manualmente ou porque o cliente voltou a comprar). */
    cancelado
}
