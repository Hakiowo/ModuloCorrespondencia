package com.correspondencia.hojasruta.model;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "documento")
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDocumento;

    private String referencia;
    private String estado;

    @ManyToOne
    @JoinColumn(name = "id_usuario_creador")
    private Usuario usuarioCreador;
}
