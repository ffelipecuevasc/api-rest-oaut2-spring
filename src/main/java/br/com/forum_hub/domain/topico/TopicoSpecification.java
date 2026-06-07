package br.com.forum_hub.domain.topico;

import org.springframework.data.jpa.domain.Specification;

public class TopicoSpecification {

    public static Specification<Topico> tieneCategoria(String categoria) {
        return (root, query, builder) -> categoria == null ? null : builder.equal(root.get("categoria"), categoria);
    }

    public static Specification<Topico> tieneCursoId(Long idCurso) {
        return (root, query, builder) -> idCurso == null ? null : builder.equal(root.get("curso").get("id"), idCurso);
    }

    public static Specification<Topico> estaAbierto() {
        return (root, query, builder) -> builder.isTrue(root.get("abierto"));
    }

    public static Specification<Topico> estaSinRespuesta(Boolean sinRespuesta) {
        return (root, query, builder) -> (sinRespuesta == null || !sinRespuesta) ? null : builder.equal(root.get("estado"), Estado.NO_RESPONDIDO);
    }

    public static Specification<Topico> estaSolucionado(Boolean solucionados) {
        return (root, query, builder) -> (solucionados == null || !solucionados) ? null : builder.equal(root.get("estado"), Estado.RESUELTO);
    }
}