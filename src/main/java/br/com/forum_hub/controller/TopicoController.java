package br.com.forum_hub.controller;

import br.com.forum_hub.domain.respuesta.RespuestaService;
import br.com.forum_hub.domain.topico.DatosActualizacionTopico;
import br.com.forum_hub.domain.topico.DatosRegistroTopico;
import br.com.forum_hub.domain.topico.DatosDetallesTopico;
import br.com.forum_hub.domain.topico.DatosListadoTopico;
import br.com.forum_hub.domain.topico.TopicoService;
import br.com.forum_hub.domain.usuario.Usuario;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("topicos")
public class TopicoController {
    private final TopicoService service;
    private final RespuestaService respuestaService;

    public TopicoController(TopicoService service, RespuestaService respuestaService) {
        this.service = service;
        this.respuestaService = respuestaService;
    }

    @PostMapping
    public ResponseEntity<DatosListadoTopico> registrar(@RequestBody @Valid DatosRegistroTopico datos, UriComponentsBuilder uriBuilder, @AuthenticationPrincipal Usuario autor){
        var topico = service.registrar(datos, autor);
        var uri = uriBuilder.path("/topicos/{id}").buildAndExpand(topico.getId()).toUri();
        return ResponseEntity.created(uri).body(new DatosListadoTopico(topico));
    }

    @GetMapping
    public ResponseEntity<Page<DatosListadoTopico>> listar(
            @RequestParam(required = false) Long curso,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false, name = "sin-respuesta") Boolean sinRespuesta,
            @RequestParam(required = false) Boolean solucionados,
            @PageableDefault(size = 10, sort = {"fechaCreacion"}) Pageable paginacion){

        var pagina = service.listar(categoria, curso, sinRespuesta,
                solucionados, paginacion);
        return ResponseEntity.ok(pagina);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DatosDetallesTopico> detallar(@PathVariable Long id){
        var topico = service.buscarPorId(id);
        var respuestas = respuestaService.buscarRespuestasTopico(id);
        return ResponseEntity.ok(new DatosDetallesTopico(topico, respuestas));
    }

    @PutMapping
    public ResponseEntity<DatosListadoTopico> actualizar(@RequestBody @Valid DatosActualizacionTopico datos, @AuthenticationPrincipal Usuario logado){
        var topico = service.actualizar(datos, logado);
        return ResponseEntity.ok(new DatosListadoTopico(topico));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Void> cerrar(@PathVariable Long id){
        service.cerrar(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, @AuthenticationPrincipal Usuario logado){
        service.eliminar(id, logado);
        return ResponseEntity.noContent().build();
    }

}