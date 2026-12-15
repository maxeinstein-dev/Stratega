package br.com.maxsueleinstein.stratega.site;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * A página do produto mudou para https://maxsueleinstein.dev/stratega/. O Cloudflare Pages
 * publica a pasta site/ em stratega.maxsueleinstein.dev, e o arquivo site/_redirects tem de
 * mandar todo caminho do subdomínio para a página nova com 301. Nenhuma API roda nesse host,
 * então não há caminho a preservar.
 */
class SiteRedirectTest {

    private static final Path REDIRECTS = Path.of("site", "_redirects");

    @Test
    void todoCaminhoDoSubdominioRedirecionaComMovedPermanentlyParaAPaginaDoPortfolio() throws IOException {
        assertThat(REDIRECTS).as("site/_redirects").exists();

        List<String> regras = Files.readAllLines(REDIRECTS).stream()
                .map(String::strip)
                .filter(linha -> !linha.isEmpty() && !linha.startsWith("#"))
                .toList();

        assertThat(regras).hasSize(1);
        assertThat(regras.getFirst().split("\\s+"))
                .containsExactly("/*", "https://maxsueleinstein.dev/stratega/", "301");
    }
}
