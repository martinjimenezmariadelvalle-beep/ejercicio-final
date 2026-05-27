package com.ejerciciofinal.service;

import com.ejerciciofinal.exceptions.PreguntaNoEncontradaException;
import com.ejerciciofinal.model.*;
import com.ejerciciofinal.repository.PreguntaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreguntaServiceTest {

    @Mock
    private PreguntaRepository preguntaRepository;

    @InjectMocks
    private PreguntaService preguntaService;

    private Tematica crearTematica() {
        Tematica t = new Tematica();
        t.setId(1L);
        t.setNombre("Matemáticas");
        return t;
    }

    private static void setTipo(Pregunta pregunta, String tipo) {
        try {
            Field field = Pregunta.class.getDeclaredField("tipo");
            field.setAccessible(true);
            field.set(pregunta, tipo);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private PreguntaVerdaderoFalso crearVF() {
        PreguntaVerdaderoFalso vf = new PreguntaVerdaderoFalso();
        vf.setId(1L);
        vf.setEnunciado("2+2=4?");
        vf.setRespuesta("Sí, 2+2 es 4");
        vf.setTematica(crearTematica());
        vf.setVerdaderoCorrecto(true);
        setTipo(vf, "VF");
        return vf;
    }

    @Test
    @DisplayName("listarPaginado con filtros debería pasar los filtros al repositorio")
    void listarPaginado_conFiltros() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Pregunta> pagina = new PageImpl<>(List.of(crearVF()));
        when(preguntaRepository.buscarConFiltros(1L, "VF", pageable)).thenReturn(pagina);

        Page<Pregunta> resultado = preguntaService.listarPaginado(1L, "VF", pageable);

        assertThat(resultado.getTotalElements()).isEqualTo(1);
        assertThat(resultado.getContent().get(0).getTipo()).isEqualTo("VF");
        verify(preguntaRepository).buscarConFiltros(1L, "VF", pageable);
    }

    @Test
    @DisplayName("listarPaginado con filtros nulos debería pasar null al repositorio")
    void listarPaginado_sinFiltros() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Pregunta> pagina = Page.empty();
        when(preguntaRepository.buscarConFiltros(null, null, pageable)).thenReturn(pagina);

        Page<Pregunta> resultado = preguntaService.listarPaginado(null, null, pageable);

        assertThat(resultado).isEmpty();
        verify(preguntaRepository).buscarConFiltros(null, null, pageable);
    }

    @Test
    @DisplayName("listarPaginado con filtros vacíos debería convertirlos a null")
    void listarPaginado_filtrosVacios() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Pregunta> pagina = Page.empty();
        when(preguntaRepository.buscarConFiltros(null, null, pageable)).thenReturn(pagina);

        preguntaService.listarPaginado(0L, "", pageable);

        verify(preguntaRepository).buscarConFiltros(null, null, pageable);
    }

    @Test
    @DisplayName("guardar debería delegar en el repositorio")
    void guardar() {
        PreguntaVerdaderoFalso vf = crearVF();
        vf.setId(null);
        when(preguntaRepository.save(vf)).thenReturn(crearVF());

        Pregunta resultado = preguntaService.guardar(vf);

        assertThat(resultado.getId()).isEqualTo(1L);
        verify(preguntaRepository).save(vf);
    }

    @Test
    @DisplayName("obtenerPorId debería devolver la pregunta cuando existe")
    void obtenerPorId_existe() {
        Pregunta pregunta = crearVF();
        when(preguntaRepository.findById(1L)).thenReturn(Optional.of(pregunta));

        Pregunta resultado = preguntaService.obtenerPorId(1L);

        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getEnunciado()).isEqualTo("2+2=4?");
        verify(preguntaRepository).findById(1L);
    }

    @Test
    @DisplayName("obtenerPorId debería lanzar PreguntaNoEncontradaException cuando no existe")
    void obtenerPorId_noExiste() {
        when(preguntaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> preguntaService.obtenerPorId(99L))
                .isInstanceOf(PreguntaNoEncontradaException.class)
                .hasMessageContaining("99");
        verify(preguntaRepository).findById(99L);
    }

    @Test
    @DisplayName("eliminar debería borrar cuando la pregunta existe")
    void eliminar_existe() {
        when(preguntaRepository.existsById(1L)).thenReturn(true);

        preguntaService.eliminar(1L);

        verify(preguntaRepository).deleteById(1L);
    }

    @Test
    @DisplayName("eliminar debería lanzar PreguntaNoEncontradaException cuando no existe")
    void eliminar_noExiste() {
        when(preguntaRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> preguntaService.eliminar(99L))
                .isInstanceOf(PreguntaNoEncontradaException.class)
                .hasMessageContaining("99");
        verify(preguntaRepository, never()).deleteById(any());
    }
}
