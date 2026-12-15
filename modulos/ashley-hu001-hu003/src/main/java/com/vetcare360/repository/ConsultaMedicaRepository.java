package com.vetcare360.repository;

import com.vetcare360.domain.Cita;
import com.vetcare360.domain.ConsultaMedica;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConsultaMedicaRepository
        extends JpaRepository<ConsultaMedica, Long> {

    @EntityGraph(attributePaths = {"cita"})
    List<ConsultaMedica> findByCitaMascotaIdOrderByFechaRegistroDesc(Long mascotaId);

    boolean existsByCita_Id(Long citaId);

    // Filtro JPQL: mascota, rango de fechas y texto en diagnóstico, tratamiento o nombre de la mascota.
    @Query("""
            select c from ConsultaMedica c
            join fetch c.cita ci
            join fetch ci.mascota m
            join fetch m.propietario p
            where (:mascotaId is null or m.id = :mascotaId)
              and (:desde is null or c.fechaRegistro >= :desde)
              and (:hasta is null or c.fechaRegistro < :hasta)
              and (:texto is null
                   or lower(c.diagnostico) like :texto
                   or lower(c.tratamiento) like :texto
                   or lower(m.nombre) like :texto)
            order by c.fechaRegistro desc
            """)
    List<ConsultaMedica> filtrar(@Param("mascotaId") Long mascotaId,
                                 @Param("desde") LocalDateTime desde,
                                 @Param("hasta") LocalDateTime hasta,
                                 @Param("texto") String texto);

    @Query("""
            select c from ConsultaMedica c
            join fetch c.cita ci
            join fetch ci.mascota m
            join fetch m.propietario
            where c.id = :id
            """)
    Optional<ConsultaMedica> findDetalleById(@Param("id") Long id);

    // Citas que todavía pueden atenderse: no canceladas y sin consulta registrada.
    @Query("""
            select ci from Cita ci
            join fetch ci.mascota m
            join fetch m.propietario
            where ci.estado <> 'Cancelada'
              and not exists (select 1 from ConsultaMedica c where c.cita = ci)
            order by ci.fecha desc, ci.hora desc
            """)
    List<Cita> citasDisponibles();
}
