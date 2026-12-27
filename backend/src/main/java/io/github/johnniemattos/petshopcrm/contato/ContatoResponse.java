package io.github.johnniemattos.petshopcrm.contato;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * Contato devolvido pela API, com os dados do cliente necessários para a ligação.
 */
public record ContatoResponse(
        Long id,
        Long clienteId,
        String clienteNome,
        String clienteTelefone,
        Long funcionarioId,
        LocalDate dataDoContato,
        OffsetDateTime realizadoEm,
        String motivo,
        StatusContato status,
        String observacoes
) {

    public static ContatoResponse de(Contato contato) {
        return new ContatoResponse(
                contato.getId(),
                contato.getCliente().getId(),
                contato.getCliente().getNome(),
                contato.getCliente().getTelefone(),
                contato.getFuncionario() == null ? null : contato.getFuncionario().getId(),
                contato.getDataDoContato(),
                contato.getRealizadoEm(),
                contato.getMotivo(),
                contato.getStatus(),
                contato.getObservacoes()
        );
    }
}
