package com.correspondencia.hojasruta.controller;

import com.correspondencia.hojasruta.model.Usuario;
import com.correspondencia.hojasruta.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping("/login")
    public String login(HttpSession session) {
        if (session.getAttribute("usuarioId") != null) {
            return "redirect:/sistema/hojas";
        }
        return "auth/login";
    }

    @PostMapping("/login")
    public String autenticar(@RequestParam String username,
                             @RequestParam String password,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioRepository.findByUsernameAndPassword(username, password).orElse(null);
        if (usuario == null) {
            redirectAttributes.addFlashAttribute("mensajeError", "Credenciales invalidas.");
            return "redirect:/login";
        }

        session.setAttribute("usuarioId", usuario.getIdUsuario());
        session.setAttribute("usuarioNombre", usuario.getNombreMostrado());
        session.setAttribute("usuarioRol", usuario.getRol() != null ? usuario.getRol().getNombre() : "");
        return "redirect:/sistema/hojas";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
