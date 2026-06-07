package br.com.forum_hub.domain.topico;

import br.com.forum_hub.domain.curso.Categoria;
import br.com.forum_hub.domain.curso.Curso;
import br.com.forum_hub.domain.usuario.Usuario;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "topicos")
public class Topico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String titulo;
    private String mensaje;
    @ManyToOne
    @JoinColumn(name="autor_id")
    private Usuario autor;
    private LocalDateTime fechaCreacion;
    @Enumerated(EnumType.STRING)
    private Estado estado;
    private Boolean abierto;
    private Integer cantidadRespuestas;
    @Enumerated(EnumType.STRING)
    private Categoria categoria;

    @ManyToOne
    @JoinColumn(name = "curso_id")
    private Curso curso;

    @Deprecated
    public Topico(){}

    public Topico(DatosRegistroTopico datos, Curso curso, Usuario autor) {
        this.titulo = datos.titulo();
        this.mensaje = datos.mensaje();
        this.autor = autor;
        this.fechaCreacion = LocalDateTime.now();
        this.estado = Estado.NO_RESPONDIDO;
        this.abierto = true;
        this.cantidadRespuestas = 0;
        this.categoria = curso.getCategoria();
        this.curso = curso;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Usuario getAutor() {
        return autor;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public Estado getEstado() {
        return estado;
    }

    public Curso getCurso() {
        return curso;
    }

    public Integer getCantidadRespuestas() {
        return cantidadRespuestas;
    }

    public Topico actualizarInformacion(DatosActualizacionTopico datos, Curso curso) {
        if(datos.titulo() != null){
            this.titulo = datos.titulo();
        }
        if(datos.mensaje() != null){
            this.mensaje = datos.mensaje();
        }
        if(curso != null){
            this.curso = curso;
        }
        return this;
    }

    public void alterarEstado(Estado estado) {
        this.estado = estado;
    }

    public void incrementarRespuestas() {
        this.cantidadRespuestas++;
    }

    public void decrementarRespuestas() {
        this.cantidadRespuestas--;
    }

    public void cerrar() {
        this.abierto = false;
    }

    public boolean estaAbierto() {
        return this.abierto;
    }
}