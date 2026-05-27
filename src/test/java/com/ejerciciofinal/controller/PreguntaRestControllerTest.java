package com.ejerciciofinal.controller;

import com.ejerciciofinal.config.JwtUtil;
import com.ejerciciofinal.dto.PreguntaRequestDTO;
import com.ejerciciofinal.exceptions.PreguntaNoEncontradaException;
import com.ejerciciofinal.model.*;
import com.ejerciciofinal.service.PreguntaService;
import com.ejerciciofinal.service.TematicaService;
import com.ejerciciofinal.service.UsuarioService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PreguntaRestController.class)
@WithMockUser
class PreguntaRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PreguntaService preguntaService;

    @MockBean
    private TematicaService tematicaService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UsuarioService usuarioService;

    private static void setTipo(Pregunta pregunta, String tipo) {
        try {
            Field field = Pregunta.class.getDeclaredField("tipo");
            field.setAccessible(true);
            field.set(pregunta, tipo);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Tematica crearTematica() {
        Tematica t = new Tematica();
        t.setId(1L);
        t.setNombre("Matemáticas");
        return t;
    }

    private PreguntaVerdaderoFalso crearVF() {
        PreguntaVerdaderoFalso vf = new PreguntaVerdaderoFalso();
        vf.setId(1L);
        vf.setEnunciado("2+2=4?");
        vf.setRespuesta("Sí, 2+2 es 4");
        vf.setTematica(crearTematica());
        vf.setFechaCreacion(LocalDate.of(2026, 1, 15));
        vf.setVerdaderoCorrecto(true);
        setTipo(vf, "VF");
        return vf;
    }

    @Test
    @DisplayName("GET /api/preguntas debería devolver lista paginada")
    void listar() throws Exception {
        Page<Pregunta> pagina = new PageImpl<>(
                List.of(crearVF()), PageRequest.of(0, 10), 1);
        when(preguntaService.listarPaginado(any(), any(), any())).thenReturn(pagina);

        mockMvc.perform(get("/api/preguntas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].enunciado").value("2+2=4?"))
                .andExpect(jsonPath("$.content[0].tipo").value("VF"))
                .andExpect(jsonPath("$.content[0].verdaderoCorrecto").value(true));
    }

    @Test
    @DisplayName("GET /api/preguntas/{id} debería devolver la pregunta")
    void obtener_existe() throws Exception {
        when(preguntaService.obtenerPorId(1L)).thenReturn(crearVF());

        mockMvc.perform(get("/api/preguntas/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.enunciado").value("2+2=4?"))
                .andExpect(jsonPath("$.tipo").value("VF"));
    }

    @Test
    @DisplayName("GET /api/preguntas/{id} debería devolver 404 si no existe")
    void obtener_noExiste() throws Exception {
        when(preguntaService.obtenerPorId(99L))
                .thenThrow(new PreguntaNoEncontradaException(99L));

        mockMvc.perform(get("/api/preguntas/{id}", 99L))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/preguntas debería crear y devolver 201 Created")
    void crear() throws Exception {
        PreguntaRequestDTO request = PreguntaRequestDTO.builder()
                .enunciado("¿Nueva pregunta?")
                .respuesta("Respuesta")
                .tematicaId(1L)
                .tipo("VF")
                .verdaderoCorrecto(true)
                .build();

        PreguntaVerdaderoFalso guardada = new PreguntaVerdaderoFalso();
        guardada.setId(10L);
        guardada.setEnunciado("¿Nueva pregunta?");
        guardada.setRespuesta("Respuesta");
        guardada.setTematica(crearTematica());
        guardada.setFechaCreacion(LocalDate.now());
        guardada.setVerdaderoCorrecto(true);
        setTipo(guardada, "VF");

        when(tematicaService.obtenerPorId(1L)).thenReturn(crearTematica());
        when(preguntaService.guardar(any())).thenReturn(guardada);

        mockMvc.perform(post("/api/preguntas")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.enunciado").value("¿Nueva pregunta?"))
                .andExpect(jsonPath("$.tipo").value("VF"));
    }

    @Test
    @DisplayName("PUT /api/preguntas/{id} debería actualizar y devolver 200 OK")
    void actualizar() throws Exception {
        PreguntaRequestDTO request = PreguntaRequestDTO.builder()
                .enunciado("¿Editado?")
                .respuesta("Editado")
                .tematicaId(1L)
                .tipo("VF")
                .verdaderoCorrecto(false)
                .build();

        PreguntaVerdaderoFalso existente = crearVF();
        PreguntaVerdaderoFalso actualizada = new PreguntaVerdaderoFalso();
        actualizada.setId(1L);
        actualizada.setEnunciado("¿Editado?");
        actualizada.setRespuesta("Editado");
        actualizada.setTematica(crearTematica());
        actualizada.setFechaCreacion(existente.getFechaCreacion());
        actualizada.setVerdaderoCorrecto(false);
        setTipo(actualizada, "VF");

        when(preguntaService.obtenerPorId(1L)).thenReturn(existente);
        when(tematicaService.obtenerPorId(1L)).thenReturn(crearTematica());
        when(preguntaService.guardar(any())).thenReturn(actualizada);

        mockMvc.perform(put("/api/preguntas/{id}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enunciado").value("¿Editado?"))
                .andExpect(jsonPath("$.verdaderoCorrecto").value(false));
    }

    @Test
    @DisplayName("DELETE /api/preguntas/{id} debería eliminar y devolver 204 No Content")
    void eliminar() throws Exception {
        mockMvc.perform(delete("/api/preguntas/{id}", 1L)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }
}
