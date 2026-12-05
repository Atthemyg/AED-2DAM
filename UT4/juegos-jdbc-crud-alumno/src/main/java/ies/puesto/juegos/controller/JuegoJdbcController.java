package ies.puesto.juegos.controller;

import ies.puesto.juegos.api.JuegoRequest;
import ies.puesto.juegos.api.JuegoResponse;
import ies.puesto.juegos.mapper.JuegoApiMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.service.IJuegoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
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
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Optional;

/**
 * Controlador REST del catálogo de juegos
 */
@RestController
@RequestMapping("/api/v1/juegos")
public class JuegoJdbcController {

    private final IJuegoService service;

    public JuegoJdbcController(IJuegoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar juegos",
            description = "Devuelve todos los juegos del catálogo ordenados por ID ascendente")
    @ApiResponses(@ApiResponse(responseCode = "200",
            description = "Todos los juegos, ordenados por ID ascendente"))
    public List<JuegoResponse> listar() {
        return service.listar().stream()
                .map(JuegoApiMapper::toApi)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un juego por identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juego encontrado"),
            @ApiResponse(responseCode = "400", description = "Identificador no positivo"),
            @ApiResponse(responseCode = "404", description = "El juego no existe")
    })
    public ResponseEntity<?> buscarPorId(
            @Parameter(description = "Identificador del juego", example = "1")
            @PathVariable("id") @Positive long id) {
        Optional<Juego> juego = service.buscarPorId(id);
        if (juego.isEmpty()) {
            ProblemDetail error = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                    "No existe el juego " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }

    @PostMapping
    @Operation(summary = "Crear un juego",
            description = "Guarda un juego nuevo")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Juego creado"),
            @ApiResponse(responseCode = "400", description = "Cuerpo inválido")
    })
    public ResponseEntity<JuegoResponse> crear(@Valid @RequestBody JuegoRequest request) {
        if (request.maxJugadores() < request.minJugadores()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El máximo de jugadores no puede ser menor que el mínimo");
        }
        Juego juego = service.crear(JuegoApiMapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(JuegoApiMapper.toApi(juego));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un juego existente",
            description = "Sustituye los seis datos del juego identificado")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juego actualizado"),
            @ApiResponse(responseCode = "400", description = "Identificador no positivo o cuerpo inválido"),
            @ApiResponse(responseCode = "404", description = "El juego no existe")
    })
    public ResponseEntity<?> actualizar(
            @Parameter(description = "Identificador del juego", example = "1")
            @PathVariable("id") @Positive long id,
            @Valid @RequestBody JuegoRequest request) {
        if (request.maxJugadores() < request.minJugadores()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El máximo de jugadores no puede ser menor que el mínimo");
        }
        Optional<Juego> juego = service.actualizar(id, JuegoApiMapper.toDomain(request));
        if (juego.isEmpty()) {
            ProblemDetail error = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                    "No existe el juego " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un juego")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Juego eliminado"),
            @ApiResponse(responseCode = "400", description = "Identificador no positivo"),
            @ApiResponse(responseCode = "404", description = "El juego no existe")
    })
    public ResponseEntity<?> eliminar(
            @Parameter(description = "Identificador del juego", example = "1")
            @PathVariable("id") @Positive long id) {
        if (!service.eliminar(id)) {
            ProblemDetail error = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                    "No existe el juego " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/busquedas/nombre")
    @Operation(summary = "Buscar juegos por nombre",
            description = "Busca el texto como fragmento literal en cualquier posición del nombre")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juegos cuyo nombre contiene el texto"),
            @ApiResponse(responseCode = "400", description = "Texto ausente, en blanco o de más de 120 caracteres")
    })
    public List<JuegoResponse> buscarPorNombre(
            @Parameter(description = "Fragmento a buscar en el nombreblanco)", example = "Bruma")
            @NotBlank @Size(max = 120) String texto) {
        return service.buscarPorNombre(texto).stream()
                .map(JuegoApiMapper::toApi)
                .toList();
    }

    @GetMapping("/busquedas/categoria-y-duracion")
    @Operation(summary = "Buscar juegos por categoría y duración máxima",
            description = "Juegos de la categoría exacta con duración menor o igual que el máximo")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juegos que cumplen ambos filtros"),
            @ApiResponse(responseCode = "400", description = "Parámetro ausente o de más de 60 caracteres, o duración fuera de 1 a 600")
    })
    public List<JuegoResponse> buscarPorCategoriaYDuracion(
            @Parameter(description = "Categoría exacta", example = "Estrategia")
            @NotBlank @Size(max = 60) String categoria,
            @Parameter(description = "Duración máxima en minutos (1 a 600)", example = "75")
            @Min(1) @Max(600) int maxMinutos) {
        return service.buscarPorCategoriaYDuracion(categoria, maxMinutos).stream()
                .map(JuegoApiMapper::toApi)
                .toList();
    }

    @GetMapping("/busquedas/mas-barato-para-grupo")
    @Operation(summary = "Encontrar el juego más barato para un grupo",
            description = "Entre los juegos que admiten al grupo y duran como máximo los minutos indicados, devuelve el de menor precio")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juego más barato que cumple los filtros"),
            @ApiResponse(responseCode = "400", description = "Parámetro ausente o fuera de rango"),
            @ApiResponse(responseCode = "404", description = "Ningún juego cumple los filtros")
    })
    public ResponseEntity<?> buscarMasBaratoParaGrupo(
            @Parameter(description = "Tamaño del grupo (1 a 20)", example = "3")
            @Min(1) @Max(20) int jugadores,
            @Parameter(description = "Duración máxima en minutos (1 a 600)", example = "35")
            @Min(1) @Max(600) int maxMinutos) {
        Optional<Juego> juego = service.buscarMasBaratoParaGrupo(jugadores, maxMinutos);
        if (juego.isEmpty()) {
            ProblemDetail error = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                    "Ningún juego admite a " + jugadores + " jugadores en " + maxMinutos + " minutos o menos");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }
}
