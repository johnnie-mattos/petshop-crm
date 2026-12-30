package io.github.johnniemattos.petshopcrm.acesso;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/**
 * Encerra a sessão quando o tempo desde o login ultrapassa a duração configurada, mesmo com o
 * sistema em uso. O tempo limite padrão do servidor considera apenas o período de inatividade.
 */
public class ExpiracaoDaSessaoFilter extends OncePerRequestFilter {

    private final Duration duracao;
    private final Clock relogio;

    public ExpiracaoDaSessaoFilter(Duration duracao, Clock relogio) {
        this.duracao = duracao;
        this.relogio = relogio;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requisicao, HttpServletResponse resposta,
                                    FilterChain proximos) throws ServletException, IOException {
        HttpSession sessao = requisicao.getSession(false);
        if (sessao != null) {
            Instant fim = Instant.ofEpochMilli(sessao.getCreationTime()).plus(duracao);
            if (!relogio.instant().isBefore(fim)) {
                sessao.invalidate();
            }
        }
        proximos.doFilter(requisicao, resposta);
    }
}
