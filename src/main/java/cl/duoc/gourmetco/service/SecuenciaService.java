package cl.duoc.gourmetco.service;

import cl.duoc.gourmetco.model.Secuencia;
import java.util.Objects;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

@Service
public class SecuenciaService {
    private final MongoTemplate mongo;
    public SecuenciaService(MongoTemplate mongo) { this.mongo = mongo; }

    private Query productos() {
        return Query.query(Criteria.where("_id").is("productos"));
    }

    // Impide que nuevos IDs colisionen con los productos precargados.
    public void asegurarMinimo(long valor) {
        mongo.upsert(productos(), new Update().max("valor", valor), Secuencia.class);
    }

    // findAndModify + inc es atomico dentro de MongoDB.
    public int siguiente() {
        Secuencia secuencia = mongo.findAndModify(
            productos(),
            new Update().inc("valor", 1L),
            FindAndModifyOptions.options().upsert(true).returnNew(true),
            Secuencia.class
        );
        return Math.toIntExact(Objects.requireNonNull(secuencia).getValor());
    }
}
