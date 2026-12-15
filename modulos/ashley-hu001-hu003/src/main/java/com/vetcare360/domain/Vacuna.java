package com.vetcare360.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Vacuna aplicada a una mascota. Forma parte del historial clínico
 * que se consulta desde el expediente médico.
 */
@Entity
@Table(name = "vacunas")
public class Vacuna {

    /** Días antes de la próxima dosis en que la vacuna se considera "próxima". */
    public static final int DIAS_AVISO = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false)
    private LocalDate fechaAplicacion;

    private LocalDate proximaDosis;

    @Column(length = 50)
    private String lote;

    @Column(length = 100)
    private String veterinario;

    @Column(length = 500)
    private String observaciones;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mascota_id", nullable = false)
    private Mascota mascota;

    public Vacuna() {
    }

    @PrePersist
    void alCrear() {
        fechaRegistro = LocalDateTime.now();
    }

    /**
     * Estado calculado de la vacuna:
     * COMPLETA (sin refuerzo), VIGENTE, PROXIMA (vence en 30 días o menos) o VENCIDA.
     */
    @Transient
    public String getEstado() {
        if (proximaDosis == null) {
            return "COMPLETA";
        }
        LocalDate hoy = LocalDate.now();
        if (proximaDosis.isBefore(hoy)) {
            return "VENCIDA";
        }
        if (!proximaDosis.isAfter(hoy.plusDays(DIAS_AVISO))) {
            return "PROXIMA";
        }
        return "VIGENTE";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public LocalDate getFechaAplicacion() {
        return fechaAplicacion;
    }

    public void setFechaAplicacion(LocalDate fechaAplicacion) {
        this.fechaAplicacion = fechaAplicacion;
    }

    public LocalDate getProximaDosis() {
        return proximaDosis;
    }

    public void setProximaDosis(LocalDate proximaDosis) {
        this.proximaDosis = proximaDosis;
    }

    public String getLote() {
        return lote;
    }

    public void setLote(String lote) {
        this.lote = lote;
    }

    public String getVeterinario() {
        return veterinario;
    }

    public void setVeterinario(String veterinario) {
        this.veterinario = veterinario;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public Mascota getMascota() {
        return mascota;
    }

    public void setMascota(Mascota mascota) {
        this.mascota = mascota;
    }
}
