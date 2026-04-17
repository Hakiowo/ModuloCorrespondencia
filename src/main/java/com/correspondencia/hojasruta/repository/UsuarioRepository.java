package com.correspondencia.hojasruta.repository;

import com.correspondencia.hojasruta.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    List<Usuario> findAllByOrderByUsernameAsc();
    List<Usuario> findByIdUsuarioNotOrderByUsernameAsc(Long usuarioId);
    Optional<Usuario> findByUsernameAndPassword(String username, String password);
}
