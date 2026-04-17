package com.correspondencia.hojasruta.repository;

import com.correspondencia.hojasruta.model.Derivacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DerivacionRepository extends JpaRepository<Derivacion, Long> {

    List<Derivacion> findByDocumentoIdDocumento(Long id);

    List<Derivacion> findByDocumentoIdDocumentoOrderByFechaEnvioAsc(Long documentoId);

    Derivacion findFirstByDocumentoIdDocumentoOrderByFechaEnvioAsc(Long documentoId);

    boolean existsByDocumentoIdDocumentoAndRemitenteIdUsuario(Long documentoId, Long usuarioId);

    boolean existsByDocumentoIdDocumentoAndDestinatarioIdUsuario(Long documentoId, Long usuarioId);

    void deleteByDocumentoIdDocumento(Long documentoId);
}
