package com.ejerciciofinal.controller;

import com.ejerciciofinal.dto.PreguntaMapper;
import com.ejerciciofinal.dto.PreguntaRequestDTO;
import com.ejerciciofinal.dto.PreguntaResponseDTO;
import com.ejerciciofinal.model.Pregunta;
import com.ejerciciofinal.service.PreguntaService;
import com.ejerciciofinal.service.TematicaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/preguntas")
@Tag(name = "Preguntas", description = "API REST para la gestión de preguntas")
public class PreguntaRestController {

    private final PreguntaService preguntaService;
    private final TematicaService tematicaService;

    public PreguntaRestController(PreguntaService preguntaService, TematicaService tematicaService) {
        this.preguntaService = preguntaService;
        this.tematicaService = tematicaService;
    }

    @GetMapping
    @Operation(summary = "Listar preguntas", description = "Devuelve una lista paginada de preguntas, con filtros opcionales por temática y tipo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    })
    public ResponseEntity<Page<PreguntaResponseDTO>> listar(
            @Parameter(description = "Número de página (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de página")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Filtrar por ID de temática")
            @RequestParam(required = false) Long tematicaId,
            @Parameter(description = "Filtrar por tipo (VF, SU, SM)")
            @RequestParam(required = false) String tipo) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Pregunta> pagina = preguntaService.listarPaginado(tematicaId, tipo, pageable);
        Page<PreguntaResponseDTO> dtoPage = pagina.map(PreguntaMapper::toResponseDTO);
        return ResponseEntity.ok(dtoPage);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener pregunta por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pregunta encontrada"),
        @ApiResponse(responseCode = "404", description = "Pregunta no encontrada")
    })
    public ResponseEntity<PreguntaResponseDTO> obtener(@PathVariable Long id) {
        Pregunta pregunta = preguntaService.obtenerPorId(id);
        return ResponseEntity.ok(PreguntaMapper.toResponseDTO(pregunta));
    }

    @PostMapping
    @Operation(summary = "Crear una nueva pregunta")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Pregunta creada correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos")
    })
    public ResponseEntity<PreguntaResponseDTO> crear(
            @Valid @RequestBody PreguntaRequestDTO request) {
        Pregunta pregunta = PreguntaMapper.toEntity(request);
        pregunta.setTematica(tematicaService.obtenerPorId(request.getTematicaId()));
        Pregunta guardada = preguntaService.guardar(pregunta);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(PreguntaMapper.toResponseDTO(guardada));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una pregunta existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pregunta actualizada correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "404", description = "Pregunta no encontrada")
    })
    public ResponseEntity<PreguntaResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody PreguntaRequestDTO request) {
        Pregunta existente = preguntaService.obtenerPorId(id);
        Pregunta actualizada = PreguntaMapper.toEntity(request);
        actualizada.setId(id);
        actualizada.setFechaCreacion(existente.getFechaCreacion());
        actualizada.setTematica(tematicaService.obtenerPorId(request.getTematicaId()));
        Pregunta guardada = preguntaService.guardar(actualizada);
        return ResponseEntity.ok(PreguntaMapper.toResponseDTO(guardada));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una pregunta")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Pregunta eliminada correctamente"),
        @ApiResponse(responseCode = "404", description = "Pregunta no encontrada")
    })
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        preguntaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
