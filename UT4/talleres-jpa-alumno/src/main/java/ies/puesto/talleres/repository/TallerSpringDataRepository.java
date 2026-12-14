package ies.puesto.talleres.repository;

import ies.puesto.talleres.entity.TallerEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Consultas del catálogo de talleres
 */
public interface TallerSpringDataRepository extends JpaRepository<TallerEntity, Long> {

    @Query("SELECT t FROM TallerEntity t WHERE locate(lower(:texto), lower(t.nombre)) > 0 ORDER BY t.id ASC")
    List<TallerEntity> buscarPorNombreLiteral(@Param("texto") String texto);

    @Query("SELECT t FROM TallerEntity t WHERE lower(t.categoria) = lower(:categoria) "
            + "AND t.duracionMinutos <= :maxMinutos "
            + "ORDER BY t.duracionMinutos ASC, t.id ASC")
    List<TallerEntity> buscarPorCategoriaYDuracion(@Param("categoria") String categoria,
                                                   @Param("maxMinutos") int maxMinutos);

    @Query("SELECT t FROM TallerEntity t WHERE t.minParticipantes <= :participantes "
            + "AND t.maxParticipantes >= :participantes AND t.duracionMinutos <= :maxMinutos "
            + "ORDER BY t.precioCentimos ASC, t.id ASC")
    List<TallerEntity> buscarCandidatosParaGrupo(@Param("participantes") int participantes,
                                                 @Param("maxMinutos") int maxMinutos,
                                                 Pageable pagina);

    @Modifying
    @Query("DELETE FROM TallerEntity t WHERE t.id = :id")
    int eliminarPorId(@Param("id") long id);
}
