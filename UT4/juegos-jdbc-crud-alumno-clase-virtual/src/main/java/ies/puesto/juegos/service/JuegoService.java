package ies.puesto.juegos.service;

import ies.puesto.juegos.mapper.JuegoDominioMapper;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.repository.IJuegoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Coordina las operaciones del catálogo delegando en el repositorio
 */
@Service
public class JuegoService implements IJuegoService {

    private final IJuegoRepository repositorio;

    public JuegoService(IJuegoRepository repositorio) {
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
        long id = repositorio.crear(datos);
        return JuegoDominioMapper.aJuego(id, datos);
    }

    @Override
    public Optional<Juego> actualizar(long id, DatosJuego datos) {
        return repositorio.actualizar(id, datos);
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
    public List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        return repositorio.buscarPorCategoriaYDuracion(categoria, maxMinutos);
    }

    @Override
    public Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos) {
        return repositorio.buscarMasBaratoParaGrupo(jugadores, maxMinutos);
    }
}
