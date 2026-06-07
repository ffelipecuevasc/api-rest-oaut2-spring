package br.com.forum_hub.domain.respuesta;

import br.com.forum_hub.domain.topico.Topico;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "respuestas")
public class Respuesta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String mensaje;
    private String autor;
    private LocalDateTime fechaCreacion;
    private Boolean solucion;

    @ManyToOne
    @JoinColumn(name = "topico_id")
    private Topico topico;

    @Deprecated
    public Respuesta(){}

    public Respuesta(DatosRegistroRespuesta datos, Topico topico) {
        this.mensaje = datos.mensaje();
        this.autor = datos.autor();
        this.fechaCreacion = LocalDateTime.now();
        this.solucion = false;
        this.topico = topico;
    }

    public Long getId() {
        return id;
    }

    public String getMensaje() {
        return mensaje;
    }

    public String getAutor() {
        return autor;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public Boolean esSolucion() {
        return solucion;
    }

    public Topico getTopico() {
        return topico;
    }

    public Respuesta actualizarInformacion(DatosActualizacionRespuesta datos) {
        this.mensaje = datos.mensaje();
        return this;
    }

    public Respuesta marcarComoSolucion() {
        this.solucion = true;
        return this;
    }
}