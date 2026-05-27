package com.ejerciciofinal.controller;

import com.ejerciciofinal.exceptions.ProductoNoEncontradoException;
import com.ejerciciofinal.model.Producto;
import com.ejerciciofinal.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public String listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Producto> pagina = productoService.listarPaginado(pageable);
        model.addAttribute("pagina", pagina);
        model.addAttribute("currentPage", "productos");
        return "productos/lista";
    }

    @GetMapping("/nuevo")
    public String formularioNuevo(Model model) {
        model.addAttribute("producto", new Producto());
        model.addAttribute("currentPage", "productos");
        return "productos/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Producto producto,
                           BindingResult result,
                           Model model) {
        if (result.hasErrors()) {
            model.addAttribute("currentPage", "productos");
            return "productos/formulario";
        }
        productoService.guardar(producto);
        return "redirect:/productos";
    }

    @GetMapping("/editar/{id}")
    public String formularioEditar(@PathVariable Long id, Model model) {
        Producto producto = productoService.obtenerPorId(id);
        model.addAttribute("producto", producto);
        model.addAttribute("currentPage", "productos");
        return "productos/formulario";
    }

    @GetMapping("/eliminar/{id}")
    public RedirectView eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return new RedirectView("/productos");
    }

    @ExceptionHandler(ProductoNoEncontradoException.class)
    public String handleProductoNoEncontrado() {
        return "redirect:/productos";
    }
}
