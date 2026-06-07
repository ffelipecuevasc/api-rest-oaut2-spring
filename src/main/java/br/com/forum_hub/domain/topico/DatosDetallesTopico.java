package br.com.forum_hub.domain.topico;

import br.com.forum_hub.domain.respuesta.DatosListadoRespuesta;
import br.com.forum_hub.domain.respuesta.Respuesta;

import java.util.List;

public record DatosDetallesTopico(DatosListadoTopico datosListado, List<DatosListadoRespuesta> respuestas) {
    public DatosDetallesTopico(Topico topico, List<Respuesta> respuestas) {
        this(new DatosListadoTopico(topico), respuestas.stream().map(DatosListadoRespuesta::new).toList());
    }
}