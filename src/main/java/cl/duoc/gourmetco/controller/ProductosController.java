package cl.duoc.gourmetco.controller;

import cl.duoc.gourmetco.model.Producto;
import cl.duoc.gourmetco.service.ProductosService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "CRUD de productos de Gourmet & Co")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"}) // Solo desarrollo local
public class ProductosController {
    private final ProductosService servicio;
    public ProductosController(ProductosService servicio) { this.servicio = servicio; }

    @GetMapping
    @Operation(summary = "Listar productos")
    public List<Producto> listar() { return servicio.listar(); }

    @GetMapping("/{id}")
    @Operation(summary = "Ver detalle de un producto")
    public Producto detalle(@PathVariable int id) { return servicio.buscar(id); }

    @PostMapping
    @Operation(summary = "Crear producto")
    public ResponseEntity<Producto> crear(@Valid @RequestBody Producto datos) {
        Producto creado = servicio.crear(datos);
        return ResponseEntity.created(URI.create("/api/v1/productos/" + creado.getId())).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto")
    public Producto actualizar(@PathVariable int id, @Valid @RequestBody Producto datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
