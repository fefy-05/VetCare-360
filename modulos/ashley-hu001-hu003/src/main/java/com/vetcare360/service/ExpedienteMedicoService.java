package com.vetcare360.service;

import com.vetcare360.domain.ConsultaMedica;
import com.vetcare360.domain.EventoClinico;
import com.vetcare360.domain.ExpedienteMedico;
import com.vetcare360.domain.Mascota;
import com.vetcare360.domain.Vacuna;
import com.vetcare360.dto.ExpedienteForm;
import com.vetcare360.repository.ConsultaMedicaRepository;
import com.vetcare360.repository.ExpedienteMedicoRepository;
import com.vetcare360.repository.MascotaRepository;
import com.vetcare360.repository.VacunaRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExpedienteMedicoService {

    private final ExpedienteMedicoRepository expedienteRepository;
    private final ConsultaMedicaRepository consultaRepository;
    private final VacunaRepository vacunaRepository;
    private final MascotaRepository mascotaRepository;

    public ExpedienteMedicoService(
            ExpedienteMedicoRepository expedienteRepository,
            ConsultaMedicaRepository consultaRepository,
            VacunaRepository vacunaRepository,
            MascotaRepository mascotaRepository) {
        this.expedienteRepository = expedienteRepository;
        this.consultaRepository = consultaRepository;
        this.vacunaRepository = vacunaRepository;
        this.mascotaRepository = mascotaRepository;
    }

    public List<ExpedienteMedico> listarExpedientes() {
        return expedienteRepository.buscar(null);
    }

    /** Busca por nombre de mascota, propietario o identificación. */
    public List<ExpedienteMedico> buscar(String texto) {
        return expedienteRepository.buscar(Busqueda.patron(texto));
    }

    public Optional<ExpedienteMedico> buscarPorId(Long id) {
        return expedienteRepository.findDetalleById(id);
    }

    public ExpedienteMedico obtenerDetalle(Long id) {
        return expedienteRepository.findDetalleById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "clin.error.expedienteNoExiste"));
    }

    public List<ExpedienteMedico> buscarPorMascota(Long mascotaId) {
        return expedienteRepository.findByMascotaId(mascotaId);
    }

    public Optional<ExpedienteMedico> expedienteDeMascota(Long mascotaId) {
        return expedienteRepository.findFirstByMascota_Id(mascotaId);
    }

    public List<ConsultaMedica> obtenerConsultasPorMascota(Long mascotaId) {
        return consultaRepository
                .findByCitaMascotaIdOrderByFechaRegistroDesc(mascotaId);
    }

    public List<Vacuna> obtenerVacunasPorMascota(Long mascotaId) {
        return vacunaRepository
                .findByMascota_IdOrderByFechaAplicacionDesc(mascotaId);
    }

    public List<Mascota> mascotasSinExpediente() {
        return expedienteRepository.mascotasSinExpediente();
    }

    /**
     * Historial clínico: consultas y vacunas de la mascota en una sola
     * línea de tiempo, de la más reciente a la más antigua.
     */
    public List<EventoClinico> historial(Long mascotaId) {
        List<EventoClinico> eventos = new ArrayList<>();

        for (ConsultaMedica c : obtenerConsultasPorMascota(mascotaId)) {
            String detalle = c.getTratamiento() == null
                    ? null : c.getTratamiento();
            eventos.add(new EventoClinico(
                    c.getFechaRegistro(), "CONSULTA",
                    c.getDiagnostico(), detalle, c.getVeterinario()));
        }

        for (Vacuna v : obtenerVacunasPorMascota(mascotaId)) {
            eventos.add(new EventoClinico(
                    v.getFechaAplicacion().atStartOfDay(), "VACUNA",
                    v.getNombre(), v.getObservaciones(), v.getVeterinario()));
        }

        eventos.sort(Comparator.comparing(EventoClinico::fecha).reversed());
        return eventos;
    }

    @Transactional
    public ExpedienteMedico crear(ExpedienteForm form) {
        Mascota mascota = mascotaRepository.findById(form.getMascotaId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "clin.error.mascotaNoExiste"));

        if (expedienteRepository.existsByMascota_Id(mascota.getId())) {
            throw new IllegalArgumentException("clin.error.expedienteExiste");
        }

        ExpedienteMedico expediente = new ExpedienteMedico();
        expediente.setMascota(mascota);
        expediente.setAlergias(Busqueda.limpiar(form.getAlergias()));
        expediente.setHistorialClinico(Busqueda.limpiar(form.getHistorialClinico()));
        return expedienteRepository.save(expediente);
    }

    @Transactional
    public void actualizar(Long id, ExpedienteForm form) {
        ExpedienteMedico expediente = expedienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "clin.error.expedienteNoExiste"));
        expediente.setAlergias(Busqueda.limpiar(form.getAlergias()));
        expediente.setHistorialClinico(Busqueda.limpiar(form.getHistorialClinico()));
        expedienteRepository.save(expediente);
    }

    /**
     * Garantiza que la mascota tenga expediente. Se llama al registrar
     * consultas y vacunas, dentro de la misma transacción.
     */
    @Transactional
    public ExpedienteMedico asegurarExpediente(Mascota mascota) {
        return expedienteRepository.findFirstByMascota_Id(mascota.getId())
                .orElseGet(() -> {
                    ExpedienteMedico nuevo = new ExpedienteMedico();
                    nuevo.setMascota(mascota);
                    return expedienteRepository.save(nuevo);
                });
    }
}
