package br.com.maxsueleinstein.stratega.config;

import br.com.maxsueleinstein.stratega.application.port.JwtTokenProviderPort;
import br.com.maxsueleinstein.stratega.domain.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

/**
 * Sobe a aplicação com o perfil {@code prod} contra um Postgres sem SSL
 * (como um Postgres no mesmo Docker Compose, em rede interna sem TLS).
 * Só as variáveis obrigatórias são passadas; o resto usa os padrões do perfil.
 */
@Testcontainers
@SpringBootTest
@ActiveProfiles("prod")
class ProdProfileIntegrationTest {

    private static final String JWT_SECRET = "segredo-de-teste-com-mais-de-32-caracteres-para-hmac";
    private static final long JWT_EXPIRATION_MS = 60_000L;
    private static final String FRONT_ORIGIN = "https://stratega.maxsueleinstein.dev";

    // Imagem oficial sem SSL configurado: aceita só conexões em texto puro.
    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:16-alpine");

    @DynamicPropertySource
    static void variaveisDeAmbiente(DynamicPropertyRegistry registry) {
        registry.add("DB_HOST", POSTGRES::getHost);
        registry.add("DB_PORT", () -> POSTGRES.getMappedPort(5432));
        registry.add("DB_NAME", POSTGRES::getDatabaseName);
        registry.add("DB_USER", POSTGRES::getUsername);
        registry.add("DB_PASSWORD", POSTGRES::getPassword);
        registry.add("JWT_SECRET", () -> JWT_SECRET);
        registry.add("JWT_EXPIRATION", () -> JWT_EXPIRATION_MS);
        registry.add("SWAGGER_PASSWORD", () -> "senha-de-teste-do-swagger");
    }

    @Autowired
    private ApplicationContext context;

    @Autowired
    private JwtTokenProviderPort jwtTokenProvider;

    @Test
    void conectaNoPostgresSemSslComOPerfilProd() {
        // Se o contexto subiu, o Hibernate conseguiu conectar e criar o schema.
        assertThat(context.getEnvironment().getProperty("spring.datasource.url"))
                .startsWith("jdbc:postgresql://");
    }

    @Test
    void consoleH2NaoFicaRegistradoNoPerfilProd() {
        List<String> mapeamentos = context.getBeansOfType(ServletRegistrationBean.class).values().stream()
                .<String>flatMap(registro -> ((ServletRegistrationBean<?>) registro).getUrlMappings().stream())
                .toList();

        assertThat(mapeamentos).noneMatch(url -> url.startsWith("/h2-console"));
    }

    @Test
    void jwtRespeitaAVariavelJwtExpiration() {
        User usuario = new User(UUID.randomUUID(), "Fulano", "fulano@example.com", "senha123");

        String token = jwtTokenProvider.generateToken(usuario);

        Claims claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(JWT_SECRET.getBytes(StandardCharsets.UTF_8)))
                .build()
                .parseSignedClaims(token)
                .getPayload();
        long duracaoMs = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        assertThat(duracaoMs).isEqualTo(JWT_EXPIRATION_MS);
    }

    @Test
    void corsAceitaOFrontDePublicacaoSemVariavelExtra() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup((WebApplicationContext) context)
                .apply(springSecurity())
                .build();

        mockMvc.perform(options("/api/wallets")
                        .header("Origin", FRONT_ORIGIN)
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(header().string("Access-Control-Allow-Origin", FRONT_ORIGIN));
    }
}
