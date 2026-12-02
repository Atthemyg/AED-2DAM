package ies.puesto.juegos.repository;

import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.model.NuevoJuego;
import ies.puesto.juegos.model.ResumenCategoria;
import java.util.List;
import java.util.Optional;


/**
 * Acceso a los datos de los juegos. Es la capa que habla con la base de datos y
 * devuelve objetos de dominio
 */
public interface JuegoRepository {

    /**
     * Obtiene todos los juegos de la tabla.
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
     * Inserta un juego nuevo. El identificador lo genera la base de datos.
     * @param juego datos del juego a insertar, todavía sin identificador
     * @return el juego insertado, con su identificador asignado
     */
    Juego crear(NuevoJuego juego);

    /**
     * Actualiza todos los datos de un juego existente
     * @param juego juego con los nuevos datos; su identificador indica qué fila se modifica
     * @return true si se actualizó; false si no existe ninguno con ese id
     */
    boolean actualizar(Juego juego);

    /**
     * Elimina un juego.
     * @param id identificador del juego a eliminar
     * @return true si se eliminó; false si no existía
     */
    boolean eliminar(long id);

    /**
     * Busca juegos cuyo nombre contiene el texto indicado en cualquier posición
     * @param texto texto a buscar dentro del nombre
     * @return juegos encontrados, ordenados por nombre e id ascendentes; vacía si no hay coincidencias
     */
    List<Juego> buscarPorNombre(String texto);

    /**
     * Busca juegos dentro de un intervalo de precio y con una duración máxima
     * @param desde precio mínimo en céntimos
     * @param hasta precio máximo en céntimos
     * @param maxMinutos duración máxima en minutos
     * @return juegos que cumplen ambas condiciones, ordenados por precio e id ascendentes; vacía si no hay ninguno
     */
    List<Juego> buscarPorPrecioYDuracion(int desde, int hasta, int maxMinutos);

    /**
     * Busca los juegos que admiten un tamaño de grupo concreto, es decir, aquellos donde
     * el número de jugadores está entre su mínimo y su máximo
     * @param jugadores número de jugadores del grupo
     * @return juegos compatibles, ordenados por duración e id ascendentes; vacía si no hay ninguno
     */
    List<Juego> buscarParaGrupo(int jugadores);

    /**
     * Busca el juego de menor duración dentro de una categoría
     * @param categoria nombre exacto de la categoría
     * @return el juego más corto (el de menor id si hay empate), o Optional empty si la categoría no tiene juegos
     */
    Optional<Juego> buscarMasCortoDeCategoria(String categoria);

    /**
     * Cuenta los juegos de cada categoría y devuelve solo las que alcanzan un mínimo
     * @param minimo número mínimo de juegos que debe tener una categoría para aparecer
     * @return resúmenes (categoría y total), ordenados por total descendente y categoría ascendente; vacía si ninguna categoría alcanza el mínimo
     */
    List<ResumenCategoria> buscarCategoriasConMinimoDeJuegos(int minimo);
}