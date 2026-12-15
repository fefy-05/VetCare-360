package com.vetcare360.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ConsultaForm {

    @NotNull(message = "{clin.val.cita}")
    private Long citaId;

    @NotBlank(message = "{clin.val.diagnostico}")
    @Size(max = 1000, message = "{clin.val.max1000}")
    private String diagnostico;

    @NotBlank(message = "{clin.val.tratamiento}")
    @Size(max = 2000, message = "{clin.val.max2000}")
    private String tratamiento;

    @Size(max = 2000, message = "{clin.val.max2000}")
    private String observaciones;

    public Long getCitaId() {
        return citaId;
    }

    public void setCitaId(Long citaId) {
        this.citaId = citaId;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public String getTratamiento() {
        return tratamiento;
    }

    public void setTratamiento(String tratamiento) {
        this.tratamiento = tratamiento;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
