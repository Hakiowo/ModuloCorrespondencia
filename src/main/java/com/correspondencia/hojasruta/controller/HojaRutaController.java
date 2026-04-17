package com.correspondencia.hojasruta.controller;

import com.correspondencia.hojasruta.model.HojaRuta;
import com.correspondencia.hojasruta.service.HojaRutaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;

@Controller
@RequestMapping("/sistema")
public class HojaRutaController {

    private static final int TAMANIO_PAGINA = 10;

    @Autowired
    private HojaRutaService service;

    @ModelAttribute("accionesDisponibles")
    public List<String> accionesDisponibles() {
        return List.of(
                "dar curso",
                "contestar",
                "tomar nota",
                "archivar",
                "terminar",
                "en espera",
                "informar",
                "coordinar",
                "otro"
        );
    }

    @ModelAttribute("estadosDisponibles")
    public List<String> estadosDisponibles() {
        return List.of(
                "EN_PROCESO",
                "COMPLETADA",
                "INVALIDADA"
        );
    }

    @ModelAttribute("usuarioNombreSesion")
    public String usuarioNombreSesion(HttpSession session) {
        Object nombre = session.getAttribute("usuarioNombre");
        return nombre != null ? nombre.toString() : "";
    }

    @ModelAttribute("esAdminSesion")
    public boolean esAdminSesion(HttpSession session) {
        return esAdmin(session);
    }

    @ModelAttribute("usuarioIdSesion")
    public Long usuarioIdSesion(HttpSession session) {
        Object usuarioId = session.getAttribute("usuarioId");
        return usuarioId instanceof Long ? (Long) usuarioId : null;
    }

    @GetMapping
    public String inicio(HttpSession session) {
        if (!autenticado(session)) {
            return "redirect:/login";
        }
        return "redirect:/sistema/hojas";
    }

    @GetMapping("/nuevo")
    public String redirigirNuevo(HttpSession session, RedirectAttributes redirectAttributes) {
        if (!esAdmin(session)) {
            redirectAttributes.addFlashAttribute("mensajeError", "Solo el administrador puede crear hojas de ruta.");
            return "redirect:/sistema/hojas";
        }
        return "redirect:/sistema/hojas/nueva";
    }

    @GetMapping("/hojas")
    public String listar(@RequestParam(required = false) String busqueda,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
                         @RequestParam(required = false) String estado,
                         @RequestParam(required = false) String accion,
                         @RequestParam(defaultValue = "1") int pagina,
                         Model model,
                         HttpSession session) {
        if (!autenticado(session)) {
            return "redirect:/login";
        }

        List<HojaRuta> hojasFiltradas;
        if (esAdmin(session)) {
            hojasFiltradas = service.listarHojasRuta(busqueda, fechaDesde, fechaHasta, estado, accion);
            model.addAttribute("titulo", "Listado General de Hojas de Ruta");
            model.addAttribute("verInvalidas", true);
            model.addAttribute("puedeCrear", true);
            model.addAttribute("puedeInvalidar", true);
            model.addAttribute("puedeFinalizar", true);
            model.addAttribute("listadoInvalidas", false);
        } else {
            Long usuarioId = (Long) session.getAttribute("usuarioId");
            hojasFiltradas = service.listarHojasRutaPorDestino(usuarioId, busqueda, fechaDesde, fechaHasta, estado, accion);
            model.addAttribute("titulo", "Hojas de Ruta Recibidas");
            model.addAttribute("verInvalidas", false);
            model.addAttribute("puedeCrear", false);
            model.addAttribute("puedeInvalidar", false);
            model.addAttribute("puedeFinalizar", false);
            model.addAttribute("listadoInvalidas", false);
        }

        agregarPaginacion(model, hojasFiltradas, pagina);
        agregarFiltros(model, busqueda, fechaDesde, fechaHasta, estado, accion);
        return "hojas/lista";
    }

    @GetMapping("/hojas/invalidadas")
    public String listarInvalidas(@RequestParam(required = false) String busqueda,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
                                  @RequestParam(required = false) String accion,
                                  @RequestParam(defaultValue = "1") int pagina,
                                  Model model,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        if (!esAdmin(session)) {
            redirectAttributes.addFlashAttribute("mensajeError", "Solo el administrador puede ver hojas invalidadas.");
            return "redirect:/sistema/hojas";
        }

        List<HojaRuta> hojasFiltradas = service.listarHojasRutaInvalidas(busqueda, fechaDesde, fechaHasta, accion);
        agregarPaginacion(model, hojasFiltradas, pagina);
        model.addAttribute("titulo", "Hojas de Ruta Invalidadas");
        model.addAttribute("verInvalidas", false);
        model.addAttribute("puedeCrear", true);
        model.addAttribute("puedeInvalidar", true);
        model.addAttribute("puedeFinalizar", false);
        model.addAttribute("listadoInvalidas", true);
        agregarFiltros(model, busqueda, fechaDesde, fechaHasta, "INVALIDADA", accion);
        return "hojas/lista";
    }

    @GetMapping("/hojas/nueva")
    public String nueva(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!esAdmin(session)) {
            redirectAttributes.addFlashAttribute("mensajeError", "Solo el administrador puede crear hojas de ruta.");
            return "redirect:/sistema/hojas";
        }

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        model.addAttribute("usuarios", service.listarUsuariosExcepto(usuarioId));
        return "hojas/formulario";
    }

    @PostMapping("/hojas")
    public String crear(@RequestParam String nombreSolicitante,
                        @RequestParam String referencia,
                        @RequestParam String accion,
                        @RequestParam(required = false) String proveido,
                        @RequestParam Long usuarioDestinoId,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        if (!esAdmin(session)) {
            redirectAttributes.addFlashAttribute("mensajeError", "Solo el administrador puede crear hojas de ruta.");
            return "redirect:/sistema/hojas";
        }

        Long usuarioCreadorId = (Long) session.getAttribute("usuarioId");
        service.crearHojaRuta(nombreSolicitante, referencia, accion, proveido, usuarioDestinoId, usuarioCreadorId);
        redirectAttributes.addFlashAttribute("mensajeExito", "Hoja de ruta creada correctamente.");
        return "redirect:/sistema/hojas";
    }

    @PostMapping("/hojas/{id}/eliminar")
    public String invalidar(@PathVariable Long id,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        if (!esAdmin(session)) {
            redirectAttributes.addFlashAttribute("mensajeError", "Solo el administrador puede invalidar hojas de ruta.");
            return "redirect:/sistema/hojas";
        }

        try {
            service.invalidarHojaRuta(id);
            redirectAttributes.addFlashAttribute("mensajeExito", "Hoja de ruta invalidada correctamente.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/sistema/hojas";
    }

    @PostMapping("/hojas/{id}/finalizar")
    public String finalizar(@PathVariable Long id,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        if (!esAdmin(session)) {
            redirectAttributes.addFlashAttribute("mensajeError", "Solo el administrador puede finalizar hojas de ruta.");
            return "redirect:/sistema/hojas";
        }

        try {
            service.finalizarHojaRuta(id);
            redirectAttributes.addFlashAttribute("mensajeExito", "Hoja de ruta finalizada correctamente.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/sistema/hojas";
    }

    @GetMapping("/hojas/{id}/seguimiento")
    public String seguimiento(@PathVariable Long id,
                              Model model,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        if (!autenticado(session)) {
            return "redirect:/login";
        }

        HojaRuta hojaRuta = service.obtenerHojaRuta(id);
        if (!esAdmin(session) && !usuarioParticipo(hojaRuta, session)) {
            redirectAttributes.addFlashAttribute("mensajeError", "No tiene acceso a esta hoja de ruta.");
            return "redirect:/sistema/hojas";
        }

        model.addAttribute("hoja", hojaRuta);
        model.addAttribute("historial", service.obtenerHistorial(id));
        return "hojas/seguimiento";
    }

    @GetMapping("/hojas/{id}/imprimir")
    public String imprimir(@PathVariable Long id,
                           Model model,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        if (!autenticado(session)) {
            return "redirect:/login";
        }

        HojaRuta hojaRuta = service.obtenerHojaRuta(id);
        if (!esAdmin(session) && !usuarioParticipo(hojaRuta, session)) {
            redirectAttributes.addFlashAttribute("mensajeError", "No tiene acceso a esta hoja de ruta.");
            return "redirect:/sistema/hojas";
        }

        model.addAttribute("hoja", hojaRuta);
        model.addAttribute("historial", service.obtenerHistorial(id));
        model.addAttribute("gestion", hojaRuta.getGestion() != null ? hojaRuta.getGestion() : Year.now().getValue());
        model.addAttribute("iteraciones", List.of(0, 1, 2, 3));
        return "hojas/imprimir";
    }

    @GetMapping("/hojas/{id}/derivar")
    public String derivarForm(@PathVariable Long id,
                              Model model,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        if (!autenticado(session)) {
            return "redirect:/login";
        }

        HojaRuta hojaRuta = service.obtenerHojaRuta(id);
        if (!esDestinoActual(hojaRuta, session)) {
            redirectAttributes.addFlashAttribute("mensajeError", "Solo el usuario destino actual puede derivar esta hoja.");
            return "redirect:/sistema/hojas";
        }

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        model.addAttribute("hoja", hojaRuta);
        model.addAttribute("usuarios", service.listarUsuariosExcepto(usuarioId));
        return "hojas/derivar";
    }

    @PostMapping("/hojas/{id}/derivar")
    public String derivar(@PathVariable Long id,
                          @RequestParam Long destinatarioId,
                          @RequestParam String accion,
                          @RequestParam(required = false) String proveido,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        if (!autenticado(session)) {
            return "redirect:/login";
        }

        HojaRuta hojaRuta = service.obtenerHojaRuta(id);
        if (!esDestinoActual(hojaRuta, session)) {
            redirectAttributes.addFlashAttribute("mensajeError", "Solo el usuario destino actual puede derivar esta hoja.");
            return "redirect:/sistema/hojas";
        }

        try {
            Long remitenteId = (Long) session.getAttribute("usuarioId");
            service.derivar(id, remitenteId, destinatarioId, accion, proveido);
            redirectAttributes.addFlashAttribute("mensajeExito", "Hoja de ruta derivada correctamente.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }

        return "redirect:/sistema/hojas";
    }

    private boolean autenticado(HttpSession session) {
        return session.getAttribute("usuarioId") != null;
    }

    private boolean esAdmin(HttpSession session) {
        Object rol = session.getAttribute("usuarioRol");
        if (rol == null) {
            return false;
        }

        String nombreRol = rol.toString().trim().toLowerCase();
        return "admin".equals(nombreRol) || "administrador".equals(nombreRol);
    }

    private boolean esDestinoActual(HojaRuta hojaRuta, HttpSession session) {
        if (hojaRuta.getUsuarioDestino() == null) {
            return false;
        }

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        return hojaRuta.getUsuarioDestino().getIdUsuario().equals(usuarioId);
    }

    private boolean usuarioParticipo(HojaRuta hojaRuta, HttpSession session) {
        Long usuarioId = (Long) session.getAttribute("usuarioId");
        return usuarioId != null && service.usuarioParticipoEnHoja(hojaRuta, usuarioId);
    }

    private void agregarFiltros(Model model,
                                String busqueda,
                                LocalDate fechaDesde,
                                LocalDate fechaHasta,
                                String estado,
                                String accion) {
        model.addAttribute("busqueda", busqueda);
        model.addAttribute("fechaDesde", fechaDesde);
        model.addAttribute("fechaHasta", fechaHasta);
        model.addAttribute("estadoFiltro", estado);
        model.addAttribute("accionFiltro", accion);
    }

    private void agregarPaginacion(Model model, List<HojaRuta> hojasFiltradas, int paginaSolicitada) {
        int totalRegistros = hojasFiltradas.size();
        int totalPaginas = (int) Math.ceil((double) totalRegistros / TAMANIO_PAGINA);
        int paginaActual = Math.max(1, paginaSolicitada);

        if (totalPaginas > 0 && paginaActual > totalPaginas) {
            paginaActual = totalPaginas;
        }

        int inicio = totalRegistros == 0 ? 0 : (paginaActual - 1) * TAMANIO_PAGINA;
        int fin = totalRegistros == 0 ? 0 : Math.min(inicio + TAMANIO_PAGINA, totalRegistros);

        model.addAttribute("hojas", hojasFiltradas.subList(inicio, fin));
        model.addAttribute("paginaActual", paginaActual);
        model.addAttribute("totalPaginas", totalPaginas);
        model.addAttribute("totalRegistros", totalRegistros);
        model.addAttribute("desdeRegistro", totalRegistros == 0 ? 0 : inicio + 1);
        model.addAttribute("hastaRegistro", fin);
    }
}
