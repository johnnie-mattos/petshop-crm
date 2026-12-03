package io.github.johnniemattos.petshopcrm.erro;

/**
 * Lançada quando o recurso solicitado não existe (ex.: cliente com id inexistente).
 * A API responde com o status 404 (Not Found).
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}