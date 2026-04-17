package com.correspondencia.hojasruta.model;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Data
@Entity
@Table(name = "derivacion")
public class Derivacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDerivacion;

    @ManyToOne
    @JoinColumn(name = "id_documento")
    private Documento documento;

    @ManyToOne
    @JoinColumn(name = "id_remitente")
    private Usuario remitente;

    @ManyToOne
    @JoinColumn(name = "id_destinatario")
    private Usuario destinatario;

    private LocalDateTime fechaEnvio;
    private LocalDateTime fechaRecepcion;

    private String accion;
    private String proveido;
    private String estado;

    public String getFechaEnvioFormateada() {
        if (fechaEnvio == null) {
            return "";
        }
        return fechaEnvio.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}
