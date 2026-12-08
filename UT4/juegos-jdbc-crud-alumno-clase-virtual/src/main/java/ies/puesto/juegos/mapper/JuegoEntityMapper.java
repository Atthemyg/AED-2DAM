package ies.puesto.juegos.mapper;

import ies.puesto.juegos.entity.JuegoEntity;
import ies.puesto.juegos.model.Juego;

/**
 * Convierte la entidad de persistencia en el objeto de dominio
 */
public final class JuegoEntityMapper {
    private JuegoEntityMapper() {
    }

    public static Juego toDomain(JuegoEntity entity) {
        return new Juego(
                entity.getIdFila(),
                entity.getNombreFila(),
                entity.getCategoriaFila(),
                entity.getPrecioFila(),
                entity.getMinJugadoresFila(),
                entity.getMaxJugadoresFila(),
                entity.getDuracionFila()
        );
    }
}
