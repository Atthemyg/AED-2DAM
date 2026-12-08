package ies.puesto.juegos.repository;

import ies.puesto.juegos.entity.JuegoEntityOrm;
import ies.puesto.juegos.model.DatosJuego;
import ies.puesto.juegos.model.Juego;

import java.util.List;
import java.util.Optional;

public interface IJuegoJpaSpringRepository extends JuegoJpaRepository<JuegoEntityOrm, Long> {


}
