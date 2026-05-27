package com.ejerciciofinal.controller;

import com.ejerciciofinal.model.Pregunta;
import com.ejerciciofinal.service.QuizJuegoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/quiz")
public class QuizJuegoController {

    private final QuizJuegoService quizJuegoService;

    public QuizJuegoController(QuizJuegoService quizJuegoService) {
        this.quizJuegoService = quizJuegoService;
    }

    @GetMapping("/inicio")
    public String inicio(Model model) {
        model.addAttribute("currentPage", "quiz");
        return "quiz/inicio";
    }

    @PostMapping("/empezar")
    public String empezar(HttpSession session) {
        List<Pregunta> preguntas = quizJuegoService.obtenerPreguntasAleatorias();
        session.setAttribute("quizPreguntas", preguntas);
        session.setAttribute("quizIndice", 0);
        session.setAttribute("quizPuntaje", 0);
        return "redirect:/quiz/jugar";
    }

    @GetMapping("/jugar")
    public String jugar(HttpSession session, Model model) {
        List<Pregunta> preguntas = obtenerPreguntasSesion(session);
        Integer indice = (Integer) session.getAttribute("quizIndice");

        if (preguntas == null || indice == null || indice >= preguntas.size()) {
            return "redirect:/quiz/resultado";
        }

        Pregunta actual = preguntas.get(indice);
        model.addAttribute("pregunta", actual);
        model.addAttribute("opciones", quizJuegoService.getOpciones(actual));
        model.addAttribute("indice", indice);
        model.addAttribute("total", preguntas.size());
        model.addAttribute("progreso", preguntas.size() > 0 ? (indice * 100.0 / preguntas.size()) : 0);
        model.addAttribute("currentPage", "quiz");
        return "quiz/jugar";
    }

    @PostMapping("/responder")
    @ResponseBody
    public String responder(@RequestParam("respuesta") String respuesta,
                            @RequestParam("tiempoAgotado") boolean tiempoAgotado,
                            HttpSession session) {
        List<Pregunta> preguntas = obtenerPreguntasSesion(session);
        Integer indice = (Integer) session.getAttribute("quizIndice");

        if (preguntas == null || indice == null || indice >= preguntas.size()) {
            return "redirect";
        }

        Pregunta actual = preguntas.get(indice);
        boolean correcta = !tiempoAgotado && quizJuegoService.esCorrecta(actual, respuesta);

        if (correcta) {
            Integer puntaje = (Integer) session.getAttribute("quizPuntaje");
            session.setAttribute("quizPuntaje", puntaje != null ? puntaje + 1 : 1);
        }

        String icono = correcta ? "✓" : "✗";
        String mensaje = correcta ? "¡Correcto!" : (tiempoAgotado ? "Se acabó el tiempo" : "Incorrecto");
        String cssClass = correcta ? "feedback-correcto" : "feedback-incorrecto";
        int puntaje = (int) session.getAttribute("quizPuntaje");

        boolean ultima = indice >= preguntas.size() - 1;
        if (!ultima) {
            session.setAttribute("quizIndice", indice + 1);
        }

        return """
            <div class="feedback-overlay %s">
                <div class="feedback-icono">%s</div>
                <div class="feedback-mensaje">%s</div>
                <div class="feedback-puntaje">Puntuación: <strong>%d</strong></div>
            </div>
            <div class="feedback-siguiente" data-url="%s"></div>
        """.formatted(cssClass, icono, mensaje, puntaje, ultima ? "/quiz/resultado" : "/quiz/jugar");
    }

    @GetMapping("/resultado")
    public String resultado(HttpSession session, Model model) {
        List<Pregunta> preguntas = obtenerPreguntasSesion(session);
        Integer puntaje = (Integer) session.getAttribute("quizPuntaje");

        int total = preguntas != null ? preguntas.size() : 0;
        int score = puntaje != null ? puntaje : 0;

        model.addAttribute("puntaje", score);
        model.addAttribute("total", total);
        model.addAttribute("porcentaje", total > 0 ? (score * 100 / total) : 0);
        model.addAttribute("currentPage", "quiz");

        session.invalidate();
        return "quiz/resultado";
    }

    @SuppressWarnings("unchecked")
    private List<Pregunta> obtenerPreguntasSesion(HttpSession session) {
        return (List<Pregunta>) session.getAttribute("quizPreguntas");
    }
}
