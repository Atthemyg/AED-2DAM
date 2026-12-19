package ies.puesto.salas.controller;

import ies.puesto.salas.api.SalaRequest;
import ies.puesto.salas.api.SalaResponse;
import ies.puesto.salas.mapper.SalaApiMapper;
import ies.puesto.salas.model.Sala;
import ies.puesto.salas.service.ISalaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/salas")
public class SalaJpaController {

    private final ISalaService salaService;

    public SalaJpaController(ISalaService salaService) {
        this.salaService = salaService;
    }

    @GetMapping
    @Operation(summary = "Listar las salas del catálogo")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Salas ordenadas por ID, o lista vacía")
    })
    public List<SalaResponse> listar() {
        return salaService.listar().stream().map(SalaApiMapper::toApi).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar una sala por identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sala encontrada"),
            @ApiResponse(responseCode = "400", description = "Identificador no positivo"),
            @ApiResponse(responseCode = "404", description = "La sala no existe")
    })
    public ResponseEntity<SalaResponse> buscarPorId(
            @Parameter(description = "Identificador positivo de la sala") @PathVariable("id") long id) {
        if (id <= 0) {
            return ResponseEntity.badRequest().build();
        }
        return salaService.buscarPorId(id)
                .map(sala -> ResponseEntity.ok(SalaApiMapper.toApi(sala)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear una sala")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Sala creada con su ID generado"),
            @ApiResponse(responseCode = "400", description = "Cuerpo inválido o minJugadores mayor que maxJugadores")
    })
    public ResponseEntity<SalaResponse> crear(@Valid @RequestBody SalaRequest request) {
        if (request.minJugadores() > request.maxJugadores()) {
            return ResponseEntity.badRequest().build();
        }
        Sala sala = salaService.crear(SalaApiMapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(SalaApiMapper.toApi(sala));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una sala")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sala actualizada conservando su ID"),
            @ApiResponse(responseCode = "400", description = "Identificador no positivo o cuerpo inválido"),
            @ApiResponse(responseCode = "404", description = "La sala no existe")
    })
    public ResponseEntity<SalaResponse> actualizar(
            @Parameter(description = "Identificador positivo de la sala") @PathVariable("id") long id,
            @Valid @RequestBody SalaRequest request) {
        if (id <= 0 || request.minJugadores() > request.maxJugadores()) {
            return ResponseEntity.badRequest().build();
        }
        return salaService.actualizar(id, SalaApiMapper.toDomain(request))
                .map(sala -> ResponseEntity.ok(SalaApiMapper.toApi(sala)))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Borrar una sala")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Sala borrada, sin cuerpo"),
            @ApiResponse(responseCode = "400", description = "Identificador no positivo"),
            @ApiResponse(responseCode = "404", description = "La sala no existe")
    })
    public ResponseEntity<SalaResponse> eliminar(
            @Parameter(description = "Identificador positivo de la sala") @PathVariable("id") long id) {
        if (id <= 0) {
            return ResponseEntity.badRequest().build();
        }
        if (!salaService.eliminar(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/busquedas/nombre")
    @Operation(summary = "Buscar salas por fragmento literal del nombre")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Salas que coinciden ordenadas por ID, o lista vacía"),
            @ApiResponse(responseCode = "400", description = "Texto ausente, en blanco o de más de 120 caracteres")
    })
    public List<SalaResponse> buscarPorNombre(
            @Parameter(description = "Fragmento literal del nombre, hasta 120 caracteres")
            @RequestParam("texto") String texto) {
        if (texto.isBlank() || texto.length() > 120) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return salaService.buscarPorNombre(texto).stream().map(SalaApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/tematica-y-duracion")
    @Operation(summary = "Buscar salas por temática y duración máxima")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Salas ordenadas por duración e ID, o lista vacía"),
            @ApiResponse(responseCode = "400", description = "Filtro ausente o inválido")
    })
    public List<SalaResponse> buscarPorTematicaYDuracion(
            @Parameter(description = "Temática exacta, hasta 60 caracteres") @RequestParam("tematica") String tematica,
            @Parameter(description = "Duración máxima en minutos, de 1 a 600") @RequestParam("maxMinutos") int maxMinutos) {
        if (tematica.isBlank() || tematica.length() > 60 || maxMinutos < 1 || maxMinutos > 600) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return salaService.buscarPorTematicaYDuracion(tematica, maxMinutos).stream()
                .map(SalaApiMapper::toApi).toList();
    }

    @GetMapping("/busquedas/mas-barata-para-grupo")
    @Operation(summary = "Buscar la sala más barata para un grupo")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sala más barata que admite al grupo y cabe en el tiempo"),
            @ApiResponse(responseCode = "400", description = "Filtro ausente o inválido"),
            @ApiResponse(responseCode = "404", description = "Ninguna sala cumple los filtros")
    })
    public ResponseEntity<SalaResponse> buscarMasBarataParaGrupo(
            @Parameter(description = "Tamaño del grupo, de 1 a 20") @RequestParam("jugadores") int jugadores,
            @Parameter(description = "Duración máxima en minutos, de 1 a 600") @RequestParam("maxMinutos") int maxMinutos) {
        if (jugadores < 1 || jugadores > 20 || maxMinutos < 1 || maxMinutos > 600) {
            return ResponseEntity.badRequest().build();
        }
        return salaService.buscarMasBarataParaGrupo(jugadores, maxMinutos)
                .map(sala -> ResponseEntity.ok(SalaApiMapper.toApi(sala)))
                .orElse(ResponseEntity.notFound().build());
    }
}