package com.vetcare360.controller;

import com.vetcare360.config.Mensajes;
import com.vetcare360.domain.ConsultaMedica;
import com.vetcare360.dto.ConsultaForm;
import com.vetcare360.repository.MascotaRepository;
import com.vetcare360.service.ConsultaMedicaService;
import com.vetcare360.service.UsuarioService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HU-008 y ST-01/ST-02: registro de consultas con diagnóstico y tratamiento. */
@Controller
@RequestMapping("/consultas")
public class ConsultaMedicaController {

    private final ConsultaMedicaService consultaService;
    private final MascotaRepository mascotaRepository;
    private final UsuarioService usuarioService;
    private final Mensajes mensajes;

    public ConsultaMedicaController(ConsultaMedicaService consultaService,
                                    MascotaRepository mascotaRepository,
                                    UsuarioService usuarioService,
                                    Mensajes mensajes) {
        this.consultaService = consultaService;
        this.mascotaRepository = mascotaRepository;
        this.usuarioService = usuarioService;
        this.mensajes = mensajes;
    }

    @GetMapping
    public String listar(
            @RequestParam(required = false) Long mascotaId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) String texto,
            Model model) {

        model.addAttribute("consultas",
                consultaService.filtrar(mascotaId, desde, hasta, texto));
        model.addAttribute("mascotas", mascotaRepository.findAll());
        model.addAttribute("mascotaId", mascotaId);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("texto", texto);
        return "consultas/listado";
    }

    @GetMapping("/nueva")
    public String nueva(@RequestParam(required = false) Long citaId, Model model) {
        ConsultaForm form = new ConsultaForm();
        form.setCitaId(citaId);
        model.addAttribute("consultaForm", form);
        cargarCitas(model);
        return "consultas/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("consultaForm") ConsultaForm consultaForm,
            BindingResult resultado,
            Authentication auth,
            Model model,
            RedirectAttributes redirect) {

        if (resultado.hasErrors()) {
            cargarCitas(model);
            return "consultas/formulario";
        }

        try {
            consultaService.guardar(consultaForm,
                    usuarioService.nombreDe(auth.getName()));
            redirect.addFlashAttribute("mensaje",
                    mensajes.get("clin.msg.consultaGuardada"));
            return "redirect:/consultas";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", mensajes.get(e.getMessage()));
            cargarCitas(model);
            return "consultas/formulario";
        }
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model,
                         RedirectAttributes redirect) {
        try {
            ConsultaMedica consulta = consultaService.obtenerPorId(id);
            ConsultaForm form = new ConsultaForm();
            form.setCitaId(consulta.getCita().getId());
            form.setDiagnostico(consulta.getDiagnostico());
            form.setTratamiento(consulta.getTratamiento());
            form.setObservaciones(consulta.getObservaciones());

            model.addAttribute("consultaForm", form);
            model.addAttribute("consulta", consulta);
            model.addAttribute("idConsulta", id);
            return "consultas/formulario";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", mensajes.get(e.getMessage()));
            return "redirect:/consultas";
        }
    }

    @PostMapping("/actualizar/{id}")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("consultaForm") ConsultaForm consultaForm,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {

        if (resultado.hasErrors()) {
            return volverAEdicion(id, model, null);
        }

        try {
            consultaService.actualizar(id, consultaForm);
            redirect.addFlashAttribute("mensaje",
                    mensajes.get("clin.msg.consultaActualizada"));
            return "redirect:/consultas";
        } catch (IllegalArgumentException e) {
            return volverAEdicion(id, model, e.getMessage());
        }
    }

    private String volverAEdicion(Long id, Model model, String claveError) {
        model.addAttribute("idConsulta", id);
        model.addAttribute("consulta", consultaService.obtenerPorId(id));
        if (claveError != null) {
            model.addAttribute("error", mensajes.get(claveError));
        }
        return "consultas/formulario";
    }

    private void cargarCitas(Model model) {
        model.addAttribute("citas", consultaService.citasDisponibles());
    }
}
