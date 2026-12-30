package io.github.johnniemattos.petshopcrm.acesso;

import io.github.johnniemattos.petshopcrm.funcionario.Funcionario;

/**
 * Funcionário exibido na tela de entrada.
 *
 * @param temSenha {@code false} indica primeiro acesso: a senha ainda será criada
 */
public record FuncionarioDeAcessoResponse(Long id, String nome, boolean temSenha) {

    public static FuncionarioDeAcessoResponse de(Funcionario funcionario) {
        return new FuncionarioDeAcessoResponse(funcionario.getId(), funcionario.getNome(), funcionario.temSenha());
    }
}
