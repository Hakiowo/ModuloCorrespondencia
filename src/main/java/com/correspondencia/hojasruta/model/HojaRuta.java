package com.correspondencia.hojasruta.model;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Data
@Entity
@Table(name = "hoja_ruta")
public class HojaRuta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idHojaRuta;

    private Long numeroHoja;
    private Integer gestion;
    private String nombreSolicitante;
    private String accion;
    private String proveido;
    private String estado;
    private LocalDateTime fechaRegistro;

    @ManyToOne
    @JoinColumn(name = "id_usuario_destino")
    private Usuario usuarioDestino;

    @ManyToOne
    @JoinColumn(name = "id_usuario_emisor")
    private Usuario usuarioEmisor;

    @OneToOne
    @JoinColumn(name = "id_documento")
    private Documento documento;

    public String getFechaRegistroFormateada() {
        if (fechaRegistro == null) {
            return "";
        }
        return fechaRegistro.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}
