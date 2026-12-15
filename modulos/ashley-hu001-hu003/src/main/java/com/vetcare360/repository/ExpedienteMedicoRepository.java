package com.vetcare360.repository;

import com.vetcare360.domain.ExpedienteMedico;
import com.vetcare360.domain.Mascota;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExpedienteMedicoRepository
        extends JpaRepository<ExpedienteMedico, Long> {

    @EntityGraph(attributePaths = {"mascota", "mascota.propietario"})
    List<ExpedienteMedico> findByMascotaId(Long mascotaId);

    Optional<ExpedienteMedico> findFirstByMascota_Id(Long mascotaId);

    boolean existsByMascota_Id(Long mascotaId);

    // Búsqueda JPQL por nombre de mascota, propietario o identificación del propietario.
    @Query("""
            select e from ExpedienteMedico e
            join fetch e.mascota m
            join fetch m.propietario p
            where :texto is null
               or lower(m.nombre) like :texto
               or lower(p.nombre) like :texto
               or lower(p.apellidos) like :texto
               or lower(p.identificacion) like :texto
            order by m.nombre
            """)
    List<ExpedienteMedico> buscar(@Param("texto") String texto);

    @Query("""
            select e from ExpedienteMedico e
            join fetch e.mascota m
            join fetch m.propietario
            where e.id = :id
            """)
    Optional<ExpedienteMedico> findDetalleById(@Param("id") Long id);

    // Mascotas que todavía no tienen expediente (para el formulario de creación).
    @Query("""
            select m from Mascota m
            join fetch m.propietario
            where not exists (select 1 from ExpedienteMedico e where e.mascota = m)
            order by m.nombre
            """)
    List<Mascota> mascotasSinExpediente();
}
