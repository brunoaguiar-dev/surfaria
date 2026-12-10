package com.surfaria.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

@Configuration
@EnableConfigurationProperties(TokenProperties.class)
public class TokenConfig {

    private static final Logger log = LoggerFactory.getLogger(TokenConfig.class);

    private static final String COMO_GERAR = "Gere uma com: openssl rand -base64 48";
    private static final int BYTES_MINIMOS = 32;

    @Bean
    SecretKey chaveDeAssinatura(TokenProperties propriedades, Environment ambiente) {
        if (!StringUtils.hasText(propriedades.segredo())) {
            if (ambiente.matchesProfiles("dev")) {
                return chaveDeDesenvolvimento();
            }
            throw new IllegalStateException(
                    "SURFARIA_TOKEN_SEGREDO não está definida. " + COMO_GERAR);
        }
        return new SecretKeySpec(decodificar(propriedades.segredo()), "HmacSHA256");
    }

    private byte[] decodificar(String segredo) {
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(segredo);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "SURFARIA_TOKEN_SEGREDO não é base64 válido. " + COMO_GERAR, e);
        }
        if (bytes.length < BYTES_MINIMOS) {
            throw new IllegalStateException("SURFARIA_TOKEN_SEGREDO tem " + bytes.length * 8
                    + " bits, e o HS256 exige no mínimo 256. " + COMO_GERAR);
        }
        return bytes;
    }

    private SecretKey chaveDeDesenvolvimento() {
        byte[] bytes = new byte[BYTES_MINIMOS];
        new SecureRandom().nextBytes(bytes);

        log.warn("""

                SURFARIA_TOKEN_SEGREDO não está definida, então gerei uma chave só para
                desenvolvimento. Ela muda a cada reinício, e os tokens emitidos agora
                param de valer quando a aplicação subir de novo.
                Fora do profile dev a aplicação não sobe sem a variável. {}
                """, COMO_GERAR);

        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey chave) {
        return NimbusJwtEncoder.withSecretKey(chave).build();
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey chave) {
        // Sem fixar, o decoder aceita o algoritmo que vier no cabeçalho do token.
        return NimbusJwtDecoder.withSecretKey(chave).macAlgorithm(MacAlgorithm.HS256).build();
    }
}
