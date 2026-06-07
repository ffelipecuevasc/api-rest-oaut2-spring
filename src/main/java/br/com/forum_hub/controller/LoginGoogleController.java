package br.com.forum_hub.controller;

import br.com.forum_hub.domain.autenticacion.DatosToken;
import br.com.forum_hub.domain.autenticacion.LoginGitHubService;
import br.com.forum_hub.domain.autenticacion.LoginGoogleService;
import br.com.forum_hub.domain.autenticacion.TokenService;
import br.com.forum_hub.domain.usuario.UsuarioRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/login/google")
public class LoginGoogleController {

    private final LoginGoogleService loginGoogleService;
    private final UsuarioRepository usuarioRepository;
    private final TokenService tokenService;

    public LoginGoogleController(LoginGoogleService loginGoogleService, UsuarioRepository usuarioRepository, TokenService tokenService) {
        this.loginGoogleService = loginGoogleService;
        this.usuarioRepository = usuarioRepository;
        this.tokenService = tokenService;
    }

    @GetMapping
    public ResponseEntity<Void> redireccionarGoogle(){
        var url = this.loginGoogleService.generarUrl();

        var headers = new HttpHeaders();
        headers.setLocation(URI.create(url));

        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }

    @GetMapping("/autorizado")
    public ResponseEntity<DatosToken> autenticarUsuarioOAuth(@RequestParam String code){
        var email = this.loginGoogleService.obtenerEmail(code);

        var usuario = this.usuarioRepository.findByEmailIgnoreCaseAndVerificadoTrue(email)
                .orElseThrow();

        var authentication = new UsernamePasswordAuthenticationToken(usuario
                , null,
                usuario.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        var tokenAcceso = this.tokenService.generarToken(usuario);
        var refreshToken = this.tokenService.generarRefreshToken(usuario);

        return ResponseEntity.ok(new DatosToken(tokenAcceso, refreshToken, false));
    }
}