package ies.puesto.juegos.service;

import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;

import java.util.List;
import java.util.Optional;

/**
 * Operaciones del catálogo de juegos. Recibe datos ya validados y devuelve objetos de dominio
 */
public interface IJuegoService {

    /**
     * Obtiene todos los juegos del catálogo
     * @return lista de juegos ordenada por identificador ascendente; vacía si no hay ninguno
     */
    List<Juego> listar();

    /**
     * Busca un juego por su identificador.
     * @param id identificador del juego
     * @return el juego, o Optional empty si no existe
     */
    Optional<Juego> buscarPorId(long id);

    /**
     * Da de alta un juego nuevo. El identificador lo genera la base de datos
     * @param datos datos del juego a crear
     * @return el juego creado con su identificador asignado
     */
    Juego crear(DatosJuego datos);

    /**
     * Actualiza todos los datos de un juego existente, conservando su identificador
     * @param id identificador del juego a actualizar
     * @param datos nuevos datos del juego
     * @return el juego actualizado, o Optional empty si no existe ninguno con ese id
     */
    Optional<Juego> actualizar(long id, DatosJuego datos);

    /**
     * Elimina un juego.
     * @param id identificador del juego a eliminar
     * @return true si se eliminó; false si no existía ningún juego con ese id
     */
    boolean eliminar(long id);

    /**
     * Busca los juegos cuyo nombre contiene el texto como fragmento literal, en cualquier posición
     * @param texto fragmento a buscar dentro del nombre
     * @return juegos encontrados, ordenados por identificador ascendente; vacía si no hay coincidencias
     */
    List<Juego> buscarPorNombre(String texto);

    /**
     * Busca los juegos de una categoría exacta cuya duración no supera un máximo
     * @param categoria nombre exacto de la categoría
     * @param maxMinutos duración máxima en minutos
     * @return juegos que cumplen ambas condiciones, ordenados por duración e identificador ascendentes;
     *         vacía si no hay ninguno
     */
    List<Juego> buscarPorCategoriaYDuracion(String categoria, int maxMinutos);

    /**
     * Busca el juego más barato que admite a un grupo y no supera una duración máxima.
     * @param jugadores tamaño del grupo
     * @param maxMinutos duración máxima en minutos
     * @return el juego de menor precio o Optional empty si ninguno cumple los filtros
     */
    Optional<Juego> buscarMasBaratoParaGrupo(int jugadores, int maxMinutos);
}
