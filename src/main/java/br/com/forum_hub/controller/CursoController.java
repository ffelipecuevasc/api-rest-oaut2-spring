package br.com.forum_hub.controller;

import br.com.forum_hub.domain.curso.Categoria;
import br.com.forum_hub.domain.curso.CursoService;
import br.com.forum_hub.domain.curso.DatosCurso;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cursos")
public class CursoController {

    private final CursoService service;

    public CursoController(CursoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<DatosCurso>> listar(@RequestParam(required = false) Categoria categoria,
                                                   @PageableDefault(size = 10, sort = {"nombre"}) Pageable paginacion){
        var pagina = service.listar(categoria, paginacion);
        return ResponseEntity.ok(pagina);
    }

}