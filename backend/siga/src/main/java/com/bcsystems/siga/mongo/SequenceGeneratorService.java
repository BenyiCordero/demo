package com.bcsystems.siga.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.stereotype.Service;

import static com.mongodb.client.model.Filters.eq;

/**
 * Generador de secuencias enteras sobre la colección {@code counters}
 * (documento {@code {_id: <secuencia>, seq: <último valor>}}).
 * <p>
 * Usa el driver directamente, <b>fuera de cualquier transacción</b>: así no se serializan
 * las transacciones concurrentes sobre el contador ni se revierte el incremento en un rollback
 * (puede haber huecos en la numeración, igual que con AUTO_INCREMENT de MySQL).
 */
@Service
public class SequenceGeneratorService {

    static final String COLLECTION = "counters";

    private final MongoDatabaseFactory dbFactory;

    public SequenceGeneratorService(MongoDatabaseFactory dbFactory) {
        this.dbFactory = dbFactory;
    }

    /** Siguiente valor de la secuencia (empieza en 1). Atómico. */
    public int next(String sequence) {
        Document updated = counters().findOneAndUpdate(
                eq("_id", sequence),
                Updates.inc("seq", 1),
                new FindOneAndUpdateOptions().upsert(true).returnDocument(ReturnDocument.AFTER));
        return updated.getInteger("seq");
    }

    /**
     * Garantiza que el contador sea al menos {@code value} (para que el siguiente sea {@code value + 1}).
     * Pensado para la migración de datos: tras importar con IDs originales, llamar con max(id).
     */
    public void ensureAtLeast(String sequence, int value) {
        counters().updateOne(eq("_id", sequence), Updates.max("seq", value),
                new com.mongodb.client.model.UpdateOptions().upsert(true));
    }

    private MongoCollection<Document> counters() {
        // getMongoDatabase() no está ligado a la sesión/transacción en curso.
        return dbFactory.getMongoDatabase().getCollection(COLLECTION);
    }
}
