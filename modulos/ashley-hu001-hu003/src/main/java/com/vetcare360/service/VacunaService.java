package com.vetcare360.service;

import com.vetcare360.domain.Mascota;
import com.vetcare360.domain.Vacuna;
import com.vetcare360.dto.VacunaForm;
import com.vetcare360.repository.MascotaRepository;
import com.vetcare360.repository.VacunaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VacunaService {

    private final VacunaRepository vacunaRepository;
    private final MascotaRepository mascotaRepository;
    private final ExpedienteMedicoService expedienteService;

    public VacunaService(VacunaRepository vacunaRepository,
                         MascotaRepository mascotaRepository,
                         ExpedienteMedicoService expedienteService) {
        this.vacunaRepository = vacunaRepository;
        this.mascotaRepository = mascotaRepository;
        this.expedienteService = expedienteService;
    }

    /**
     * Filtra por mascota y texto con JPQL; el estado (VIGENTE, PROXIMA,
     * VENCIDA, COMPLETA o PENDIENTES = próximas + vencidas) se calcula en Java
     * porque depende de la fecha actual.
     */
    public List<Vacuna> filtrar(Long mascotaId, String texto, String estado) {
        List<Vacuna> vacunas = vacunaRepository.filtrar(mascotaId,
                Busqueda.patron(texto));
        if (estado == null || estado.isBlank()) {
            return vacunas;
        }
        if ("PENDIENTES".equals(estado)) {
            return vacunas.stream()
                    .filter(v -> "PROXIMA".equals(v.getEstado())
                            || "VENCIDA".equals(v.getEstado()))
                    .toList();
        }
        return vacunas.stream()
                .filter(v -> estado.equals(v.getEstado()))
                .toList();
    }

    public Vacuna obtenerPorId(Long id) {
        return vacunaRepository.findDetalleById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "clin.error.vacunaNoExiste"));
    }

    public List<Mascota> listarMascotas() {
        return mascotaRepository.findAll();
    }

    @Transactional
    public Vacuna guardar(VacunaForm form, String veterinario) {
        Vacuna vacuna = new Vacuna();
        vacuna.setVeterinario(veterinario);
        asignarDatos(vacuna, form);
        expedienteService.asegurarExpediente(vacuna.getMascota());
        return vacunaRepository.save(vacuna);
    }

    @Transactional
    public void actualizar(Long id, VacunaForm form) {
        Vacuna vacuna = vacunaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "clin.error.vacunaNoExiste"));
        asignarDatos(vacuna, form);
        expedienteService.asegurarExpediente(vacuna.getMascota());
        vacunaRepository.save(vacuna);
    }

    @Transactional
    public void eliminar(Long id) {
        Vacuna vacuna = vacunaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "clin.error.vacunaNoExiste"));
        vacunaRepository.delete(vacuna);
    }

    private void asignarDatos(Vacuna vacuna, VacunaForm form) {
        if (form.getProximaDosis() != null
                && !form.getProximaDosis().isAfter(form.getFechaAplicacion())) {
            throw new IllegalArgumentException("clin.error.proximaDosis");
        }

        Mascota mascota = mascotaRepository.findById(form.getMascotaId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "clin.error.mascotaNoExiste"));

        vacuna.setMascota(mascota);
        vacuna.setNombre(form.getNombre().trim());
        vacuna.setFechaAplicacion(form.getFechaAplicacion());
        vacuna.setProximaDosis(form.getProximaDosis());
        vacuna.setLote(Busqueda.limpiar(form.getLote()));
        vacuna.setObservaciones(Busqueda.limpiar(form.getObservaciones()));
    }
}
