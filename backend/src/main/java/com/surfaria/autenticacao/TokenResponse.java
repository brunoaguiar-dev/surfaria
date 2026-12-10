package com.surfaria.autenticacao;

import java.time.Instant;

public record TokenResponse(String accessToken, Instant expiraEm, String refreshToken) {
}
