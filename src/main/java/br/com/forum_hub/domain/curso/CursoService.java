package br.com.forum_hub.domain.curso;

import br.com.forum_hub.infra.exception.ReglaDeNegocioException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class CursoService {

    private final CursoRepository repository;

    public CursoService(CursoRepository repository) {
        this.repository = repository;
    }

    public Curso buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() -> new ReglaDeNegocioException("¡Curso no encontrado!"));
    }

    public Page<DatosCurso> listar(Categoria categoria, Pageable paginacao) {
        if(categoria != null)
            return repository.findByCategoria(categoria, paginacao).map(DatosCurso::new);
        return repository.findAll(paginacao).map(DatosCurso::new);

    }
}