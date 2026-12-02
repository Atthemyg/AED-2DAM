package ies.puesto.juegos.repository;

import ies.puesto.juegos.mapper.JuegoEntityMapper;
import ies.puesto.juegos.mapper.JuegoRowMapper;
import ies.puesto.juegos.mapper.ResumenCategoriaRowMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.NuevoJuego;
import ies.puesto.juegos.model.ResumenCategoria;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a la tabla juegos
 */
@Repository
public class JuegoJdbcRepository implements JuegoRepository {

    private final JdbcTemplate jdbc;
    private final JuegoRowMapper juegoRowMapper;
    private final ResumenCategoriaRowMapper resumenRowMapper;

    public JuegoJdbcRepository(JdbcTemplate jdbc,
                               JuegoRowMapper juegoRowMapper,
                               ResumenCategoriaRowMapper resumenRowMapper) {
        this.jdbc = jdbc;
        this.juegoRowMapper = juegoRowMapper;
        this.resumenRowMapper = resumenRowMapper;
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
    public Juego crear(NuevoJuego juego) {
        String sql = """
                INSERT INTO juegos (nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos)
                VALUES (?, ?, ?, ?, ?, ?)""";
        KeyHolder claves = new GeneratedKeyHolder();
        jdbc.update(conexion -> {
            PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, juego.titulo());
            ps.setString(2, juego.genero());
            ps.setInt(3, juego.costeEnCentimos());
            ps.setInt(4, juego.jugadoresMinimos());
            ps.setInt(5, juego.jugadoresMaximos());
            ps.setInt(6, juego.minutosDePartida());
            return ps;
        }, claves);
        long id = claves.getKey().longValue();
        return new Juego(id, juego.titulo(), juego.genero(), juego.costeEnCentimos(),
                juego.jugadoresMinimos(), juego.jugadoresMaximos(), juego.minutosDePartida());
    }

    @Override
    public boolean actualizar(Juego juego) {
        String sql = """
                UPDATE juegos
                SET nombre = ?, categoria = ?, precio_centimos = ?, min_jugadores = ?,
                    max_jugadores = ?, duracion_minutos = ?
                WHERE id = ?""";
        return jdbc.update(sql,
                juego.getTitulo(), juego.getGenero(), juego.getCosteEnCentimos(),
                juego.getJugadoresMinimos(), juego.getJugadoresMaximos(), juego.getMinutosDePartida(),
                juego.getIdentificador()) == 1;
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
                ORDER BY nombre ASC, id ASC""";
        return jdbc.query(sql, juegoRowMapper, texto).stream()
                .map(JuegoEntityMapper::toDomain)
                .toList();
        //return jdbc.query(sql, juegoRowMapper, "%" + texto + "%").stream()
        //            .map(JuegoEntityMapper::toDomain)
        //            .toList();
    }

    @Override
    public List<Juego> buscarPorPrecioYDuracion(int desde, int hasta, int maxMinutos) {
        String sql = """
                SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos
                FROM juegos
                WHERE precio_centimos BETWEEN ? AND ? AND duracion_minutos <= ?
                ORDER BY precio_centimos ASC, id ASC""";
        return jdbc.query(sql, juegoRowMapper, desde, hasta, maxMinutos).stream()
                .map(JuegoEntityMapper::toDomain)
                .toList();
    }

    @Override
    public List<Juego> buscarParaGrupo(int jugadores) {
        String sql = """
                SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos
                FROM juegos
                WHERE min_jugadores <= ? AND max_jugadores >= ?
                ORDER BY duracion_minutos ASC, id ASC""";
        return jdbc.query(sql, juegoRowMapper, jugadores, jugadores).stream()
                .map(JuegoEntityMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Juego> buscarMasCortoDeCategoria(String categoria) {
        String sql = """
                SELECT id, nombre, categoria, precio_centimos, min_jugadores, max_jugadores, duracion_minutos
                FROM juegos
                WHERE categoria = ?
                ORDER BY duracion_minutos ASC, id ASC
                LIMIT 1""";
        return jdbc.query(sql, juegoRowMapper, categoria).stream()
                .findFirst()
                .map(JuegoEntityMapper::toDomain);
    }

    @Override
    public List<ResumenCategoria> buscarCategoriasConMinimoDeJuegos(int minimo) {
        String sql = """
                SELECT categoria, COUNT(*) AS total_juegos
                FROM juegos
                GROUP BY categoria
                HAVING COUNT(*) >= ?
                ORDER BY total_juegos DESC, categoria ASC""";
        return jdbc.query(sql, resumenRowMapper, minimo);
    }
}