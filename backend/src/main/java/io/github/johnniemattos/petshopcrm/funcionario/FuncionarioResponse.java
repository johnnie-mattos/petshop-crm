package io.github.johnniemattos.petshopcrm.funcionario;

/**
 * Dados de um funcionário devolvidos pela API.
 */
public record FuncionarioResponse(
        Long id,
        String nome,
        String cargo,
        boolean ativo
) {

    public static FuncionarioResponse de(Funcionario funcionario) {
        return new FuncionarioResponse(
                funcionario.getId(),
                funcionario.getNome(),
                funcionario.getCargo(),
                funcionario.isAtivo()
        );
    }
}
