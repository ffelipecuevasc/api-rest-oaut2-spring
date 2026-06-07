package br.com.forum_hub.domain.autenticacion;

import jakarta.validation.constraints.NotBlank;

public record DatosRefreshToken(@NotBlank String refreshToken) {
}
