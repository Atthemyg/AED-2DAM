package ies.puesto.juegos.repository;

import ies.puesto.juegos.entity.JuegoEntityOrm;
import ies.puesto.juegos.mapper.JuegoEntityOrmMapper;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository("juegoJpaRepository")
@Transactional(readOnly = true)
public class JuegoJpaRepository implements IJuegoRepository {

    //@Autowired
    private final IJuegoJpaSpringRepository jpa;

    public JuegoJpaRepository(IJuegoJpaSpringRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Juego> listar() {
        List<JuegoEntityOrm> listEntitys = jpa.findAll();
        List<Juego> listJuegos = new ArrayList<>();
        for (JuegoEntityOrm entity : listEntitys) {
            Juego juego = JuegoEntityOrmMapper.toDomain(entity);
            listJuegos.add(juego);
        }
        return listJuegos;
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        Optional<JuegoEntityOrm> entity = jpa.findById(id);
        if (entity.isEmpty()) {
            return Optional.empty();
        }
        JuegoEntityOrm entityOrm = entity.get();
        Juego juego = JuegoEntityOrmMapper.toDomain(entityOrm);
        return Optional.of(juego);
    }

    @Transactional(readOnly = false)
    @Override
    public long crear(DatosJuego datos) {
        JuegoEntityOrm entity = JuegoEntityOrmMapper.toEntity(datos);
        entity = jpa.saveAndFlush(entity);
        return entity.getIdFila();
    }

    @Transactional()
    @Override
    public Optional<Juego> actualizar(long id, DatosJuego datos) {
        if (buscarPorId(id).equals(Optional.empty())) {
            return Optional.empty();
        }
        JuegoEntityOrm entity = JuegoEntityOrmMapper.toEntity(datos);
        entity.setIdFila(id);
        jpa.saveAndFlush(entity);
        Juego juego = JuegoEntityOrmMapper.toDomain(entity);
        return Optional.of(juego);
    }

    @Transactional()
    @Override
    public boolean eliminar(long id) {
        JuegoEntityOrm juegoEntityOrm = new JuegoEntityOrm(id);
        if (buscarPorId(id).equals(Optional.empty())) {
            return false;
        }
        /*if (!jpa.existsById(id)) {
            return false;
        }*/
        jpa.deleteById(id);
        return true;
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        List<JuegoEntityOrm> juegoEntityOrms =  jpa.findByNombre(texto);
        return juegoEntityOrms.stream().map(JuegoEntityOrmMapper::toDomain).toList();
    }

    @Override
    public List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        return List.of();
    }

    @Override
    public Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos) {
        return Optional.empty();
    }

    /*private final IJuegoJpaSpringRepository jpaSpring;

    public JuegoJpaRepository(IJuegoJpaSpringRepository jpaSpring) {
        this.jpaSpring = jpaSpring;
    }

    @Override
    public List<Juego> listar() {
        List<JuegoEntityOrm> listEntityOrm = jpaSpring.findAll();
        return listEntityOrm.stream().map(JuegoEntityOrmMapper::toDomain).toList();
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public long crear(DatosJuego datos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Optional<Juego> actualizar(long id, DatosJuego datos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public boolean eliminar(long id) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        List<JuegoEntityOrm> listEntityOrm = jpaSpring.findByNombreFila(texto);
        return listEntityOrm.stream().map(JuegoEntityOrmMapper::toDomain).toList();
    }

    @Override
    public List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    @Override
    public Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }*/
}
