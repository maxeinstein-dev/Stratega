package br.com.maxsueleinstein.stratega.config;

import br.com.maxsueleinstein.stratega.StrategaApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.mock.web.MockServletContext;
import org.springframework.web.context.support.GenericWebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * No perfil prod, o Swagger UI fica atrás de HTTP Basic com a senha de SWAGGER_PASSWORD.
 * Sem a variável, a aplicação não pode subir com a senha padrão "admin": falha ao iniciar
 * e diz qual variável falta.
 */
class ProdSwaggerPasswordTest {

    @Test
    void perfilProdSemSwaggerPasswordNaoSobe() {
        Throwable erro = catchThrowable(() -> {
            // Se subir (o comportamento antigo, com "admin"), fecha o contexto e deixa a asserção falhar.
            try (ConfigurableApplicationContext ignored = aplicacaoProdComH2().run(ARGUMENTOS_H2)) {
                // subiu
            }
        });

        assertThat(erro).as("a aplicação subiu com a senha padrão do Swagger").isNotNull();
        assertThat(causaRaiz(erro)).hasMessageContaining("SWAGGER_PASSWORD");
    }

    // Banco em memória só para isolar o comportamento da senha do Swagger.
    // Vão como argumentos de linha de comando para vencer o application-prod.properties.
    private static final String[] ARGUMENTOS_H2 = {
            "--spring.datasource.url=jdbc:h2:mem:swagger-password-test",
            "--spring.datasource.driver-class-name=org.h2.Driver",
            "--spring.datasource.username=sa",
            "--spring.datasource.password=",
            "--spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
            "--SWAGGER_PASSWORD="
    };

    private SpringApplicationBuilder aplicacaoProdComH2() {
        // Contexto web simulado, como o @SpringBootTest: sobe a segurança sem abrir o Tomcat.
        return new SpringApplicationBuilder(StrategaApplication.class)
                .profiles("prod")
                .contextFactory(tipo -> new GenericWebApplicationContext(new MockServletContext()));
    }

    private static Throwable causaRaiz(Throwable erro) {
        Throwable atual = erro;
        while (atual.getCause() != null && atual.getCause() != atual) {
            atual = atual.getCause();
        }
        return atual;
    }
}
