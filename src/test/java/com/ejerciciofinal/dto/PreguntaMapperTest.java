package com.ejerciciofinal.dto;

import com.ejerciciofinal.model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PreguntaMapperTest {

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

    @Test
    @DisplayName("toResponseDTO debería mapear PreguntaVerdaderoFalso correctamente")
    void toResponseDTO_VF() {
        Tematica tematica = crearTematica();
        PreguntaVerdaderoFalso vf = new PreguntaVerdaderoFalso();
        vf.setId(1L);
        vf.setEnunciado("2+2=4?");
        vf.setRespuesta("Sí, 2+2 es 4");
        vf.setTematica(tematica);
        vf.setFechaCreacion(LocalDate.of(2026, 1, 15));
        vf.setVerdaderoCorrecto(true);
        setTipo(vf, "VF");

        PreguntaResponseDTO dto = PreguntaMapper.toResponseDTO(vf);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getEnunciado()).isEqualTo("2+2=4?");
        assertThat(dto.getRespuesta()).isEqualTo("Sí, 2+2 es 4");
        assertThat(dto.getTipo()).isEqualTo("VF");
        assertThat(dto.getTipoDescripcion()).isEqualTo("Verdadero / Falso");
        assertThat(dto.getFechaCreacion()).isEqualTo("15/01/2026");
        assertThat(dto.getTematica()).isNotNull();
        assertThat(dto.getTematica().getId()).isEqualTo(1L);
        assertThat(dto.getTematica().getNombre()).isEqualTo("Matemáticas");
        assertThat(dto.getVerdaderoCorrecto()).isTrue();
        assertThat(dto.getOpciones()).isNull();
        assertThat(dto.getOpcionCorrecta()).isNull();
        assertThat(dto.getOpcionesCorrectas()).isNull();
    }

    @Test
    @DisplayName("toResponseDTO debería mapear PreguntaSeleccionUnica correctamente")
    void toResponseDTO_SU() {
        Tematica tematica = crearTematica();
        PreguntaSeleccionUnica su = new PreguntaSeleccionUnica();
        su.setId(2L);
        su.setEnunciado("¿Quién escribió el Quijote?");
        su.setRespuesta("Miguel de Cervantes");
        su.setTematica(tematica);
        su.setFechaCreacion(LocalDate.of(2026, 2, 20));
        su.setOpciones("Lope de Vega|Cervantes|Calderón|Garcilaso");
        su.setOpcionCorrecta("Cervantes");
        setTipo(su, "SU");

        PreguntaResponseDTO dto = PreguntaMapper.toResponseDTO(su);

        assertThat(dto.getId()).isEqualTo(2L);
        assertThat(dto.getTipo()).isEqualTo("SU");
        assertThat(dto.getTipoDescripcion()).isEqualTo("Selección Única");
        assertThat(dto.getOpciones()).isEqualTo("Lope de Vega|Cervantes|Calderón|Garcilaso");
        assertThat(dto.getOpcionCorrecta()).isEqualTo("Cervantes");
        assertThat(dto.getVerdaderoCorrecto()).isNull();
        assertThat(dto.getOpcionesCorrectas()).isNull();
    }

    @Test
    @DisplayName("toResponseDTO debería mapear PreguntaSeleccionMultiple correctamente")
    void toResponseDTO_SM() {
        Tematica tematica = crearTematica();
        PreguntaSeleccionMultiple sm = new PreguntaSeleccionMultiple();
        sm.setId(3L);
        sm.setEnunciado("¿Cuáles son números primos?");
        sm.setRespuesta("2, 3, 5 y 7");
        sm.setTematica(tematica);
        sm.setFechaCreacion(LocalDate.of(2026, 3, 5));
        sm.setOpciones("2|4|5|8");
        sm.setOpcionesCorrectas("2|5");
        setTipo(sm, "SM");

        PreguntaResponseDTO dto = PreguntaMapper.toResponseDTO(sm);

        assertThat(dto.getId()).isEqualTo(3L);
        assertThat(dto.getTipo()).isEqualTo("SM");
        assertThat(dto.getTipoDescripcion()).isEqualTo("Selección Múltiple");
        assertThat(dto.getOpciones()).isEqualTo("2|4|5|8");
        assertThat(dto.getOpcionesCorrectas()).isEqualTo("2|5");
        assertThat(dto.getVerdaderoCorrecto()).isNull();
        assertThat(dto.getOpcionCorrecta()).isNull();
    }

    @Test
    @DisplayName("toResponseDTO debería manejar temática nula")
    void toResponseDTO_tematicaNula() {
        PreguntaVerdaderoFalso vf = new PreguntaVerdaderoFalso();
        vf.setId(1L);
        vf.setEnunciado("Test");
        vf.setRespuesta("Test");
        vf.setFechaCreacion(LocalDate.now());

        PreguntaResponseDTO dto = PreguntaMapper.toResponseDTO(vf);

        assertThat(dto.getTematica()).isNull();
    }

    @Test
    @DisplayName("toEntity debería crear PreguntaVerdaderoFalso desde request VF")
    void toEntity_VF() {
        PreguntaRequestDTO dto = PreguntaRequestDTO.builder()
                .enunciado("¿2+2=4?")
                .respuesta("Sí")
                .tematicaId(1L)
                .tipo("VF")
                .verdaderoCorrecto(true)
                .build();

        Pregunta pregunta = PreguntaMapper.toEntity(dto);

        assertThat(pregunta).isInstanceOf(PreguntaVerdaderoFalso.class);
        assertThat(pregunta.getEnunciado()).isEqualTo("¿2+2=4?");
        assertThat(pregunta.getRespuesta()).isEqualTo("Sí");
        assertThat(pregunta.getFechaCreacion()).isNotNull();
        PreguntaVerdaderoFalso vf = (PreguntaVerdaderoFalso) pregunta;
        assertThat(vf.getVerdaderoCorrecto()).isTrue();
    }

    @Test
    @DisplayName("toEntity debería crear PreguntaSeleccionUnica desde request SU")
    void toEntity_SU() {
        PreguntaRequestDTO dto = PreguntaRequestDTO.builder()
                .enunciado("¿Capital de Francia?")
                .respuesta("París")
                .tematicaId(1L)
                .tipo("SU")
                .opciones("Madrid|París|Londres|Roma")
                .opcionCorrecta("París")
                .build();

        Pregunta pregunta = PreguntaMapper.toEntity(dto);

        assertThat(pregunta).isInstanceOf(PreguntaSeleccionUnica.class);
        PreguntaSeleccionUnica su = (PreguntaSeleccionUnica) pregunta;
        assertThat(su.getOpciones()).isEqualTo("Madrid|París|Londres|Roma");
        assertThat(su.getOpcionCorrecta()).isEqualTo("París");
    }

    @Test
    @DisplayName("toEntity debería crear PreguntaSeleccionMultiple desde request SM")
    void toEntity_SM() {
        PreguntaRequestDTO dto = PreguntaRequestDTO.builder()
                .enunciado("¿Números primos?")
                .respuesta("2, 3, 5")
                .tematicaId(1L)
                .tipo("SM")
                .opciones("1|2|3|4|5")
                .opcionesCorrectas("2|3|5")
                .build();

        Pregunta pregunta = PreguntaMapper.toEntity(dto);

        assertThat(pregunta).isInstanceOf(PreguntaSeleccionMultiple.class);
        PreguntaSeleccionMultiple sm = (PreguntaSeleccionMultiple) pregunta;
        assertThat(sm.getOpciones()).isEqualTo("1|2|3|4|5");
        assertThat(sm.getOpcionesCorrectas()).isEqualTo("2|3|5");
    }

    @Test
    @DisplayName("toEntity debería lanzar IllegalArgumentException para tipo inválido")
    void toEntity_tipoInvalido() {
        PreguntaRequestDTO dto = PreguntaRequestDTO.builder()
                .enunciado("Test")
                .respuesta("Test")
                .tematicaId(1L)
                .tipo("XX")
                .build();

        assertThatThrownBy(() -> PreguntaMapper.toEntity(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("XX");
    }
}
