package br.com.forum_hub.domain.topico;

import br.com.forum_hub.domain.curso.CursoService;
import br.com.forum_hub.domain.usuario.Usuario;
import br.com.forum_hub.infra.exception.ReglaDeNegocioException;
import br.com.forum_hub.infra.seguridad.JerarquiaService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class TopicoService {

    private final TopicoRepository repository;
    private final CursoService cursoService;
    private final JerarquiaService jerarquiaService;

    public TopicoService(TopicoRepository repository, CursoService cursoService, JerarquiaService jerarquiaService) {
        this.repository = repository;
        this.cursoService = cursoService;
        this.jerarquiaService = jerarquiaService;
    }

    @Transactional
    public Topico registrar(DatosRegistroTopico datos, Usuario autor) {
        var curso = cursoService.buscarPorId(datos.cursoId());
        var topico = new Topico(datos, curso, autor);
        return repository.save(topico);
    }
    public Page<DatosListadoTopico> listar(String categoria, Long idCurso, Boolean sinRespuesta, Boolean solucionados, Pageable paginacao) {
        Specification<Topico> spec = Specification.where(TopicoSpecification.estaAbierto())
                .and(TopicoSpecification.tieneCategoria(categoria))
                .and(TopicoSpecification.tieneCursoId(idCurso))
                .and(TopicoSpecification.estaSinRespuesta(sinRespuesta))
                .and(TopicoSpecification.estaSolucionado(solucionados));

        Page<Topico> topicos = repository.findAll(spec, paginacao);
        return topicos.map(DatosListadoTopico::new);
    }

    @Transactional
    public Topico actualizar(DatosActualizacionTopico datos, Usuario logado) {
        var topico = buscarPorId(datos.id());

        if(jerarquiaService.usuarioNoTienePermisos(logado, topico.getAutor(), "ROLE_MODERADOR"))
            throw new AccessDeniedException("¡No puedes editar este tópico!");

        var curso = cursoService.buscarPorId(datos.cursoId());
        return topico.actualizarInformacion(datos, curso);
    }

    @Transactional
    public void eliminar(Long id, Usuario logado) {
        var topico = buscarPorId(id);

        if(jerarquiaService.usuarioNoTienePermisos(logado, topico.getAutor(), "ROLE_MODERADOR"))
            throw new AccessDeniedException("¡No puedes eliminar este tópico!");

        if (topico.getEstado() == Estado.NO_RESPONDIDO)
            repository.deleteById(id);
        else
            throw new ReglaDeNegocioException("No puedes eliminar un tópico que ya fue respondido.");
    }

    public Topico buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ReglaDeNegocioException("¡Tópico no encontrado!"));

    }

    @Transactional
    public void cerrar(Long id) {
        var topico = buscarPorId(id);
        topico.cerrar();
    }
}