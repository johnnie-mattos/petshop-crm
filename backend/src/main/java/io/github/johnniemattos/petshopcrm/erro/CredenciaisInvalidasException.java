package io.github.johnniemattos.petshopcrm.erro;

/**
 * Lançada quando o login é recusado. A API responde com o status 401 (Unauthorized).
 */
public class CredenciaisInvalidasException extends RuntimeException {

    public CredenciaisInvalidasException(String mensagem) {
        super(mensagem);
    }
}
