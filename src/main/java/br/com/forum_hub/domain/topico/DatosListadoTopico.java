package br.com.forum_hub.domain.topico;

import java.time.LocalDateTime;

public record DatosListadoTopico(
        Long id,
        String titulo,
        String mensaje,
        String autor,
        Estado estado,
        LocalDateTime fechaCreacion,
        Integer cantidadRespuestas,
        String curso
) {
    public DatosListadoTopico(Topico topico) {
        this(topico.getId(), topico.getTitulo(), topico.getMensaje(), topico.getAutor().getNombreUsuario(), topico.getEstado(), topico.getFechaCreacion(), topico.getCantidadRespuestas(), topico.getCurso().getNombre());
    }
}