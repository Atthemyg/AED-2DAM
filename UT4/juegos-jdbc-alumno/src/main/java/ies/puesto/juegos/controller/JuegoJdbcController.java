package ies.puesto.juegos.controller;

import ies.puesto.juegos.controller.api.JuegoRequest;
import ies.puesto.juegos.controller.api.JuegoResponse;
import ies.puesto.juegos.controller.api.ResumenCategoriaResponse;
import ies.puesto.juegos.mapper.JuegoApiMapper;
import ies.puesto.juegos.model.Juego;
import ies.puesto.juegos.service.IJuegoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
 * Controlador REST del catálogo de juegos. Valida las entradas, llama al servicio y decide
 * la respuesta HTTP
 */
@RestController
@RequestMapping("/api/v1/juegos")
public class JuegoJdbcController {

    private final IJuegoService service;

    public JuegoJdbcController(IJuegoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar juegos por identificador")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "Todos los juegos, ordenados por ID ascendente"))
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
            @Parameter(description = "Identificador del juego (positivo)", example = "1")
            @PathVariable @Positive long id) {
        Optional<Juego> juego = service.buscarPorId(id);
        if (juego.isEmpty()) {
            ProblemDetail error = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                    "No existe el juego " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }

    @PostMapping
    @Operation(summary = "Crear un juego y devolver su ubicación")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Juego creado; la cabecera Location apunta a su recurso"),
            @ApiResponse(responseCode = "400", description = "Cuerpo inválido")
    })
    public ResponseEntity<JuegoResponse> crear(@Valid @RequestBody JuegoRequest request) {
        if (request.maxJugadores() < request.minJugadores()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El máximo de jugadores no puede ser menor que el mínimo");
        }
        Juego juego = service.crear(JuegoApiMapper.toDomain(request));
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(juego.getIdentificador())
                .toUri();
        return ResponseEntity.created(ubicacion).body(JuegoApiMapper.toApi(juego));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un juego existente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juego actualizado"),
            @ApiResponse(responseCode = "400", description = "Identificador o cuerpo inválido"),
            @ApiResponse(responseCode = "404", description = "El juego no existe")
    })
    public ResponseEntity<?> actualizar(
            @Parameter(description = "Identificador del juego (positivo)", example = "1")
            @PathVariable @Positive long id,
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
            @ApiResponse(responseCode = "204", description = "Juego eliminado, sin cuerpo"),
            @ApiResponse(responseCode = "400", description = "Identificador no positivo"),
            @ApiResponse(responseCode = "404", description = "El juego no existe")
    })
    public ResponseEntity<?> eliminar(
            @Parameter(description = "Identificador del juego (positivo)", example = "1")
            @PathVariable @Positive long id) {
        if (!service.eliminar(id)) {
            ProblemDetail error = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                    "No existe el juego " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        return ResponseEntity.noContent().build();
    }

    // ------------------------------------------------------------ Búsquedas

    @GetMapping("/busquedas/por-nombre")
    @Operation(summary = "Buscar juegos por parte del nombre")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juegos cuyo nombre contiene el texto, por nombre e ID; [] si no hay"),
            @ApiResponse(responseCode = "400", description = "Texto ausente, en blanco o de más de 120 caracteres")
    })
    public List<JuegoResponse> buscarPorNombre(
            @Parameter(description = "Texto a buscar en cualquier posición del nombre", example = "Bruma")
            @RequestParam
            @NotBlank @Size(max = 120) String texto) {
        return service.buscarPorNombre(texto).stream()
                .map(JuegoApiMapper::toApi)
                .toList();
    }

    @GetMapping("/busquedas/por-precio-y-duracion")
    @Operation(summary = "Buscar juegos por intervalo de precio y duración máxima")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juegos del intervalo (extremos incluidos) y duración <= máxima, por precio e ID; [] si no hay"),
            @ApiResponse(responseCode = "400", description = "Parámetros ausentes, fuera de rango o desde > hasta")
    })
    public List<JuegoResponse> buscarPorPrecioYDuracion(
            @Parameter(description = "Precio mínimo en céntimos (0 a 1 000 000)", example = "1500")
            @RequestParam @Min(0) @Max(1_000_000) int desde,
            @Parameter(description = "Precio máximo en céntimos (0 a 1 000 000)", example = "2900")
            @RequestParam @Min(0) @Max(1_000_000) int hasta,
            @Parameter(description = "Duración máxima en minutos (1 a 600)", example = "45")
            @RequestParam @Min(1) @Max(600) int maxMinutos) {
        if (desde > hasta) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El precio 'desde' no puede ser mayor que 'hasta'");
        }
        return service.buscarPorPrecioYDuracion(desde, hasta, maxMinutos).stream()
                .map(JuegoApiMapper::toApi)
                .toList();
    }

    @GetMapping("/busquedas/para-grupo")
    @Operation(summary = "Buscar juegos compatibles con un tamaño de grupo")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juegos que admiten ese número de jugadores, por duración e ID; [] si no hay"),
            @ApiResponse(responseCode = "400", description = "Parámetro ausente o fuera de 1 a 20")
    })
    public List<JuegoResponse> buscarParaGrupo(
            @Parameter(description = "Tamaño del grupo (1 a 20)", example = "5")
            @RequestParam @Min(1) @Max(20) int jugadores) {
        return service.buscarParaGrupo(jugadores).stream()
                .map(JuegoApiMapper::toApi)
                .toList();
    }

    @GetMapping("/busquedas/mas-corto")
    @Operation(summary = "Encontrar el juego más corto de una categoría")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Juego más corto de la categoría (menor ID si hay empate)"),
            @ApiResponse(responseCode = "400", description = "Categoría ausente, en blanco o de más de 60 caracteres"),
            @ApiResponse(responseCode = "404", description = "No hay juegos en esa categoría")
    })
    public ResponseEntity<?> buscarMasCortoDeCategoria(
            @Parameter(description = "Categoría exacta", example = "Estrategia")
            @RequestParam @NotBlank @Size(max = 60) String categoria) {
        Optional<Juego> juego = service.buscarMasCortoDeCategoria(categoria);
        if (juego.isEmpty()) {
            ProblemDetail error = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                    "No hay juegos en la categoría " + categoria);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        return ResponseEntity.ok(JuegoApiMapper.toApi(juego.get()));
    }

    @GetMapping("/busquedas/resumen-categorias")
    @Operation(summary = "Contar juegos por categoría con un mínimo")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categorías con al menos ese número de juegos, por cantidad descendente y categoría; [] si no hay"),
            @ApiResponse(responseCode = "400", description = "Parámetro ausente o menor que 1")
    })
    public List<ResumenCategoriaResponse> buscarCategoriasConMinimoDeJuegos(
            @Parameter(description = "Número mínimo de juegos por categoría (>= 1)", example = "2")
            @RequestParam @Min(1) int minimo) {
        return service.buscarCategoriasConMinimoDeJuegos(minimo).stream()
                .map(JuegoApiMapper::toApi)
                .toList();
    }
}