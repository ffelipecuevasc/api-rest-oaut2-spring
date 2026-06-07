package br.com.forum_hub.domain.autenticacion;

public record DatosToken(String tokenAcceso, String refreshToken, Boolean a2f) {
}