package br.com.maxsueleinstein.stratega.config;

import org.junit.jupiter.api.Test;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.support.ResourcePropertySource;

import java.io.IOException;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * O modo SSL do Postgres no perfil prod vem de DB_SSLMODE: Postgres gerenciado
 * pede "require"; um Postgres sem SSL (ex.: no mesmo Docker Compose) usa o padrão "prefer".
 */
class ProdDatabaseSslModeTest {

    @Test
    void usaPreferQuandoDbSslmodeNaoEstaDefinida() throws IOException {
        assertThat(urlDoPerfilProd(Map.of())).endsWith("?sslmode=prefer");
    }

    @Test
    void usaOValorDeDbSslmodeQuandoDefinida() throws IOException {
        assertThat(urlDoPerfilProd(Map.of("DB_SSLMODE", "require"))).endsWith("?sslmode=require");
    }

    private String urlDoPerfilProd(Map<String, Object> variaveis) throws IOException {
        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().addFirst(new MapPropertySource("variaveis", variaveis));
        environment.getPropertySources().addLast(
                new ResourcePropertySource("classpath:application-prod.properties"));
        return environment.getProperty("spring.datasource.url");
    }
}
