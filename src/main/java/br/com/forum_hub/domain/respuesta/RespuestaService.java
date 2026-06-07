package br.com.forum_hub.domain.respuesta;

import br.com.forum_hub.domain.topico.Estado;
import br.com.forum_hub.domain.topico.TopicoService;
import br.com.forum_hub.domain.usuario.Usuario;
import br.com.forum_hub.infra.exception.ReglaDeNegocioException;
import br.com.forum_hub.infra.seguridad.JerarquiaService;
import jakarta.transaction.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RespuestaService {
    private final RespuestaRepository repository;
    private final TopicoService topicoService;
    private final JerarquiaService jerarquiaService;

    public RespuestaService(RespuestaRepository repository, TopicoService topicoService, JerarquiaService jerarquiaService) {
        this.repository = repository;
        this.topicoService = topicoService;
        this.jerarquiaService = jerarquiaService;
    }

    @Transactional
    public Respuesta registrar(DatosRegistroRespuesta datos, Long idTopico) {
        var topico = topicoService.buscarPorId(idTopico);

        if(!topico.estaAbierto()) {
            throw new ReglaDeNegocioException("¡El tópico está cerrado! No puedes agregar más respuestas.");
        }

        if(topico.getCantidadRespuestas() == 0) {
            topico.alterarEstado(Estado.RESPONDIDO);
        }

        topico.incrementarRespuestas();

        var respuesta = new Respuesta(datos, topico);
        return repository.save(respuesta);
    }

    @Transactional
    public Respuesta actualizar(DatosActualizacionRespuesta datos, Usuario logado) {
        var respuesta = buscarPorId(datos.id());

        if(jerarquiaService.usuarioNoTienePermisos(logado, respuesta.getTopico().getAutor(), "ROLE_MODERADOR"))
            throw new AccessDeniedException("¡No puedes editar esta respuesta!");

        return respuesta.actualizarInformacion(datos);
    }

    public List<Respuesta> buscarRespuestasTopico(Long id){
        return repository.findByTopicoId(id);
    }

    @Transactional
    public Respuesta marcarComoSolucion(Long id, Usuario logado) {
        var respuesta = buscarPorId(id);

        var topico = respuesta.getTopico();

        if(jerarquiaService.usuarioNoTienePermisos(logado, topico.getAutor(), "ROLE_INSTRUCTOR"))
            throw new AccessDeniedException("¡No puedes marcar esta respuesta como solución!");

        if(topico.getEstado() == Estado.RESUELTO)
            throw new ReglaDeNegocioException("¡El tópico ya fue solucionado! No puedes marcar más de una respuesta como solución.");

        topico.alterarEstado(Estado.RESUELTO);
        return respuesta.marcarComoSolucion();
    }

    @Transactional
    public void eliminar(Long id, Usuario logado) {
        var respuesta = buscarPorId(id);
        var topico = respuesta.getTopico();

        if(jerarquiaService.usuarioNoTienePermisos(logado, topico.getAutor(), "ROLE_MODERADOR"))
            throw new AccessDeniedException("¡No puedes eliminar esta respuesta!");

        repository.deleteById(id);

        topico.decrementarRespuestas();
        if (topico.getCantidadRespuestas() == 0)
            topico.alterarEstado(Estado.NO_RESPONDIDO);
        else if(respuesta.esSolucion())
            topico.alterarEstado(Estado.RESPONDIDO);
    }

    public Respuesta buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ReglaDeNegocioException("¡Respuesta no encontrada!"));
    }
}