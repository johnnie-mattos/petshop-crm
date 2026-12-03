package io.github.johnniemattos.petshopcrm.erro;

/**
 * Lançada quando a operação conflita com dados já existentes
 * (ex.: CPF já cadastrado). A API responde com o status 409 (Conflict).
 */
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}