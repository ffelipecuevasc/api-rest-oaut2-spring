package br.com.forum_hub.infra.seguridad;

import br.com.forum_hub.domain.usuario.Usuario;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JerarquiaService {
    private final RoleHierarchy roleHierarchy;

    public JerarquiaService(RoleHierarchy roleHierarchy) {
        this.roleHierarchy = roleHierarchy;
    }

    public boolean usuarioNoTienePermisos(Usuario logueado, Usuario autor, String perfilDeseado) {
        for(GrantedAuthority autoridad: logueado.getAuthorities()){
            var autoridadesAlcanzables =  roleHierarchy.getReachableGrantedAuthorities(List.of(autoridad));

            for(GrantedAuthority perfil: autoridadesAlcanzables){
                if(perfil.getAuthority().equals(perfilDeseado) || logueado.getId().equals(autor.getId()))
                    return false;
            }
        }
        return true;
    }
}