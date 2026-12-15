package com.vetcare360.controller;

import com.vetcare360.config.Mensajes;
import com.vetcare360.domain.ExpedienteMedico;
import com.vetcare360.domain.Vacuna;
import com.vetcare360.dto.ExpedienteForm;
import com.vetcare360.service.ExpedienteMedicoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** ST-01 y ST-05: expedientes médicos e historial clínico por mascota. */
@Controller
@RequestMapping("/expedientes")
public class ExpedienteMedicoController {

    private final ExpedienteMedicoService expedienteService;
    private final Mensajes mensajes;

    public ExpedienteMedicoController(ExpedienteMedicoService expedienteService,
                                      Mensajes mensajes) {
        this.expedienteService = expedienteService;
        this.mensajes = mensajes;
    }

    // Listado con búsqueda por mascota, propietario o identificación
    @GetMapping
    public String listar(@RequestParam(required = false) String texto,
                         Model model) {
        model.addAttribute("expedientes", expedienteService.buscar(texto));
        model.addAttribute("texto", texto);
        return "expedientes/listado";
    }

    // Compatibilidad con el formulario anterior que buscaba por ID de mascota
    @GetMapping("/buscar")
    public String buscarPorMascota(@RequestParam Long mascotaId) {
        return "redirect:/expedientes/mascota/" + mascotaId;
    }

    // Acceso desde el listado de mascotas ("Ver expediente")
    @GetMapping("/mascota/{mascotaId}")
    public String consultarPorMascota(@PathVariable Long mascotaId,
                                      HttpServletRequest request,
                                      RedirectAttributes redirect) {
        return expedienteService.expedienteDeMascota(mascotaId)
                .map(e -> "redirect:/expedientes/" + e.getId())
                .orElseGet(() -> {
                    redirect.addFlashAttribute("error",
                            mensajes.get("clin.msg.sinExpediente"));
                    if (request.isUserInRole("VETERINARIO")) {
                        return "redirect:/expedientes/nuevo?mascotaId=" + mascotaId;
                    }
                    return "redirect:/expedientes";
                });
    }

    @GetMapping("/nuevo")
    public String nuevo(@RequestParam(required = false) Long mascotaId,
                        Model model) {
        ExpedienteForm form = new ExpedienteForm();
        form.setMascotaId(mascotaId);
        model.addAttribute("expedienteForm", form);
        model.addAttribute("mascotas", expedienteService.mascotasSinExpediente());
        return "expedientes/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("expedienteForm") ExpedienteForm expedienteForm,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {

        if (resultado.hasErrors()) {
            model.addAttribute("mascotas", expedienteService.mascotasSinExpediente());
            return "expedientes/formulario";
        }
        try {
            ExpedienteMedico creado = expedienteService.crear(expedienteForm);
            redirect.addFlashAttribute("mensaje",
                    mensajes.get("clin.msg.expedienteCreado"));
            return "redirect:/expedientes/" + creado.getId();
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", mensajes.get(e.getMessage()));
            model.addAttribute("mascotas", expedienteService.mascotasSinExpediente());
            return "expedientes/formulario";
        }
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model,
                         RedirectAttributes redirect) {
        try {
            ExpedienteMedico expediente = expedienteService.obtenerDetalle(id);
            ExpedienteForm form = new ExpedienteForm();
            form.setMascotaId(expediente.getMascota().getId());
            form.setAlergias(expediente.getAlergias());
            form.setHistorialClinico(expediente.getHistorialClinico());
            model.addAttribute("expedienteForm", form);
            model.addAttribute("expediente", expediente);
            model.addAttribute("idExpediente", id);
            return "expedientes/formulario";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", mensajes.get(e.getMessage()));
            return "redirect:/expedientes";
        }
    }

    @PostMapping("/actualizar/{id}")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("expedienteForm") ExpedienteForm expedienteForm,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirect) {

        if (resultado.hasErrors()) {
            model.addAttribute("expediente", expedienteService.obtenerDetalle(id));
            model.addAttribute("idExpediente", id);
            return "expedientes/formulario";
        }
        try {
            expedienteService.actualizar(id, expedienteForm);
            redirect.addFlashAttribute("mensaje",
                    mensajes.get("clin.msg.expedienteActualizado"));
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", mensajes.get(e.getMessage()));
        }
        return "redirect:/expedientes/" + id;
    }

    // Detalle: datos de la mascota, consultas, vacunas e historial clínico
    @GetMapping("/{id}")
    public String verDetalle(@PathVariable Long id, Model model,
                             RedirectAttributes redirect) {
        ExpedienteMedico expediente;
        try {
            expediente = expedienteService.obtenerDetalle(id);
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", mensajes.get(e.getMessage()));
            return "redirect:/expedientes";
        }

        Long mascotaId = expediente.getMascota().getId();
        List<Vacuna> vacunas = expedienteService.obtenerVacunasPorMascota(mascotaId);

        model.addAttribute("expediente", expediente);
        model.addAttribute("consultas",
                expedienteService.obtenerConsultasPorMascota(mascotaId));
        model.addAttribute("vacunas", vacunas);
        model.addAttribute("historial", expedienteService.historial(mascotaId));
        model.addAttribute("vacunasPendientes", vacunas.stream()
                .filter(v -> "PROXIMA".equals(v.getEstado())
                        || "VENCIDA".equals(v.getEstado()))
                .count());
        return "expedientes/detalle";
    }
}
