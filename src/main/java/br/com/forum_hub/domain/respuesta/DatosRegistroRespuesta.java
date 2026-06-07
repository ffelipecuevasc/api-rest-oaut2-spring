package br.com.forum_hub.domain.respuesta;

import jakarta.validation.constraints.NotBlank;

public record DatosRegistroRespuesta(
        @NotBlank String mensaje,
        @NotBlank String autor) {
}