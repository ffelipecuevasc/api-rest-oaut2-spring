package br.com.forum_hub.domain.autenticacion;

public record DatosEmail(
        String email,
        boolean primary,
        boolean verified,
        String visibility
) {
}
