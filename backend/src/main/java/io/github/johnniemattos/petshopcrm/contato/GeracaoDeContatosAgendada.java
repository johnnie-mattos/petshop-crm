package io.github.johnniemattos.petshopcrm.contato;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * Execução diária da geração automática de contatos.
 *
 * <p>Horário configurável em {@code petshop.contatos.geracao-cron} (padrão: 07:00, horário de Brasília).
 * Desativável com {@code petshop.contatos.geracao-automatica=false} (usado nos testes).
 */
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "petshop.contatos.geracao-automatica", havingValue = "true", matchIfMissing = true)
public class GeracaoDeContatosAgendada {

    private static final Logger log = LoggerFactory.getLogger(GeracaoDeContatosAgendada.class);

    private final ContatoService contatoService;

    public GeracaoDeContatosAgendada(ContatoService contatoService) {
        this.contatoService = contatoService;
    }

    @Scheduled(cron = "${petshop.contatos.geracao-cron:0 0 7 * * *}", zone = "America/Sao_Paulo")
    public void executar() {
        GeracaoDeContatosResponse resultado = contatoService.gerarContatosPorInatividade();
        log.info("Geração automática de contatos concluída: {} contato(s) criado(s).", resultado.contatosCriados());
    }
}
