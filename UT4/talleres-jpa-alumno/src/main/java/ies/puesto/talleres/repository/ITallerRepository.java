package ies.puesto.talleres.repository;

import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;

import java.util.List;
import java.util.Optional;

/**
 * Operaciones de persistencia del catálogo de talleres.
 */
public interface ITallerRepository {
    /**
     * Lista todo el catálogo ordenado por ID ascendente
     * @return los talleres, o una lista vacía si no hay ninguno
     */
    List<Taller> listar();

    /**
     * Busca un taller por su identificador
     * @param id identificador positivo
     * @return el taller, o vacío si no existe
     */
    Optional<Taller> buscarPorId(long id);

    /**
     * Da de alta un taller nuevo.
     * @param datos datos ya validados del taller
     * @return el ID generado por la base de datos
     */
    long crear(DatosTaller datos);

    /**
     * Sustituye los seis datos de un taller conservando su ID.
     * @param id identificador del taller
     * @param datos nuevos datos ya validados
     * @return el taller actualizado, o vacío si no existe
     */
    Optional<Taller> actualizar(long id, DatosTaller datos);

    /**
     * Borra un taller.
     * @param id identificador del taller
     * @return true si se borró, false si no existía
     */
    boolean eliminar(long id);

    /**
     * Busca un fragmento literal en el nombre
     * @param texto fragmento a buscar
     * @return coincidencias ordenadas por ID, o lista vacía
     */
    List<Taller> buscarPorNombre(String texto);

    /**
     * Busca talleres de una categoría exacta con duración máxima
     * @param categoria categoría exacta
     * @param maxMinutos duración máxima incluida
     * @return talleres ordenados por duración e ID, o lista vacía
     */
    List<Taller> buscarPorCategoriaYDuracion(String categoria, int maxMinutos);

    /**
     * Elige el taller más barato que admite al grupo
     * @param participantes tamaño del grupo
     * @param maxMinutos duración máxima incluida
     * @return el taller elegido, o vacío si ninguno cumple
     */
    Optional<Taller> buscarMasBaratoParaGrupo(int participantes, int maxMinutos);
}
