package com.ejerciciofinal.controller;

import com.ejerciciofinal.exceptions.PreguntaNoEncontradaException;
import com.ejerciciofinal.model.*;
import com.ejerciciofinal.service.PreguntaService;
import com.ejerciciofinal.service.TematicaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.time.LocalDate;

@Controller
@RequestMapping("/preguntas")
public class PreguntaController {

    private final PreguntaService preguntaService;
    private final TematicaService tematicaService;

    public PreguntaController(PreguntaService preguntaService, TematicaService tematicaService) {
        this.preguntaService = preguntaService;
        this.tematicaService = tematicaService;
    }

    @ModelAttribute("pregunta")
    public Pregunta getPregunta(@RequestParam(required = false, defaultValue = "VF") String tipo) {
        return switch (tipo) {
            case "VF" -> new PreguntaVerdaderoFalso();
            case "SU" -> new PreguntaSeleccionUnica();
            case "SM" -> new PreguntaSeleccionMultiple();
            default -> new PreguntaVerdaderoFalso();
        };
    }

    @GetMapping
    public String listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) Long tematicaId,
            @RequestParam(required = false) String tipo,
            Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Pregunta> pagina = preguntaService.listarPaginado(tematicaId, tipo, pageable);
        model.addAttribute("pagina", pagina);
        model.addAttribute("tematicaId", tematicaId);
        model.addAttribute("tipoFiltro", tipo);
        model.addAttribute("tematicas", tematicaService.listarTodas());
        model.addAttribute("currentPage", "preguntas");
        return "preguntas/lista";
    }

    @GetMapping("/nuevo")
    public String formularioNuevo(Model model) {
        model.addAttribute("pregunta", new PreguntaVerdaderoFalso());
        model.addAttribute("tematicas", tematicaService.listarTodas());
        model.addAttribute("currentPage", "preguntas");
        return "preguntas/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam String tipo,
                          @RequestParam(required = false) Long tematicaId,
                          @Valid @ModelAttribute("pregunta") Pregunta pregunta,
                          BindingResult result,
                          @RequestParam(required = false) Boolean verdaderoCorrecto,
                          @RequestParam(required = false) String opciones,
                          @RequestParam(required = false) String opcionCorrecta,
                          @RequestParam(required = false) String opcionesCorrectas,
                          Model model) {
        if (tematicaId == null) {
            result.rejectValue("tematica", "error.pregunta.tematica", "{pregunta.tematica.obligatorio}");
        }
        if (result.hasErrors()) {
            model.addAttribute("tematicas", tematicaService.listarTodas());
            model.addAttribute("currentPage", "preguntas");
            return "preguntas/formulario";
        }
        pregunta.setTematica(tematicaService.obtenerPorId(tematicaId));
        if (pregunta.getFechaCreacion() == null) {
            pregunta.setFechaCreacion(LocalDate.now());
        }
        Pregunta preguntaGuardar = construirPregunta(tipo, pregunta, verdaderoCorrecto, opciones, opcionCorrecta, opcionesCorrectas);
        preguntaService.guardar(preguntaGuardar);
        return "redirect:/preguntas";
    }

    private Pregunta construirPregunta(String tipo, Pregunta base,
                                        Boolean verdaderoCorrecto, String opciones,
                                        String opcionCorrecta, String opcionesCorrectas) {
        switch (tipo) {
            case "VF": {
                PreguntaVerdaderoFalso vf = new PreguntaVerdaderoFalso();
                copiarCamposComunes(base, vf);
                vf.setVerdaderoCorrecto(verdaderoCorrecto);
                return vf;
            }
            case "SU": {
                PreguntaSeleccionUnica su = new PreguntaSeleccionUnica();
                copiarCamposComunes(base, su);
                su.setOpciones(opciones);
                su.setOpcionCorrecta(opcionCorrecta);
                return su;
            }
            case "SM": {
                PreguntaSeleccionMultiple sm = new PreguntaSeleccionMultiple();
                copiarCamposComunes(base, sm);
                sm.setOpciones(opciones);
                sm.setOpcionesCorrectas(opcionesCorrectas);
                return sm;
            }
            default:
                return base;
        }
    }

    private void copiarCamposComunes(Pregunta origen, Pregunta destino) {
        destino.setId(origen.getId());
        destino.setEnunciado(origen.getEnunciado());
        destino.setRespuesta(origen.getRespuesta());
        destino.setTematica(origen.getTematica());
        destino.setFechaCreacion(origen.getFechaCreacion());
    }

    @GetMapping("/editar/{id}")
    public String formularioEditar(@PathVariable Long id, Model model) {
        Pregunta pregunta = preguntaService.obtenerPorId(id);
        model.addAttribute("pregunta", pregunta);
        model.addAttribute("tematicas", tematicaService.listarTodas());
        model.addAttribute("currentPage", "preguntas");
        return "preguntas/formulario";
    }

    @GetMapping("/eliminar/{id}")
    public RedirectView eliminar(@PathVariable Long id) {
        preguntaService.eliminar(id);
        return new RedirectView("/preguntas");
    }

    @ExceptionHandler(PreguntaNoEncontradaException.class)
    public String handlePreguntaNoEncontrada() {
        return "redirect:/preguntas";
    }
}
