package ies.puesto.talleres.controller;

import ies.puesto.talleres.api.TallerRequest;
import ies.puesto.talleres.api.TallerResponse;

import ies.puesto.talleres.mapper.TallerApiMapper;
import ies.puesto.talleres.model.DatosTaller;
import ies.puesto.talleres.model.Taller;
import ies.puesto.talleres.service.ITallerService;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/talleres")
public class TallerJpaController {

    private final ITallerService tallerService;

    public TallerJpaController(ITallerService tallerService) {
        this.tallerService = tallerService;
    }

    @GetMapping
    public List<TallerResponse> listar() {
        List<Taller> tallerList = tallerService.listar();
        List<TallerResponse> tallerResponseList = new ArrayList<>();
        for (Taller taller : tallerList) {
            tallerResponseList.add(TallerApiMapper.toApi(taller));
        }
        return tallerResponseList;
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable("id") long id) {
        if (id <= 0) {
            return ResponseEntity.badRequest().build();
        }
        Optional<Taller> tallerOptional = tallerService.buscarPorId(id);
        if (tallerOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        TallerResponse tallerResponse = TallerApiMapper.toApi(tallerOptional.get());
        return ResponseEntity.ok(tallerResponse);
    }

    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody TallerRequest request) {
        if (request.minParticipantes() > request.maxParticipantes()) {
            return ResponseEntity.badRequest().build();
        }
        DatosTaller datos = TallerApiMapper.toDomain(request);
        Taller taller = tallerService.crear(datos);
        TallerResponse tallerResponse = TallerApiMapper.toApi(taller);
        return ResponseEntity.status(HttpStatus.CREATED).body(tallerResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable("id") long id,
            @Valid @RequestBody TallerRequest request) {
        if (id <= 0 || request.minParticipantes() > request.maxParticipantes()) {
            return ResponseEntity.badRequest().build();
        }
        DatosTaller datos = TallerApiMapper.toDomain(request);
        Optional<Taller> tallerOptional = tallerService.actualizar(id, datos);
        if (tallerOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        TallerResponse tallerResponse = TallerApiMapper.toApi(tallerOptional.get());
        return ResponseEntity.ok(tallerResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable("id") long id) {
        if (id <= 0) {
            return ResponseEntity.badRequest().build();
        }
        boolean respuesta = tallerService.eliminar(id);
        if (!respuesta) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/busquedas/nombre")
    public ResponseEntity<?> buscarPorNombre(@RequestParam("texto") String texto) {
        if (texto.isBlank() || texto.length() > 120) {
            return ResponseEntity.badRequest().build();
        }
        List<Taller> tallerList = tallerService.buscarPorNombre(texto);
        List<TallerResponse> tallerResponseList = new ArrayList<>();
        for (Taller taller : tallerList) {
            tallerResponseList.add(TallerApiMapper.toApi(taller));
        }
        return ResponseEntity.ok(tallerResponseList);
    }

    @GetMapping("/busquedas/categoria-y-duracion")
    public ResponseEntity<?> buscarPorCategoriaYDuracion(
            @RequestParam("categoria") String categoria,
            @RequestParam("maxMinutos") int maxMinutos) {
        if (categoria.isBlank() || categoria.length() > 60 || maxMinutos < 1 || maxMinutos > 600) {
            return ResponseEntity.badRequest().build();
        }
        List<Taller> tallerList = tallerService.buscarPorCategoriaYDuracion(categoria, maxMinutos);
        List<TallerResponse> tallerResponseList = new ArrayList<>();
        for (Taller taller : tallerList) {
            tallerResponseList.add(TallerApiMapper.toApi(taller));
        }
        return ResponseEntity.ok(tallerResponseList);
    }

    @GetMapping("/busquedas/mas-barato-para-grupo")
    public ResponseEntity<?> buscarMasBaratoParaGrupo(
            @RequestParam("participantes") int participantes,
            @RequestParam("maxMinutos") int maxMinutos) {
        if (participantes < 1 || participantes > 20 || maxMinutos < 1 || maxMinutos > 600) {
            return ResponseEntity.badRequest().build();
        }
        Optional<Taller> tallerOptional = tallerService.buscarMasBaratoParaGrupo(participantes, maxMinutos);
        if (tallerOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        TallerResponse tallerResponse = TallerApiMapper.toApi(tallerOptional.get());
        return ResponseEntity.ok(tallerResponse);
    }
}