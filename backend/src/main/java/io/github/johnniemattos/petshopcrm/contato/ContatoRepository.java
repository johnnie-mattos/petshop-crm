package io.github.johnniemattos.petshopcrm.contato;

import io.github.johnniemattos.petshopcrm.cliente.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Acesso à tabela {@code contato}.
 */
public interface ContatoRepository extends JpaRepository<Contato, Long> {

    /** Tela do dia: contatos com o status informado e data até a data informada, os mais antigos primeiro. */
    List<Contato> findByStatusAndDataDoContatoLessThanEqualOrderByDataDoContatoAscIdAsc(
            StatusContato status, LocalDate data);

    boolean existsByClienteIdAndStatus(Long clienteId, StatusContato status);

    /** Indica se o cliente tem contato com data posterior à informada (qualquer status). */
    boolean existsByClienteIdAndDataDoContatoAfter(Long clienteId, LocalDate data);

    /** Todos os contatos de um cliente, do mais recente para o mais antigo. */
    List<Contato> findByClienteIdOrderByDataDoContatoDescIdDesc(Long clienteId);

    List<Contato> findByClienteIdAndStatusAndMotivo(Long clienteId, StatusContato status, String motivo);

    /**
     * Clientes ativos cuja última compra ocorreu antes do limite. Cliente sem compras
     * é avaliado pela data de cadastro.
     *
     * <p>Consulta em JPQL (linguagem de consulta do JPA): usa nomes de classes e atributos
     * Java, não de tabelas e colunas.
     */
    @Query("""
            SELECT c FROM Cliente c
            WHERE c.ativo = true
              AND COALESCE(
                    (SELECT MAX(co.dataDaCompra) FROM Compra co WHERE co.cliente = c),
                    c.dataDeCadastro
                  ) < :limite
            ORDER BY c.id
            """)
    List<Cliente> findClientesAtivosSemCompraDesde(@Param("limite") OffsetDateTime limite);
}
