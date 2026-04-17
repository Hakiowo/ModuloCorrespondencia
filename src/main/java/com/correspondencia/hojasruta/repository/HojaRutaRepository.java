package com.correspondencia.hojasruta.repository;

import com.correspondencia.hojasruta.model.HojaRuta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HojaRutaRepository extends JpaRepository<HojaRuta, Long> {
    List<HojaRuta> findByEstadoNotOrderByFechaRegistroDesc(String estado);
    List<HojaRuta> findByEstadoOrderByFechaRegistroDesc(String estado);
    List<HojaRuta> findByEstadoNotAndUsuarioDestinoIdUsuarioOrderByFechaRegistroDesc(String estado, Long usuarioId);

    @Query("""
            select distinct h
            from HojaRuta h
            join h.documento doc
            join Derivacion d on d.documento = doc
            where h.estado <> :estadoExcluido
              and (
                    d.remitente.idUsuario = :usuarioId
                    or d.destinatario.idUsuario = :usuarioId
                    or h.usuarioDestino.idUsuario = :usuarioId
              )
            order by h.fechaRegistro desc
            """)
    List<HojaRuta> findParticipadasPorUsuario(
            @Param("estadoExcluido") String estadoExcluido,
            @Param("usuarioId") Long usuarioId
    );

    @Query("select coalesce(max(h.numeroHoja), 0) from HojaRuta h where h.gestion = :gestion")
    Long obtenerMaxNumeroHojaPorGestion(@Param("gestion") Integer gestion);
}
