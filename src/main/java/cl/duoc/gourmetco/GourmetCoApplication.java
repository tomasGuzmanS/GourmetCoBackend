package cl.duoc.gourmetco;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(
    title = "Gourmet & Co - API REST",
    description = "Primera etapa: catalogo persistido en MongoDB con CRUD y Swagger.",
    version = "1.0"))
public class GourmetCoApplication {
    public static void main(String[] args) {
        SpringApplication.run(GourmetCoApplication.class, args);
    }
}
