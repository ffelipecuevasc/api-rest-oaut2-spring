package br.com.forum_hub.domain.autenticacion;

import jakarta.validation.constraints.NotBlank;

public record DatosLogin(@NotBlank String email,
                         @NotBlank String contrasena) {
}