package com.ejerciciofinal.service;

import com.ejerciciofinal.exceptions.ProductoNoEncontradoException;
import com.ejerciciofinal.model.Producto;
import com.ejerciciofinal.repository.ProductoRepository;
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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    private Producto crearProducto(Long id, String nombre, String descripcion, Double precio) {
        Producto p = new Producto();
        p.setId(id);
        p.setNombre(nombre);
        p.setDescripcion(descripcion);
        p.setPrecio(precio);
        return p;
    }

    @Test
    @DisplayName("listarPaginado debería devolver una página de productos")
    void listarPaginado() {
        Pageable pageable = PageRequest.of(0, 5);
        Page<Producto> pagina = new PageImpl<>(List.of(
                crearProducto(1L, "Laptop", "Laptop de última generación", 1200.00),
                crearProducto(2L, "Teclado", "Teclado mecánico", 85.50)
        ));
        when(productoRepository.findAll(pageable)).thenReturn(pagina);

        Page<Producto> resultado = productoService.listarPaginado(pageable);

        assertThat(resultado.getTotalElements()).isEqualTo(2);
        assertThat(resultado.getContent()).hasSize(2);
        verify(productoRepository).findAll(pageable);
    }

    @Test
    @DisplayName("guardar debería delegar en el repositorio y devolver el producto guardado")
    void guardar() {
        Producto producto = crearProducto(null, "Mouse", "Mouse inalámbrico", 45.99);
        Producto guardado = crearProducto(1L, "Mouse", "Mouse inalámbrico", 45.99);
        when(productoRepository.save(producto)).thenReturn(guardado);

        Producto resultado = productoService.guardar(producto);

        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getNombre()).isEqualTo("Mouse");
        verify(productoRepository).save(producto);
    }

    @Test
    @DisplayName("obtenerPorId debería devolver el producto cuando existe")
    void obtenerPorId_existe() {
        Producto producto = crearProducto(1L, "Laptop", "Laptop", 1200.00);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        Producto resultado = productoService.obtenerPorId(1L);

        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getNombre()).isEqualTo("Laptop");
        verify(productoRepository).findById(1L);
    }

    @Test
    @DisplayName("obtenerPorId debería lanzar ProductoNoEncontradoException cuando no existe")
    void obtenerPorId_noExiste() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.obtenerPorId(99L))
                .isInstanceOf(ProductoNoEncontradoException.class)
                .hasMessageContaining("99");
        verify(productoRepository).findById(99L);
    }

    @Test
    @DisplayName("eliminar debería borrar cuando el producto existe")
    void eliminar_existe() {
        when(productoRepository.existsById(1L)).thenReturn(true);

        productoService.eliminar(1L);

        verify(productoRepository).deleteById(1L);
    }

    @Test
    @DisplayName("eliminar debería lanzar ProductoNoEncontradoException cuando no existe")
    void eliminar_noExiste() {
        when(productoRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> productoService.eliminar(99L))
                .isInstanceOf(ProductoNoEncontradoException.class)
                .hasMessageContaining("99");
        verify(productoRepository, never()).deleteById(any());
    }
}
