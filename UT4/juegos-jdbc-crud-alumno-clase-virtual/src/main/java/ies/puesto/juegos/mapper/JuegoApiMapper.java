package ies.puesto.juegos.mapper;

import ies.puesto.juegos.api.JuegoRequest;
import ies.puesto.juegos.api.JuegoResponse;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;

/**
 * Convierte entre los tipos de la API (JSON) y los del servicio
 */
public final class JuegoApiMapper {
    private JuegoApiMapper() {
    }

    public static DatosJuego toDomain(JuegoRequest request) {
        return new DatosJuego(
                request.nombre(),
                request.categoria(),
                request.precioCentimos(),
                request.minJugadores(),
                request.maxJugadores(),
                request.duracionMinutos()
        );
    }

    public static JuegoResponse toApi(Juego juego) {
        return new JuegoResponse(
                juego.getIdentificador(),
                juego.getTitulo(),
                juego.getGenero(),
                juego.getCosteEnCentimos(),
                juego.getJugadoresMinimos(),
                juego.getJugadoresMaximos(),
                juego.getMinutosDePartida()
        );
    }
}
