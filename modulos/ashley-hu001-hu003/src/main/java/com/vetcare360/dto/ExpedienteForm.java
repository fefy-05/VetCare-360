package com.vetcare360.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ExpedienteForm {

    @NotNull(message = "{clin.val.mascota}")
    private Long mascotaId;

    @Size(max = 500, message = "{clin.val.max500}")
    private String alergias;

    @Size(max = 2000, message = "{clin.val.max2000}")
    private String historialClinico;

    public Long getMascotaId() {
        return mascotaId;
    }

    public void setMascotaId(Long mascotaId) {
        this.mascotaId = mascotaId;
    }

    public String getAlergias() {
        return alergias;
    }

    public void setAlergias(String alergias) {
        this.alergias = alergias;
    }

    public String getHistorialClinico() {
        return historialClinico;
    }

    public void setHistorialClinico(String historialClinico) {
        this.historialClinico = historialClinico;
    }
}
