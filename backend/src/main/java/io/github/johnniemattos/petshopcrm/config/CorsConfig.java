package io.github.johnniemattos.petshopcrm.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * CORS (Cross-Origin Resource Sharing): autoriza o frontend, servido em outro endereço,
 * a chamar a API pelo navegador, com envio do cookie de sessão.
 *
 * <p>Origens permitidas em {@code petshop.cors.origens-permitidas}, separadas por vírgula
 * (padrão: servidor de desenvolvimento do Vite, http://localhost:5173).
 * Aplicado pelo Spring Security, que localiza o bean pelo nome {@code corsConfigurationSource}.
 */
@Configuration
public class CorsConfig {

    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource(
            @Value("${petshop.cors.origens-permitidas:http://localhost:5173}") List<String> origensPermitidas) {
        CorsConfiguration regras = new CorsConfiguration();
        regras.setAllowedOrigins(origensPermitidas);
        regras.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        regras.setAllowedHeaders(List.of("Content-Type"));
        regras.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource origem = new UrlBasedCorsConfigurationSource();
        origem.registerCorsConfiguration("/**", regras);
        return origem;
    }
}
