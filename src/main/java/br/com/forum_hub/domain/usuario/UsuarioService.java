package br.com.forum_hub.domain.usuario;

import br.com.forum_hub.domain.perfil.DatosPerfil;
import br.com.forum_hub.domain.perfil.PerfilNombre;
import br.com.forum_hub.domain.perfil.PerfilRepository;
import br.com.forum_hub.infra.email.EmailService;
import br.com.forum_hub.infra.exception.ReglaDeNegocioException;
import br.com.forum_hub.infra.seguridad.JerarquiaService;
import br.com.forum_hub.infra.seguridad.totp.TotpService;
import jakarta.transaction.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final PerfilRepository perfilRepository;
    private final JerarquiaService jerarquiaService;
    private final TotpService totpService;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, EmailService emailService, PerfilRepository perfilRepository, JerarquiaService jerarquiaService, TotpService totpService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.perfilRepository = perfilRepository;
        this.jerarquiaService = jerarquiaService;
        this.totpService = totpService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return usuarioRepository.findByEmailIgnoreCaseAndVerificadoTrue(username)
                .orElseThrow(() -> new UsernameNotFoundException("¡El usuario no fue encontrado!"));
    }

    @Transactional
    public Usuario registrar(DatosRegistroUsuario datos) {
        var contrasenaEncriptada = passwordEncoder.encode(datos.contrasena());

        var perfil = perfilRepository.findByNombre(PerfilNombre.ESTUDIANTE);
        var usuario = new Usuario(datos, contrasenaEncriptada, perfil);

        emailService.enviarEmailVerificacion(usuario);
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void verificarEmail(String codigo) {
        var usuario = usuarioRepository.findByToken(codigo).orElseThrow();
        usuario.verificar();
    }

    public Usuario buscarPorNombreUsuario(String nombreUsuario) {
        return usuarioRepository.findByNombreUsuarioIgnoreCaseAndVerificadoTrueAndActivoTrue(nombreUsuario).orElseThrow(
                () -> new ReglaDeNegocioException("¡Usuario no encontrado!"));
    }

    @Transactional
    public Usuario editarPerfil(Usuario usuario, DatosEdicionUsuario datos) {
        return usuario.alterarDatos(datos);
    }

    @Transactional
    public void alterarContrasena(DatosCambioContrasena datos, Usuario logado) {
        if(!passwordEncoder.matches(datos.contrasenaActual(), logado.getPassword())){
            throw new ReglaDeNegocioException("¡La contraseña ingresada no coincide con la contraseña actual!");
        }

        if(!datos.nuevaContrasena().equals(datos.nuevaContrasenaConfirmacion())){
            throw new ReglaDeNegocioException("¡La contraseña y la confirmación no coinciden!");
        }

        String contrasenaEncriptada = passwordEncoder.encode(datos.nuevaContrasena());
        logado.alterarContrasena(contrasenaEncriptada);
    }

    @Transactional
    public void desactivarUsuario(Long id, Usuario logado) {
        var usuario = usuarioRepository.findById(id).orElseThrow();

        if(jerarquiaService.usuarioNoTienePermisos(logado, usuario, "ROLE_ADMIN"))
            throw new AccessDeniedException("¡No es posible realizar esta operación!");

        usuario.desactivar();
    }

    @Transactional
    public Usuario agregarPerfil(Long id, DatosPerfil datos) {
        var usuario = usuarioRepository.findById(id).orElseThrow();
        var perfil = perfilRepository.findByNombre(datos.perfilNombre());
        usuario.agregarPerfil(perfil);
        return usuario;
    }

    @Transactional
    public void reactivarUsuario(Long id) {
        var usuario = usuarioRepository.findById(id).orElseThrow();
        usuario.reactivar();
    }

    @Transactional
    public String generarCodigoQr(Usuario logueado){
        var secreto = totpService.generarSecreto();
        logueado.setSecreto(secreto);
        logueado.setA2FActiva(true);
        usuarioRepository.save(logueado);
        return totpService.generarCodigoQrUrl(logueado);
    }

    @Transactional
    public void activarA2F(String codigo, Usuario logueado) {
        // Filtro 1 - Evitar doble activación
        if(logueado.getA2FActiva() != null && logueado.getA2FActiva()){
            throw new ReglaDeNegocioException("¡La autenticación de 2 factores ya está activada!");
        }

        // Filtro 2 - Verificar la matemática
        boolean esValido = totpService.verificarCodigo(logueado.getSecreto(), codigo);
        if(!esValido){
            throw new ReglaDeNegocioException("¡El código ingresado no es válido, o ha expirado!");
        }

        // Filtro 3 - Guardamos el estado
        logueado.setA2FActiva(true);
        usuarioRepository.save(logueado);
    }
}







