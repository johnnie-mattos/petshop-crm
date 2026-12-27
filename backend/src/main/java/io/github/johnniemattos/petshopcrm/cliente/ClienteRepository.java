package io.github.johnniemattos.petshopcrm.cliente;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Acesso à tabela {@code cliente}.
 *
 * <p>As operações básicas (salvar, buscar por id, listar, contar) são herdadas
 * de {@link JpaRepository}; o Spring Data gera a implementação.
 */
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    /** Indica se existe cliente com o CPF informado. Consulta gerada a partir do nome do método. */
    boolean existsByCpf(String cpf);

    /** Indica se outro cliente (id diferente) possui o CPF informado. */
    boolean existsByCpfAndIdNot(String cpf, Long id);

    /** Início comum das consultas de resumo: dados do cliente e data da última compra. */
    String SELECAO_RESUMO = """
            SELECT new io.github.johnniemattos.petshopcrm.cliente.ClienteResumoResponse(
                       c.id, c.nome, c.telefone, c.cpf, c.ativo,
                       (SELECT MAX(co.dataDaCompra) FROM Compra co WHERE co.cliente = c))
            FROM Cliente c
            """;

    /** Todos os clientes, em ordem alfabética; inativos somente se solicitado. */
    @Query(SELECAO_RESUMO + """
            WHERE (:incluirInativos = true OR c.ativo = true)
            ORDER BY lower(c.nome)
            """)
    List<ClienteResumoResponse> listarResumos(@Param("incluirInativos") boolean incluirInativos);

    /**
     * Busca por nome do cliente ou nome de pet ({@code padrao}, em minúsculas, com %),
     * e por telefone ou CPF ({@code digitos}; vazio quando a busca contém letras).
     * O telefone é comparado sem parênteses, traços, espaços e sinal de mais.
     */
    @Query(SELECAO_RESUMO + """
            WHERE (:incluirInativos = true OR c.ativo = true)
              AND (lower(c.nome) LIKE :padrao
                   OR EXISTS (SELECT p.id FROM Pet p WHERE p.cliente = c AND lower(p.nome) LIKE :padrao)
                   OR (:digitos <> '' AND (
                          replace(replace(replace(replace(replace(c.telefone, '(', ''), ')', ''), '-', ''), ' ', ''), '+', '')
                              LIKE concat('%', :digitos, '%')
                          OR c.cpf LIKE concat('%', :digitos, '%'))))
            ORDER BY lower(c.nome)
            """)
    List<ClienteResumoResponse> buscarResumos(@Param("padrao") String padrao,
                                              @Param("digitos") String digitos,
                                              @Param("incluirInativos") boolean incluirInativos);
}
