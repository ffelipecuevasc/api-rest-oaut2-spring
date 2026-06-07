package br.com.forum_hub.domain.usuario;

import jakarta.validation.constraints.NotBlank;

public record DatosCambioContrasena(@NotBlank String contrasenaActual,
                                    @NotBlank String nuevaContrasena,
                                    @NotBlank String nuevaContrasenaConfirmacion) {
}