package br.com.forum_hub.domain.curso;

public record DatosCurso(
        Long id,
        String nombre,
        Categoria categoria) {
    public DatosCurso(Curso curso) {
        this(curso.getId(), curso.getNombre(), curso.getCategoria());
    }
}