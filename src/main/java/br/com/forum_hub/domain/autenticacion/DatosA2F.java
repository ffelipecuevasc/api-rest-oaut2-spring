package br.com.forum_hub.domain.autenticacion;

import jakarta.validation.constraints.NotBlank;

public record DatosA2F(
        @NotBlank String email,
        @NotBlank String codigo
) {
}
