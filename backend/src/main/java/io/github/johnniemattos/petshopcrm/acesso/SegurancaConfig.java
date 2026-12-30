package io.github.johnniemattos.petshopcrm.acesso;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.context.SecurityContextRepository;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;

/**
 * Configuração do Spring Security: exige login em todos os endpoints, exceto os da tela de entrada.
 *
 * <p>A identificação fica em uma sessão no servidor; o navegador recebe apenas um cookie com o
 * identificador dela ({@code HttpOnly} e {@code SameSite=Strict}, em application.properties).
 */
@Configuration
public class SegurancaConfig {

    private static final String CORPO_401 = """
            {"title":"Acesso não autorizado","status":401,"detail":"Sessão não iniciada ou encerrada. Entre no sistema e tente novamente."}""";

    @Bean
    public SecurityFilterChain filtrosDeSeguranca(HttpSecurity http,
                                                  SecurityContextRepository repositorioDaSessao,
                                                  @Value("${petshop.acesso.duracao:350m}") Duration duracao)
            throws Exception {
        http
                // Usa o bean corsConfigurationSource (CorsConfig).
                .cors(Customizer.withDefaults())
                // Proteção contra CSRF dada pelo cookie SameSite=Strict, que não é enviado por outros sites.
                .csrf(csrf -> csrf.disable())
                .logout(logout -> logout.disable())
                .requestCache(cache -> cache.disable())
                .securityContext(contexto -> contexto.securityContextRepository(repositorioDaSessao))
                .addFilterBefore(new ExpiracaoDaSessaoFilter(duracao, Clock.systemUTC()),
                        SecurityContextHolderFilter.class)
                .authorizeHttpRequests(regras -> regras
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/acesso/funcionarios").permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/acesso/primeiro-acesso", "/acesso/entrar", "/acesso/sair").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(erros -> erros.authenticationEntryPoint(responder401()));
        return http.build();
    }

    @Bean
    public SecurityContextRepository repositorioDaSessao() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public PasswordEncoder codificadorDeSenha() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Não utilizado: a senha é conferida por {@link AcessoService}. A declaração evita que o
     * Spring Boot crie um usuário padrão com senha gerada na inicialização.
     */
    @Bean
    public UserDetailsService semUsuarioPadrao() {
        return nome -> {
            throw new UsernameNotFoundException("Login disponível apenas em /acesso/entrar.");
        };
    }

    /** Requisição sem login: 401 no mesmo formato dos demais erros (Problem Details). */
    private AuthenticationEntryPoint responder401() {
        return (requisicao, resposta, erro) -> {
            resposta.setStatus(401);
            resposta.setContentType("application/problem+json");
            resposta.setCharacterEncoding("UTF-8");
            resposta.getOutputStream().write(CORPO_401.getBytes(StandardCharsets.UTF_8));
        };
    }
}
