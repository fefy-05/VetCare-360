package com.vetcare360.controller;

import com.vetcare360.config.Mensajes;
import com.vetcare360.domain.Vacuna;
import com.vetcare360.dto.VacunaForm;
import com.vetcare360.service.UsuarioService;
import com.vetcare360.service.VacunaService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** ST-03 y ST-04: módulo de vacunas relacionado con mascotas y expedientes. */
@Controller
@RequestMapping("/vacunas")
public class VacunaController {

    private final VacunaService vacunaService;
    private final UsuarioService usuarioService;
    private final Mensajes mensajes;

    public VacunaController(VacunaService vacunaService,
                           UsuarioService usuarioService,
                           Mensajes mensajes) {
        this.vacunaService = vacunaService;
        this.usuarioService = usuarioService;
        this.mensajes = mensajes;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) Long mascotaId,
                         @RequestParam(required = false) String texto,
                         @RequestParam(required = false) String estado,
                         Model model) {
        model.addAttribute("vacunas", vacunaService.filtrar(mascotaId, texto, estado));
        model.addAttribute("mascotas", vacunaService.listarMascotas());
        model.addAttribute("mascotaId", mascotaId);
        model.addAttribute("texto", texto);
        model.addAttribute("estado", estado);
        return "vacunas/listado";
    }

    @GetMapping("/nueva")
    public String nueva(@RequestParam(required = false) Long mascotaId,
                        Model model) {
        VacunaForm form = new VacunaForm();
        form.setMascotaId(mascotaId);
        form.setFechaAplicacion(java.time.LocalDate.now());
        model.addAttribute("vacunaForm", form);
        model.addAttribute("mascotas", vacunaService.listarMascotas());
        return "vacunas/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("vacunaForm") VacunaForm vacunaForm,
                          BindingResult resultado,
                          Authentication auth,
                          Model model,
                          RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            model.addAttribute("mascotas", vacunaService.listarMascotas());
            return "vacunas/formulario";
        }
        try {
            vacunaService.guardar(vacunaForm, usuarioService.nombreDe(auth.getName()));
            redirect.addFlashAttribute("mensaje", mensajes.get("clin.msg.vacunaGuardada"));
            return "redirect:/vacunas";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", mensajes.get(e.getMessage()));
            model.addAttribute("mascotas", vacunaService.listarMascotas());
            return "vacunas/formulario";
        }
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model,
                         RedirectAttributes redirect) {
        try {
            Vacuna vacuna = vacunaService.obtenerPorId(id);
            VacunaForm form = new VacunaForm();
            form.setMascotaId(vacuna.getMascota().getId());
            form.setNombre(vacuna.getNombre());
            form.setFechaAplicacion(vacuna.getFechaAplicacion());
            form.setProximaDosis(vacuna.getProximaDosis());
            form.setLote(vacuna.getLote());
            form.setObservaciones(vacuna.getObservaciones());
            model.addAttribute("vacunaForm", form);
            model.addAttribute("idVacuna", id);
            model.addAttribute("mascotas", vacunaService.listarMascotas());
            return "vacunas/formulario";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", mensajes.get(e.getMessage()));
            return "redirect:/vacunas";
        }
    }

    @PostMapping("/actualizar/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("vacunaForm") VacunaForm vacunaForm,
                             BindingResult resultado,
                             Model model,
                             RedirectAttributes redirect) {
        model.addAttribute("idVacuna", id);
        if (resultado.hasErrors()) {
            model.addAttribute("mascotas", vacunaService.listarMascotas());
            return "vacunas/formulario";
        }
        try {
            vacunaService.actualizar(id, vacunaForm);
            redirect.addFlashAttribute("mensaje", mensajes.get("clin.msg.vacunaActualizada"));
            return "redirect:/vacunas";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", mensajes.get(e.getMessage()));
            model.addAttribute("mascotas", vacunaService.listarMascotas());
            return "vacunas/formulario";
        }
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            vacunaService.eliminar(id);
            redirect.addFlashAttribute("mensaje", mensajes.get("clin.msg.vacunaEliminada"));
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", mensajes.get(e.getMessage()));
        }
        return "redirect:/vacunas";
    }
}
