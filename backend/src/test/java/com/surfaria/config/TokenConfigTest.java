package com.surfaria.config;

import org.junit.jupiter.api.Test;
import org.springframework.core.env.StandardEnvironment;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TokenConfigTest {

    private final TokenConfig config = new TokenConfig();

    @Test
    void semSegredoEmDevGeraUmaChave() {
        var chave = config.chaveDeAssinatura(propriedades(null), ambiente("dev"));

        assertThat(chave.getEncoded()).hasSize(32);
    }

    @Test
    void semSegredoForaDeDevNaoSobe() {
        assertThatThrownBy(() -> config.chaveDeAssinatura(propriedades(null), ambiente("prod")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("SURFARIA_TOKEN_SEGREDO");
    }

    @Test
    void segredoQueNaoEBase64DizIsso() {
        assertThatThrownBy(() -> config.chaveDeAssinatura(propriedades("${SURFARIA_TOKEN_SEGREDO}"), ambiente("dev")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("SURFARIA_TOKEN_SEGREDO");
    }

    @Test
    void segredoCurtoDemaisDizQuantosBitsFaltam() {
        assertThatThrownBy(() -> config.chaveDeAssinatura(propriedades("bXVpdG8gY3VydG8="), ambiente("dev")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("SURFARIA_TOKEN_SEGREDO")
                .hasMessageContaining("256");
    }

    private TokenProperties propriedades(String segredo) {
        return new TokenProperties(segredo, Duration.ofMinutes(15), Duration.ofDays(7));
    }

    private StandardEnvironment ambiente(String profile) {
        StandardEnvironment ambiente = new StandardEnvironment();
        ambiente.setActiveProfiles(profile);
        return ambiente;
    }
}
