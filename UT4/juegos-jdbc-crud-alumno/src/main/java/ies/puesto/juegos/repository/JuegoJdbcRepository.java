package ies.puesto.juegos.repository;

import ies.puesto.juegos.mapper.JuegoDominioMapper;
import ies.puesto.juegos.mapper.JuegoEntityMapper;
import ies.puesto.juegos.mapper.JuegoRowMapper;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a la tabla juegos con JdbcTemplate
 */
@Repository
public class JuegoJdbcRepository implements IJuegoRepository {

    private final JdbcTemplate jdbc;
    private final JuegoRowMapper juegoRowMapper;

    public JuegoJdbcRepository(JdbcTemplate jdbc, JuegoRowMapper juegoRowMapper) {
        this.jdbc = jdbc;
        this.juegoRowMapper = juegoRowMapper;
    }

    @Override
    public List<Juego> listar() {
        String sql = """
                SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos
                FROM juegos
                ORDER BY id ASC""";
        return jdbc.query(sql, juegoRowMapper).stream()
                .map(JuegoEntityMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Juego> buscarPorId(long id) {
        String sql = """
                SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos
                FROM juegos
                WHERE id = ?""";
        return jdbc.query(sql, juegoRowMapper, id).stream()
                .findFirst()
                .map(JuegoEntityMapper::toDomain);
    }

    @Override
    public long crear(DatosJuego datos) {
        String sql = """
                INSERT INTO juegos (nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos)
                VALUES (?, ?, ?, ?, ?, ?)""";
        KeyHolder claves = new GeneratedKeyHolder();
        jdbc.update(conexion -> {
            PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, datos.nombreSolicitado());
            ps.setString(2, datos.categoriaSolicitada());
            ps.setInt(3, datos.precioSolicitado());
            ps.setInt(4, datos.minJugadoresSolicitado());
            ps.setInt(5, datos.maxJugadoresSolicitado());
            ps.setInt(6, datos.duracionSolicitada());
            return ps;
        }, claves);
        return claves.getKey().longValue();
    }

    @Override
    public Optional<Juego> actualizar(long id, DatosJuego datos) {
        String sql = """
                UPDATE juegos
                SET nombre = ?, categoria = ?, precio_centimos = ?, min_jugadores = ?,
                    max_jugadores = ?, duracion_minutos = ?
                WHERE id = ?""";
        int filas = jdbc.update(sql,
                datos.nombreSolicitado(), datos.categoriaSolicitada(), datos.precioSolicitado(),
                datos.minJugadoresSolicitado(), datos.maxJugadoresSolicitado(), datos.duracionSolicitada(),
                id);
        if (filas == 0) {
            return Optional.empty();
        }
        return Optional.of(JuegoDominioMapper.aJuego(id, datos));
    }

    @Override
    public boolean eliminar(long id) {
        return jdbc.update("DELETE FROM juegos WHERE id = ?", id) == 1;
    }

    @Override
    public List<Juego> buscarPorNombre(String texto) {
        String sql = """
                SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos
                FROM juegos
                WHERE nombre LIKE '%' || ? || '%'
                ORDER BY id ASC""";
        return jdbc.query(sql, juegoRowMapper, texto).stream()
                .map(JuegoEntityMapper::toDomain)
                .toList();
    }

    @Override
    public List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos) {
        String sql = """
                SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos
                FROM juegos
                WHERE categoria = ? AND duracion_minutos <= ?
                ORDER BY duracion_minutos ASC, id ASC""";
        return jdbc.query(sql, juegoRowMapper, categoria, maxMinutos).stream()
                .map(JuegoEntityMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos) {
        String sql = """
                SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos
                FROM juegos
                WHERE min_jugadores <= ? AND max_jugadores >= ? AND duracion_minutos <= ?
                ORDER BY precio_centimos ASC, id ASC
                LIMIT 1""";
        return jdbc.query(sql, juegoRowMapper, jugadores, jugadores, maxMinutos).stream()
                .findFirst()
                .map(JuegoEntityMapper::toDomain);
    }
}
