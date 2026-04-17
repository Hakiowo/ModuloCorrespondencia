package com.correspondencia.hojasruta.service;

import com.correspondencia.hojasruta.model.Derivacion;
import com.correspondencia.hojasruta.model.Documento;
import com.correspondencia.hojasruta.model.HojaRuta;
import com.correspondencia.hojasruta.model.Usuario;
import com.correspondencia.hojasruta.repository.DerivacionRepository;
import com.correspondencia.hojasruta.repository.DocumentoRepository;
import com.correspondencia.hojasruta.repository.HojaRutaRepository;
import com.correspondencia.hojasruta.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class HojaRutaService {

    @Autowired
    private DocumentoRepository documentoRepo;

    @Autowired
    private HojaRutaRepository hojaRutaRepo;

    @Autowired
    private DerivacionRepository derivacionRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    public List<HojaRuta> listarHojasRuta(String busqueda,
                                          LocalDate fechaDesde,
                                          LocalDate fechaHasta,
                                          String estado,
                                          String accion) {
        return buscarHojas(null, busqueda, fechaDesde, fechaHasta, estado, accion, false);
    }

    public List<HojaRuta> listarHojasRutaInvalidas(String busqueda,
                                                   LocalDate fechaDesde,
                                                   LocalDate fechaHasta,
                                                   String accion) {
        return buscarHojas(null, busqueda, fechaDesde, fechaHasta, "INVALIDADA", accion, true);
    }

    public List<HojaRuta> listarHojasRutaPorDestino(Long usuarioId,
                                                    String busqueda,
                                                    LocalDate fechaDesde,
                                                    LocalDate fechaHasta,
                                                    String estado,
                                                    String accion) {
        return buscarHojas(usuarioId, busqueda, fechaDesde, fechaHasta, estado, accion, false);
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepo.findAllByOrderByUsernameAsc();
    }

    public List<Usuario> listarUsuariosExcepto(Long usuarioId) {
        return usuarioRepo.findByIdUsuarioNotOrderByUsernameAsc(usuarioId);
    }

    public HojaRuta obtenerHojaRuta(Long hojaRutaId) {
        return hojaRutaRepo.findById(hojaRutaId).orElseThrow();
    }

    @Transactional
    public HojaRuta crearHojaRuta(String nombreSolicitante,
                                  String referencia,
                                  String accion,
                                  String proveido,
                                  Long usuarioDestinoId,
                                  Long usuarioCreadorId) {
        Usuario usuarioCreador = usuarioRepo.findById(usuarioCreadorId).orElseThrow();
        Usuario usuarioDestino = usuarioRepo.findById(usuarioDestinoId).orElseThrow();

        Documento documento = new Documento();
        documento.setReferencia(referencia);
        documento.setEstado("EN_PROCESO");
        documento.setUsuarioCreador(usuarioCreador);
        Documento documentoGuardado = documentoRepo.save(documento);

        HojaRuta hojaRuta = new HojaRuta();
        Integer gestionActual = Year.now().getValue();
        hojaRuta.setGestion(gestionActual);
        hojaRuta.setNumeroHoja(generarSiguienteNumeroHoja(gestionActual));
        hojaRuta.setNombreSolicitante(nombreSolicitante);
        hojaRuta.setAccion(accion);
        hojaRuta.setProveido(normalizarTexto(proveido));
        hojaRuta.setEstado("EN_PROCESO");
        hojaRuta.setFechaRegistro(LocalDateTime.now());
        hojaRuta.setUsuarioDestino(usuarioDestino);
        hojaRuta.setUsuarioEmisor(usuarioCreador);
        hojaRuta.setDocumento(documentoGuardado);
        HojaRuta hojaGuardada = hojaRutaRepo.save(hojaRuta);

        Derivacion derivacionInicial = new Derivacion();
        derivacionInicial.setDocumento(documentoGuardado);
        derivacionInicial.setRemitente(usuarioCreador);
        derivacionInicial.setDestinatario(usuarioDestino);
        derivacionInicial.setFechaEnvio(hojaGuardada.getFechaRegistro());
        derivacionInicial.setAccion(accion);
        derivacionInicial.setProveido(normalizarTexto(proveido));
        derivacionInicial.setEstado("ENVIADO");
        derivacionRepo.save(derivacionInicial);

        return hojaGuardada;
    }

    @Transactional
    public void invalidarHojaRuta(Long hojaRutaId) {
        HojaRuta hojaRuta = obtenerHojaRuta(hojaRutaId);
        if ("COMPLETADA".equalsIgnoreCase(hojaRuta.getEstado())) {
            throw new IllegalStateException("No se puede invalidar una hoja de ruta completada.");
        }
        hojaRuta.setEstado("INVALIDADA");
        hojaRutaRepo.save(hojaRuta);

        Documento documento = hojaRuta.getDocumento();
        documento.setEstado("INVALIDADO");
        documentoRepo.save(documento);
    }

    @Transactional
    public void finalizarHojaRuta(Long hojaRutaId) {
        HojaRuta hojaRuta = obtenerHojaRuta(hojaRutaId);
        if ("INVALIDADA".equalsIgnoreCase(hojaRuta.getEstado())) {
            throw new IllegalStateException("No se puede finalizar una hoja de ruta invalidada.");
        }
        hojaRuta.setEstado("COMPLETADA");
        hojaRutaRepo.save(hojaRuta);

        Documento documento = hojaRuta.getDocumento();
        documento.setEstado("COMPLETADO");
        documentoRepo.save(documento);
    }

    @Transactional
    public void derivar(Long hojaRutaId,
                        Long remitenteId,
                        Long destinatarioId,
                        String accion,
                        String proveido) {
        HojaRuta hojaRuta = obtenerHojaRuta(hojaRutaId);
        if ("COMPLETADA".equalsIgnoreCase(hojaRuta.getEstado())) {
            throw new IllegalStateException("No se puede derivar una hoja de ruta completada.");
        }
        if ("INVALIDADA".equalsIgnoreCase(hojaRuta.getEstado())) {
            throw new IllegalStateException("No se puede derivar una hoja de ruta invalidada.");
        }

        Documento documento = hojaRuta.getDocumento();
        Usuario usuarioRemitente = usuarioRepo.findById(remitenteId).orElseThrow();
        Usuario usuarioDestinatario = usuarioRepo.findById(destinatarioId).orElseThrow();

        Derivacion derivacion = new Derivacion();
        derivacion.setDocumento(documento);
        derivacion.setRemitente(usuarioRemitente);
        derivacion.setDestinatario(usuarioDestinatario);
        derivacion.setFechaEnvio(LocalDateTime.now());
        derivacion.setAccion(accion);
        derivacion.setProveido(normalizarTexto(proveido));
        derivacion.setEstado("ENVIADO");
        derivacionRepo.save(derivacion);

        hojaRuta.setAccion(accion);
        hojaRuta.setProveido(normalizarTexto(proveido));
        hojaRuta.setUsuarioEmisor(usuarioRemitente);
        hojaRuta.setUsuarioDestino(usuarioDestinatario);
        hojaRuta.setEstado("EN_PROCESO");
        hojaRutaRepo.save(hojaRuta);

        documento.setEstado("EN_PROCESO");
        documentoRepo.save(documento);
    }

    public List<Derivacion> obtenerHistorial(Long hojaRutaId) {
        HojaRuta hojaRuta = obtenerHojaRuta(hojaRutaId);
        return derivacionRepo.findByDocumentoIdDocumentoOrderByFechaEnvioAsc(
                hojaRuta.getDocumento().getIdDocumento()
        );
    }

    public boolean usuarioParticipoEnHoja(HojaRuta hojaRuta, Long usuarioId) {
        if (hojaRuta.getUsuarioDestino() != null && hojaRuta.getUsuarioDestino().getIdUsuario().equals(usuarioId)) {
            return true;
        }

        Long documentoId = hojaRuta.getDocumento().getIdDocumento();
        return derivacionRepo.existsByDocumentoIdDocumentoAndRemitenteIdUsuario(documentoId, usuarioId)
                || derivacionRepo.existsByDocumentoIdDocumentoAndDestinatarioIdUsuario(documentoId, usuarioId);
    }

    private Long generarSiguienteNumeroHoja(Integer gestion) {
        Long maxNumero = hojaRutaRepo.obtenerMaxNumeroHojaPorGestion(gestion);
        if (maxNumero != null && maxNumero > 0) {
            return maxNumero + 1;
        }
        return 1L;
    }

    private List<HojaRuta> buscarHojas(Long usuarioDestinoId,
                                       String busqueda,
                                       LocalDate fechaDesde,
                                       LocalDate fechaHasta,
                                       String estado,
                                       String accion,
                                       boolean soloInvalidas) {
        String textoBusqueda = normalizarBusqueda(busqueda);
        String estadoFiltro = normalizarTexto(estado);
        String accionFiltro = normalizarTexto(accion);
        LocalDateTime fechaDesdeFiltro = fechaDesde != null ? fechaDesde.atStartOfDay() : null;
        LocalDateTime fechaHastaFiltro = fechaHasta != null ? fechaHasta.plusDays(1).atStartOfDay() : null;

        List<HojaRuta> hojas;
        if (soloInvalidas) {
            hojas = hojaRutaRepo.findByEstadoOrderByFechaRegistroDesc("INVALIDADA");
        } else if (usuarioDestinoId != null) {
            hojas = hojaRutaRepo.findParticipadasPorUsuario("INVALIDADA", usuarioDestinoId);
        } else {
            hojas = hojaRutaRepo.findByEstadoNotOrderByFechaRegistroDesc("INVALIDADA");
        }

        return hojas.stream()
                .filter(hoja -> estadoFiltro == null || estadoFiltro.equals(hoja.getEstado()))
                .filter(hoja -> accionFiltro == null || accionFiltro.equals(hoja.getAccion()))
                .filter(hoja -> fechaDesdeFiltro == null || !hoja.getFechaRegistro().isBefore(fechaDesdeFiltro))
                .filter(hoja -> fechaHastaFiltro == null || hoja.getFechaRegistro().isBefore(fechaHastaFiltro))
                .filter(hoja -> coincideBusqueda(hoja, textoBusqueda))
                .collect(Collectors.toList());
    }

    private String normalizarTexto(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private String normalizarBusqueda(String valor) {
        if (valor == null || valor.isBlank()) {
            return "";
        }
        return valor.trim().toLowerCase(Locale.ROOT);
    }

    private boolean coincideBusqueda(HojaRuta hojaRuta, String busqueda) {
        if (busqueda == null || busqueda.isBlank()) {
            return true;
        }

        return contiene(String.valueOf(hojaRuta.getNumeroHoja()), busqueda)
                || contiene(hojaRuta.getNombreSolicitante(), busqueda)
                || contiene(hojaRuta.getDocumento() != null ? hojaRuta.getDocumento().getReferencia() : null, busqueda)
                || contiene(hojaRuta.getUsuarioEmisor() != null ? hojaRuta.getUsuarioEmisor().getNombrePersona() : null, busqueda)
                || contiene(hojaRuta.getUsuarioDestino() != null ? hojaRuta.getUsuarioDestino().getNombrePersona() : null, busqueda)
                || contiene(hojaRuta.getGestion() != null ? hojaRuta.getGestion().toString() : null, busqueda);
    }

    private boolean contiene(String valor, String busqueda) {
        return valor != null && valor.toLowerCase(Locale.ROOT).contains(busqueda);
    }
}
