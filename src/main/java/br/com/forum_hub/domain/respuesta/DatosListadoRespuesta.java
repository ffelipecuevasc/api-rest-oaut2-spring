package br.com.forum_hub.domain.respuesta;

import java.time.LocalDateTime;

public record DatosListadoRespuesta(
        Long id,
        String mensaje,
        String autor,
        LocalDateTime fechaCreacion,
        Boolean solucion
) {
    public DatosListadoRespuesta(Respuesta respuesta) {
        this(respuesta.getId(), respuesta.getMensaje(), respuesta.getAutor(), respuesta.getFechaCreacion(), respuesta.esSolucion());
    }
}