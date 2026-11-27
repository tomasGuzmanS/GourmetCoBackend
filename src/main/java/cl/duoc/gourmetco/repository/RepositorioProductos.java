package cl.duoc.gourmetco.repository;

import cl.duoc.gourmetco.model.Producto;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface RepositorioProductos extends MongoRepository<Producto, Integer> {
    boolean existsByCodigoIgnoreCase(String codigo);
    Optional<Producto> findByCodigoIgnoreCase(String codigo);
}
