package cl.duoc.gourmetco.service;

import cl.duoc.gourmetco.model.Producto;
import cl.duoc.gourmetco.repository.RepositorioProductos;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductosService {
    private final RepositorioProductos repo;
    private final SecuenciaService secuencias;

    public ProductosService(RepositorioProductos repo, SecuenciaService secuencias) {
        this.repo = repo;
        this.secuencias = secuencias;
    }

    public List<Producto> listar() {
        return repo.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    public Producto buscar(int id) {
        return repo.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    public Producto crear(Producto datos) {
        String codigo = datos.getCodigo().trim().toUpperCase();
        if (repo.existsByCodigoIgnoreCase(codigo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Codigo ya registrado");
        }
        datos.setId(secuencias.siguiente());
        datos.setCodigo(codigo);
        datos.setNombre(datos.getNombre().trim());
        datos.setCategoria(datos.getCategoria().trim());
        return repo.save(datos);
    }

    public Producto actualizar(int id, Producto datos) {
        Producto actual = buscar(id);
        String codigo = datos.getCodigo().trim().toUpperCase();
        repo.findByCodigoIgnoreCase(codigo).ifPresent(otro -> {
            if (!otro.getId().equals(id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Codigo ya registrado");
            }
        });
        actual.setCodigo(codigo);
        actual.setNombre(datos.getNombre().trim());
        actual.setCategoria(datos.getCategoria().trim());
        actual.setPrecio(datos.getPrecio());
        actual.setStock(datos.getStock());
        actual.setImagen(datos.getImagen());
        return repo.save(actual);
    }

    public void eliminar(int id) {
        Producto actual = buscar(id);
        repo.delete(actual);
    }
}
