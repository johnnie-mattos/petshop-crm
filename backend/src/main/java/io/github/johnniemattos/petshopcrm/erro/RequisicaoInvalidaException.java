package io.github.johnniemattos.petshopcrm.erro;

/**
 * Lançada quando os dados da requisição violam uma regra de negócio verificável
 * apenas no serviço (ex.: desconto maior que o valor bruto do item).
 * A API responde com o status 400 (Bad Request).
 */
public class RequisicaoInvalidaException extends RuntimeException {

    public RequisicaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
