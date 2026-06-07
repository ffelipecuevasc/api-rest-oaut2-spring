package br.com.forum_hub.controller;

import br.com.forum_hub.domain.perfil.DatosPerfil;
import br.com.forum_hub.domain.usuario.DatosCambioContrasena;
import br.com.forum_hub.domain.usuario.DatosRegistroUsuario;
import br.com.forum_hub.domain.usuario.DatosEdicionUsuario;
import br.com.forum_hub.domain.usuario.DatosListadoUsuario;
import br.com.forum_hub.domain.usuario.Usuario;
import br.com.forum_hub.domain.usuario.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/registrar")
    public ResponseEntity<DatosListadoUsuario> registrar(@RequestBody @Valid DatosRegistroUsuario datos, UriComponentsBuilder uriBuilder){
        var usuario = usuarioService.registrar(datos);
        var uri = uriBuilder.path("/{nombreUsuario}").buildAndExpand(usuario.getNombreUsuario()).toUri();
        return ResponseEntity.created(uri).body(new DatosListadoUsuario(usuario));
    }

    @GetMapping("/verificar-cuenta")
    public ResponseEntity<String> verificarEmail(@RequestParam String codigo){
        usuarioService.verificarEmail(codigo);
        return ResponseEntity.ok("¡Cuenta verificada con éxito!");
    }

    @GetMapping("/{nombreUsuario}")
    public ResponseEntity<DatosListadoUsuario> exhibirPerfil(@PathVariable String nombreUsuario){
        var usuario = usuarioService.buscarPorNombreUsuario(nombreUsuario);
        return ResponseEntity.ok(new DatosListadoUsuario(usuario));
    }

    @PutMapping("/editar-perfil")
    public ResponseEntity<DatosListadoUsuario> editarPerfil(@RequestBody @Valid DatosEdicionUsuario datos, @AuthenticationPrincipal Usuario logado){
        var usuario = usuarioService.editarPerfil(logado, datos);
        return ResponseEntity.ok(new DatosListadoUsuario(usuario));
    }

    @PatchMapping("/alterar-contrasena")
    public ResponseEntity<Void> alterarContrasena(@RequestBody @Valid DatosCambioContrasena datos, @AuthenticationPrincipal Usuario logado){
        usuarioService.alterarContrasena(datos, logado);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/desactivar{id}")
    public ResponseEntity<Void> desactivarUsuario(@PathVariable Long id, @AuthenticationPrincipal Usuario logado){
        usuarioService.desactivarUsuario(id, logado);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/reactivar-cuenta/{id}")
    public ResponseEntity<Void> reactivarUsuario(@PathVariable Long id){
        usuarioService.reactivarUsuario(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/agregar-perfil/{id}")
    public ResponseEntity<DatosListadoUsuario> agregarPerfil(@PathVariable Long id, @RequestBody @Valid DatosPerfil datos){
        var usuario = usuarioService.agregarPerfil(id, datos);
        return ResponseEntity.ok(new DatosListadoUsuario(usuario));
    }

    @PatchMapping("/configurar-a2f")
    public ResponseEntity<String> configurarA2F(@AuthenticationPrincipal Usuario logueado){
        var codigoQrUrl = usuarioService.generarCodigoQr(logueado);
        return ResponseEntity.ok(codigoQrUrl);
    }

    @PatchMapping("/activar-a2f")
    public ResponseEntity<Void> activarA2F(@RequestParam String codigo, @AuthenticationPrincipal Usuario logueado){
        usuarioService.activarA2F(codigo, logueado);
        return ResponseEntity.noContent().build();
    }

}





