package com.vetcare360.service;

import com.vetcare360.domain.Cita;
import com.vetcare360.domain.ConsultaMedica;
import com.vetcare360.dto.ConsultaForm;
import com.vetcare360.repository.CitaRepository;
import com.vetcare360.repository.ConsultaMedicaRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultaMedicaService {

    private static final String CITA_CANCELADA = "Cancelada";
    private static final String CITA_REALIZADA = "Realizada";

    private final ConsultaMedicaRepository consultaRepository;
    private final CitaRepository citaRepository;
    private final ExpedienteMedicoService expedienteService;

    public ConsultaMedicaService(
            ConsultaMedicaRepository consultaRepository,
            CitaRepository citaRepository,
            ExpedienteMedicoService expedienteService) {
        this.consultaRepository = consultaRepository;
        this.citaRepository = citaRepository;
        this.expedienteService = expedienteService;
    }

    public List<ConsultaMedica> listar() {
        return filtrar(null, null, null, null);
    }

    /** Filtro por mascota, rango de fechas (inclusive) y texto. */
    public List<ConsultaMedica> filtrar(Long mascotaId, LocalDate desde,
                                        LocalDate hasta, String texto) {
        LocalDateTime inicio = desde == null ? null : desde.atStartOfDay();
        LocalDateTime fin = hasta == null ? null : hasta.plusDays(1).atStartOfDay();
        return consultaRepository.filtrar(mascotaId, inicio, fin,
                Busqueda.patron(texto));
    }

    public ConsultaMedica obtenerPorId(Long id) {
        return consultaRepository.findDetalleById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "clin.error.consultaNoExiste"));
    }

    public List<Cita> citasDisponibles() {
        return consultaRepository.citasDisponibles();
    }

    /**
     * Registra la consulta en una sola transacción:
     * guarda diagnóstico y tratamiento, marca la cita como Realizada
     * y crea el expediente de la mascota si aún no existe.
     */
    @Transactional
    public ConsultaMedica guardar(ConsultaForm form, String veterinario) {
        Cita cita = citaRepository.findById(form.getCitaId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "clin.error.citaNoExiste"));

        if (CITA_CANCELADA.equalsIgnoreCase(cita.getEstado())) {
            throw new IllegalArgumentException("clin.error.citaCancelada");
        }
        if (consultaRepository.existsByCita_Id(cita.getId())) {
            throw new IllegalArgumentException("clin.error.citaConConsulta");
        }

        ConsultaMedica consulta = new ConsultaMedica();
        consulta.setCita(cita);
        consulta.setVeterinario(veterinario);
        asignarDatos(consulta, form);

        cita.setEstado(CITA_REALIZADA);
        citaRepository.save(cita);
        expedienteService.asegurarExpediente(cita.getMascota());

        return consultaRepository.save(consulta);
    }

    @Transactional
    public void actualizar(Long id, ConsultaForm form) {
        ConsultaMedica consulta = consultaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "clin.error.consultaNoExiste"));
        asignarDatos(consulta, form);
        consultaRepository.save(consulta);
    }

    private void asignarDatos(ConsultaMedica consulta, ConsultaForm form) {
        consulta.setDiagnostico(form.getDiagnostico().trim());
        consulta.setTratamiento(form.getTratamiento().trim());
        consulta.setObservaciones(Busqueda.limpiar(form.getObservaciones()));
    }
}
