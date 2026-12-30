package io.github.johnniemattos.petshopcrm.acesso;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;

import java.time.Clock;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes unitários de {@link ExpiracaoDaSessaoFilter}, com o relógio adiantado.
 */
class ExpiracaoDaSessaoFilterTest {

    private static final Duration DURACAO = Duration.ofMinutes(350);

    @Test
    void sessaoDentroDaDuracaoEhMantida() throws Exception {
        assertThat(sessaoAposRequisicao(Duration.ofMinutes(349)).isInvalid()).isFalse();
    }

    @Test
    void sessaoAlemDaDuracaoEhEncerrada() throws Exception {
        assertThat(sessaoAposRequisicao(Duration.ofMinutes(351)).isInvalid()).isTrue();
    }

    private MockHttpSession sessaoAposRequisicao(Duration tempoDesdeOLogin) throws Exception {
        MockHttpSession sessao = new MockHttpSession();
        MockHttpServletRequest requisicao = new MockHttpServletRequest();
        requisicao.setSession(sessao);
        Clock relogio = Clock.offset(Clock.systemUTC(), tempoDesdeOLogin);

        new ExpiracaoDaSessaoFilter(DURACAO, relogio)
                .doFilter(requisicao, new MockHttpServletResponse(), new MockFilterChain());
        return sessao;
    }
}
