package io.github.johnniemattos.petshopcrm.cliente;

import java.time.OffsetDateTime;

/**
 * Dados de um cliente devolvidos pela API.
 */
public record ClienteResponse(
        Long id,
        String nome,
        String telefone,
        String cpf,
        String endereco,
        String observacoes,
        OffsetDateTime dataDeCadastro,
        boolean ativo
) {

    public static ClienteResponse de(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNome(),
                cliente.getTelefone(),
                cliente.getCpf(),
                cliente.getEndereco(),
                cliente.getObservacoes(),
                cliente.getDataDeCadastro(),
                cliente.isAtivo()
        );
    }
}
