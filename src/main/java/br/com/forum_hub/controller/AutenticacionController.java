package br.com.forum_hub.controller;

import br.com.forum_hub.domain.autenticacion.*;
import br.com.forum_hub.domain.usuario.Usuario;
import br.com.forum_hub.domain.usuario.UsuarioRepository;
import br.com.forum_hub.infra.exception.ReglaDeNegocioException;
import br.com.forum_hub.infra.seguridad.totp.TotpService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AutenticacionController {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final UsuarioRepository usuarioRepository;
    private final TotpService totpService;

    public AutenticacionController(AuthenticationManager authenticationManager, TokenService tokenService, UsuarioRepository usuarioRepository, TotpService totpService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
        this.usuarioRepository = usuarioRepository;
        this.totpService = totpService;
    }

    @PostMapping("/login")
    public ResponseEntity<DatosToken> efectuarLogin(@Valid @RequestBody DatosLogin datos){
        var autenticationToken = new UsernamePasswordAuthenticationToken(datos.email(), datos.contrasena());
        var authentication = authenticationManager.authenticate(autenticationToken);

        // 1- Capturar al usuario autenticado
        var usuario = (Usuario) authentication.getPrincipal();

        // 2- Evaluar si tiene la 2FA activa
        boolean a2fActiva = usuario.getA2FActiva() != null && usuario.getA2FActiva();

        // 3- Generamos los tokens
        String tokenAcceso = tokenService.generarToken((Usuario) authentication.getPrincipal());
        String refreshToken = tokenService.generarRefreshToken((Usuario) authentication.getPrincipal());

        // 4- Retornar el DTO actualizado con la bandera de 2FA
        return ResponseEntity.ok(new DatosToken(tokenAcceso, refreshToken, a2fActiva));
    }

    @PostMapping("/actualizar-token")
    public ResponseEntity<DatosToken> actualizarToken(@Valid @RequestBody DatosRefreshToken datos){
        var refreshToken = datos.refreshToken();
        Long idUsuario = Long.valueOf(tokenService.verificarToken(refreshToken));
        var usuario = usuarioRepository.findById(idUsuario).orElseThrow();

        String tokenAcceso = tokenService.generarToken(usuario);
        String tokenActualizacion = tokenService.generarRefreshToken(usuario);

        return ResponseEntity.ok(new DatosToken(tokenAcceso, tokenActualizacion, false));
    }

    @PostMapping("/verificar-a2f")
    public ResponseEntity<DatosToken> verificarA2F(@Valid @RequestBody DatosA2F datos){
        // 1. Buscamos al usuario por correo electrónico
        var usuario = usuarioRepository.findByEmailIgnoreCaseAndVerificadoTrue(datos.email())
                .orElseThrow(() -> new ReglaDeNegocioException("¡El usuario no fue encontrado o no está verificado!"));

        // 2. Verificamos matemáticamente que el código corresponda al secreto
        boolean codigoValido = totpService.verificarCodigo(usuario.getSecreto(), datos.codigo());

        if(!codigoValido){
            throw new ReglaDeNegocioException("¡El código de verificación es inválido o ha expirado!");
        }

        // 3. Generamos los tokens definitivos
        String tokenAcceso = tokenService.generarToken(usuario);
        String refreshToken = tokenService.generarRefreshToken(usuario);

        // 4. Retornamos los tokens, el párametro de 2FA viaja en FALSE porque el usuario ya superó ese paso
        return ResponseEntity.ok(new DatosToken(tokenAcceso, refreshToken, false));
    }
}






