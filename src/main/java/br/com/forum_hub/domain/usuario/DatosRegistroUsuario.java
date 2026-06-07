package br.com.forum_hub.domain.usuario;

import jakarta.validation.constraints.NotBlank;

public record DatosRegistroUsuario(
        @NotBlank String email,
        @NotBlank String contrasena,
        @NotBlank String nombreCompleto,
        @NotBlank String nombreUsuario,
        String miniBiografia,
        String biografia

) {
}