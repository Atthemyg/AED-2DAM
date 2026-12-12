package ies.puesto.talleres.repository;

import ies.puesto.talleres.entity.TallerEntity;
import ies.puesto.talleres.mapper.TallerEntityMapper;
import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public class TallerJpaRepository implements ITallerRepository {

    private final TallerSpringDataRepository jpa;

    public TallerJpaRepository(TallerSpringDataRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Taller> listar() {
        List<TallerEntity> listEntitys = jpa.findAll(Sort.by("id"));
        List<Taller> listTalleres = new ArrayList<>();
        for (TallerEntity entity : listEntitys) {
            Taller taller = TallerEntityMapper.toDomain(entity);
            listTalleres.add(taller);
        }
        return listTalleres;
    }

    @Override
    public Optional<Taller> buscarPorId(long id) {
        Optional<TallerEntity> entity = jpa.findById(id);
        if (entity.isEmpty()) {
            return Optional.empty();
        }
        Taller taller = TallerEntityMapper.toDomain(entity.get());
        return Optional.of(taller);
    }

    @Transactional
    @Override
    public long crear(DatosTaller datos) {
        TallerEntity entity = TallerEntityMapper.toEntity(datos);
        entity = jpa.save(entity);
        return entity.getId();
    }

    @Transactional
    @Override
    public Optional<Taller> actualizar(long id, DatosTaller datos) {
        Optional<TallerEntity> entity = jpa.findById(id);
        if (entity.isEmpty()) {
            return Optional.empty();
        }
        TallerEntity tallerEntity = entity.get();
        TallerEntityMapper.actualizarEntidad(tallerEntity, datos);
        Taller taller = TallerEntityMapper.toDomain(tallerEntity);
        return Optional.of(taller);
    }

    @Transactional
    @Override
    public boolean eliminar(long id) {
        return jpa.eliminarPorId(id) == 1;
    }

    @Override
    public List<Taller> buscarPorNombre(String texto) {
        List<TallerEntity> tallerEntitys = jpa.buscarPorNombreLiteral(texto);
        return tallerEntitys.stream().map(TallerEntityMapper::toDomain).toList();
    }

    @Override
    public List<Taller> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        List<TallerEntity> tallerEntitys = jpa.buscarPorCategoriaYDuracion(categoria, maxMinutos);
        return tallerEntitys.stream().map(TallerEntityMapper::toDomain).toList();
    }

    @Override
    public Optional<Taller> buscarMasBaratoParaGrupo(int participantes, int maxMinutos) {
        List<TallerEntity> tallerEntitys =
                jpa.buscarCandidatosParaGrupo(participantes, maxMinutos, PageRequest.of(0, 1));
        return tallerEntitys.stream().map(TallerEntityMapper::toDomain).findFirst();
    }
}