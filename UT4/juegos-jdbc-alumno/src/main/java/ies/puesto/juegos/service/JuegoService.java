package ies.puesto.juegos.service;

import ies.puesto.juegos.mapper.JuegoDominioMapper;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.ResumenCategoria;
import ies.puesto.juegos.repository.JuegoRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Coordina las operaciones del catálogo
 */
@Service
public class JuegoService implements IJuegoService {

    private final JuegoRepository repositorio;

    public JuegoService(@Qualifier("juegoJdbcRepository") JuegoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public List<Juego> listar() {
        return repositorio.listar();
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        return repositorio.buscarPorId(id);
    }

    @Override
    public Juego crear(DatosJuego datos) {
        return repositorio.crear(JuegoDominioMapper.aNuevoJuego(datos));
    }

    @Override
    public Optional<Juego> actualizar(long id, DatosJuego datos) {
        Juego juego = JuegoDominioMapper.aJuego(id, datos);
        if (repositorio.actualizar(juego)) {
            return Optional.of(juego);
        }
        return Optional.empty();
    }

    @Override
    public boolean eliminar(long id) {
        return repositorio.eliminar(id);
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        return repositorio.buscarPorNombre(texto);
    }

    @Override
    public List<Juego> buscarPorPrecioYDuracion(int desde, int hasta, int maxMinutos) {
        return repositorio.buscarPorPrecioYDuracion(desde, hasta, maxMinutos);
    }

    @Override
    public List<Juego> buscarParaGrupo(int jugadores) {
        return repositorio.buscarParaGrupo(jugadores);
    }

    @Override
    public Optional<Juego> buscarMasCortoDeCategoria(String categoria) {
        return repositorio.buscarMasCortoDeCategoria(categoria);
    }

    @Override
    public List<ResumenCategoria> buscarCategoriasConMinimoDeJuegos(int minimo) {
        return repositorio.buscarCategoriasConMinimoDeJuegos(minimo);
    }
}