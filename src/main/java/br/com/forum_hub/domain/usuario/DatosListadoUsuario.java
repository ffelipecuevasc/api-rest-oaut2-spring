package br.com.forum_hub.domain.usuario;

public record DatosListadoUsuario(Long id,
                                  String email,
                                  String nombreCompleto,
                                  String nombreUsuario,
                                  String miniBiografia,
                                  String biografia
) {
    public DatosListadoUsuario(Usuario usuario) {
        this(usuario.getId(), usuario.getUsername(),
                usuario.getNombreCompleto(), usuario.getNombreUsuario(),
                usuario.getMiniBiografia(), usuario.getBiografia());
    }
}