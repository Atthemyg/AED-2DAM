package ies.puesto.salas.repository;

import ies.puesto.salas.entity.SalaEntity;
import ies.puesto.salas.mapper.SalaEntityMapper;
import ies.puesto.salas.model.DatosSala;
import ies.puesto.salas.model.Sala;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public class SalaJpaRepository implements ISalaRepository {

    private final SalaSpringDataRepository jpa;

    public SalaJpaRepository(SalaSpringDataRepository jpaRepository) {
        this.jpa = jpaRepository;
    }

    @Override
    public List<Sala> listar() {
        return jpa.findAll().stream().map(SalaEntityMapper::toDomain).toList();
    }

    @Override
    public Optional<Sala> buscarPorId(long id) {
        return jpa.findById(id).map(SalaEntityMapper::toDomain);
    }

    @Transactional
    @Override
    public long crear(DatosSala datos) {
        return jpa.save(SalaEntityMapper.toEntity(datos)).getId();
    }

    @Transactional
    @Override
    public Optional<Sala> actualizar(long id, DatosSala datos) {
        Optional<SalaEntity> entity = jpa.findById(id);
        if (entity.isEmpty()) {
            return Optional.empty();
        }
        SalaEntity salaEntity = entity.get();
        SalaEntityMapper.actualizarEntidad(salaEntity, datos);
        return Optional.of(SalaEntityMapper.toDomain(salaEntity));
    }

    @Transactional
    @Override
    public boolean eliminar(long id) {
        return jpa.eliminarPorId(id) == 1;
    }

    @Override
    public List<Sala> buscarPorNombre(String texto) {
        return jpa.buscarPorNombreLiteral(texto).stream().map(SalaEntityMapper::toDomain).toList();
    }

    @Override
    public List<Sala> buscarPorTematicaYDuracion(String tematica, int maxMinutos) {
        return jpa.buscarPorTematicaYDuracion(tematica, maxMinutos).stream()
                .map(SalaEntityMapper::toDomain).toList();
    }

    @Override
    public Optional<Sala> buscarMasBarataParaGrupo(int jugadores, int maxMinutos) {
        return jpa.buscarCandidatosParaGrupo(jugadores, maxMinutos, PageRequest.of(0, 1)).stream()
                .map(SalaEntityMapper::toDomain).findFirst();
    }
}
