package br.com.forum_hub.domain.perfil;

import jakarta.validation.constraints.NotNull;

public record DatosPerfil(@NotNull PerfilNombre perfilNombre) {
}