package com.correspondencia.hojasruta.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUsuario;

    private String username;
    private String password;

    @ManyToOne
    @JoinColumn(name = "id_persona")
    private Persona persona;

    @ManyToOne
    @JoinColumn(name = "id_rol")
    private Rol rol;

    public String getNombreMostrado() {
        if (persona != null && persona.getNombre() != null && !persona.getNombre().isBlank()) {
            return persona.getNombre() + " (" + username + ")";
        }
        return username;
    }

    public String getNombrePersona() {
        if (persona != null && persona.getNombre() != null && !persona.getNombre().isBlank()) {
            return persona.getNombre();
        }
        return username;
    }
}
