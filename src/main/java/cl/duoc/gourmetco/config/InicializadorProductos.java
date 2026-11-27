package cl.duoc.gourmetco.config;

import cl.duoc.gourmetco.model.Producto;
import cl.duoc.gourmetco.repository.RepositorioProductos;
import cl.duoc.gourmetco.service.SecuenciaService;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class InicializadorProductos {
    @Bean
    ApplicationRunner cargarProductos(
            RepositorioProductos repo,
            SecuenciaService secuencias,
            MongoTemplate mongo,
            JsonMapper jsonMapper,
            @Value("${app.seed-products:true}") boolean precargar) {
        return args -> {
            // Asegura unicidad del codigo incluso si dos peticiones llegan a la vez.
            mongo.indexOps(Producto.class)
                .ensureIndex(new Index().on("codigo", Sort.Direction.ASC).unique());

            if (precargar && repo.count() == 0) {
                try (InputStream entrada = new ClassPathResource("data/productos.json").getInputStream()) {
                    Producto[] iniciales = jsonMapper.readValue(entrada.readAllBytes(), Producto[].class);
                    repo.insert(Arrays.asList(iniciales));
                }
            }
            List<Producto> productos = repo.findAll();
            long maximo = productos.stream()
                .map(Producto::getId)
                .filter(id -> id != null)
                .mapToLong(Integer::longValue)
                .max().orElse(0L);
            secuencias.asegurarMinimo(maximo);
        };
    }
}
