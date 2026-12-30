package io.github.johnniemattos.petshopcrm.acesso;

import io.github.johnniemattos.petshopcrm.funcionario.Funcionario;

import java.io.Serializable;

/**
 * Identificação do funcionário guardada na sessão e devolvida pela API após o login.
 */
public record FuncionarioLogado(Long id, String nome) implements Serializable {

    public static FuncionarioLogado de(Funcionario funcionario) {
        return new FuncionarioLogado(funcionario.getId(), funcionario.getNome());
    }
}
