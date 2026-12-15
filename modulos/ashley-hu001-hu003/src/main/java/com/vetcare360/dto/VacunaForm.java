package com.vetcare360.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class VacunaForm {

    @NotNull(message = "{clin.val.mascota}")
    private Long mascotaId;

    @NotBlank(message = "{clin.val.vacunaNombre}")
    @Size(max = 100, message = "{clin.val.max100}")
    private String nombre;

    @NotNull(message = "{clin.val.fechaAplicacion}")
    @PastOrPresent(message = "{clin.val.fechaFutura}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaAplicacion;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate proximaDosis;

    @Size(max = 50, message = "{clin.val.max50}")
    private String lote;

    @Size(max = 500, message = "{clin.val.max500}")
    private String observaciones;

    public Long getMascotaId() {
        return mascotaId;
    }

    public void setMascotaId(Long mascotaId) {
        this.mascotaId = mascotaId;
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

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
