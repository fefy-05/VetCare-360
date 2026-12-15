package com.vetcare360.repository;

import com.vetcare360.domain.Vacuna;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VacunaRepository extends JpaRepository<Vacuna, Long> {

    List<Vacuna> findByMascota_IdOrderByFechaAplicacionDesc(Long mascotaId);

    // Filtro JPQL por mascota y por texto (vacuna, mascota o propietario).
    @Query("""
            select v from Vacuna v
            join fetch v.mascota m
            join fetch m.propietario p
            where (:mascotaId is null or m.id = :mascotaId)
              and (:texto is null
                   or lower(v.nombre) like :texto
                   or lower(m.nombre) like :texto
                   or lower(p.nombre) like :texto
                   or lower(p.apellidos) like :texto)
            order by v.fechaAplicacion desc
            """)
    List<Vacuna> filtrar(@Param("mascotaId") Long mascotaId,
                         @Param("texto") String texto);

    @Query("""
            select v from Vacuna v
            join fetch v.mascota m
            join fetch m.propietario
            where v.id = :id
            """)
    Optional<Vacuna> findDetalleById(@Param("id") Long id);
}
