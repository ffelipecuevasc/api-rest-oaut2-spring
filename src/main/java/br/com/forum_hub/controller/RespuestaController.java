package br.com.forum_hub.controller;

import br.com.forum_hub.domain.respuesta.DatosListadoRespuesta;
import br.com.forum_hub.domain.respuesta.DatosRegistroRespuesta;
import br.com.forum_hub.domain.respuesta.DatosActualizacionRespuesta;
import br.com.forum_hub.domain.respuesta.RespuestaService;
import br.com.forum_hub.domain.usuario.Usuario;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("topicos/{idTopico}/respuestas")
public class RespuestaController {

    private final RespuestaService service;

    public RespuestaController(RespuestaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<DatosListadoRespuesta> registrar(@PathVariable Long idTopico, @RequestBody @Valid DatosRegistroRespuesta datos, UriComponentsBuilder uriBuilder){
        var respuesta = service.registrar(datos, idTopico);
        var uri = uriBuilder.path("topicos/{idTopico}/respuestas/{id}").buildAndExpand(respuesta.getTopico().getId(), respuesta.getId()).toUri();
        return ResponseEntity.created(uri).body(new DatosListadoRespuesta(respuesta));
    }

    @PutMapping
    public ResponseEntity<DatosListadoRespuesta> actualizar(@RequestBody @Valid DatosActualizacionRespuesta datos, @AuthenticationPrincipal Usuario logado){
        var respuesta = service.actualizar(datos, logado);
        return ResponseEntity.ok(new DatosListadoRespuesta(respuesta));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DatosListadoRespuesta> marcarComoSolucion(@PathVariable Long id, @AuthenticationPrincipal Usuario logado){
        var respuesta = service.marcarComoSolucion(id, logado);
        return ResponseEntity.ok(new DatosListadoRespuesta(respuesta));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, @AuthenticationPrincipal Usuario logado){
        service.eliminar(id, logado);
        return ResponseEntity.noContent().build();
    }
}