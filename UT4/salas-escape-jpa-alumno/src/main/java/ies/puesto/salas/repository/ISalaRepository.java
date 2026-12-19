package ies.puesto.salas.repository;

import ies.puesto.salas.model.DatosSala;
import ies.puesto.salas.model.Sala;

import java.util.List;
import java.util.Optional;

/**
 * Operaciones de persistencia del catálogo de salas de escape
 */
public interface ISalaRepository {

    /**
     * Lista todo el catálogo ordenado por ID ascendente
     * @return las salas, o una lista vacía si no hay ninguna
     */
    List<Sala> listar();

    /**
     * Busca una sala por su identificador
     * @param id identificador positivo
     * @return la sala, o vacío si no existe
     */
    Optional<Sala> buscarPorId(long id);

    /**
     * Da de alta una sala nueva
     * @param datos datos ya validados de la sala
     * @return el ID generado por la base de datos
     */
    long crear(DatosSala datos);

    /**
     * Sustituye los seis datos de una sala conservando su ID
     * @param id identificador de la sala
     * @param datos nuevos datos ya validados
     * @return la sala actualizada, o vacío si no existe
     */
    Optional<Sala> actualizar(long id, DatosSala datos);

    /**
     * Borra una sala
     * @param id identificador de la sala
     * @return true si se borró, false si no existía
     */
    boolean eliminar(long id);

    /**
     * Busca un fragmento literal en el nombre
     * @param texto fragmento a buscar
     * @return coincidencias ordenadas por ID, o lista vacía
     */
    List<Sala> buscarPorNombre(String texto);

    /**
     * Busca salas de una temática exacta con duración máxima
     * @param tematica temática exacta
     * @param maxMinutos duración máxima
     * @return salas ordenadas por duración e ID, o lista vacía
     */
    List<Sala> buscarPorTematicaYDuracion(String tematica, int maxMinutos);

    /**
     * Elige la sala más barata que admite al grupo
     * @param jugadores tamaño del grupo
     * @param maxMinutos duración máxima
     * @return la sala elegida, o vacío si ninguna cumple
     */
    Optional<Sala> buscarMasBarataParaGrupo(int jugadores, int maxMinutos);
}
