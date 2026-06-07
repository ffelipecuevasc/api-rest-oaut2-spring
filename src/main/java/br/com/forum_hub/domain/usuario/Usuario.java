package br.com.forum_hub.domain.usuario;
import br.com.forum_hub.domain.perfil.Perfil;
import br.com.forum_hub.infra.exception.ReglaDeNegocioException;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name="usuarios")
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombreCompleto;
    private String email;
    private String contrasena;
    private String nombreUsuario;
    private String biografia;
    private String miniBiografia;
    private Boolean verificado;
    private String token;
    private LocalDateTime expiracionToken;
    private Boolean activo;

    // ATRIBUTOS PARA AUTENTICACIÓN DE 2 FACTORES
    private String secreto;
    private Boolean A2FActiva;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "usuarios_perfiles",
                joinColumns = @JoinColumn(name = "usuario_id"),
                inverseJoinColumns = @JoinColumn(name = "perfil_id"))
    private List<Perfil> perfiles = new ArrayList<>();

    @Deprecated
    public Usuario(){}

    public Usuario(DatosRegistroUsuario datos, String contrasenaEncriptada, Perfil perfil) {
        this.nombreCompleto = datos.nombreCompleto();
        this.email = datos.email();
        this.contrasena = contrasenaEncriptada;
        this.nombreUsuario = datos.nombreUsuario();
        this.biografia = datos.biografia();
        this.miniBiografia = datos.miniBiografia();
        this.verificado = false;
        this.token = UUID.randomUUID().toString();
        this.expiracionToken = LocalDateTime.now().plusMinutes(30);
        this.activo = false;
        this.perfiles.add(perfil);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return perfiles;
    }

    @Override
    public String getPassword() {
        return contrasena;
    }

    @Override
    public String getUsername() {
        return email;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getBiografia() {
        return biografia;
    }

    public String getMiniBiografia() {
        return miniBiografia;
    }

    public Long getId() {
        return id;
    }

    public String getToken() {
        return token;
    }

    public String getSecreto() {
        return secreto;
    }

    public void setSecreto(String secreto) {
        this.secreto = secreto;
    }

    public Boolean getA2FActiva() {
        return A2FActiva;
    }

    public void setA2FActiva(Boolean a2FActiva) {
        A2FActiva = a2FActiva;
    }

    public void verificar() {
        if(expiracionToken.isBefore(LocalDateTime.now())){
            throw new ReglaDeNegocioException("¡El enlace de verificación ha expirado!");
        }
        this.verificado = true;
        this.activo = true;
        this.token = null;
        this.expiracionToken = null;
    }

    public void desactivar() {
        this.activo = false;
    }

    public Usuario alterarDatos(DatosEdicionUsuario datos) {
        if(datos.nombreUsuario() != null){
            this.nombreUsuario = datos.nombreUsuario();
        }
        if(datos.miniBiografia() != null){
            this.miniBiografia = datos.miniBiografia();
        }
        if(datos.biografia() != null){
            this.biografia = datos.biografia();
        }
        return this;
    }

    public void alterarContrasena(String contrasenaEncriptada) {
        this.contrasena = contrasenaEncriptada;
    }

    public void agregarPerfil(Perfil perfil) {
        this.perfiles.add(perfil);
    }

    public void reactivar() {
        this.activo = true;
    }

}