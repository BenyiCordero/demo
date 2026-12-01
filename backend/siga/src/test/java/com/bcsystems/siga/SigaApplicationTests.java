package com.bcsystems.siga;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;

/** Verifica que el contexto arranca. Usa una base temporal para no tocar la base real. */
@SpringBootTest(properties = {
        "spring.mongodb.uri=${test.mongodb.uri:mongodb://127.0.0.1:27018/siga-test-contexto?replicaSet=rs0&directConnection=true}",
        "application.security.jwt.secret-key=dGVzdC10ZXN0LXRlc3QtdGVzdC10ZXN0LXRlc3QtdGVzdC10ZXN0LXRlc3Q="
})
class SigaApplicationTests {

    @AfterAll
    static void borrar(@Autowired MongoTemplate mongo) {
        mongo.getDb().drop();
    }

    @Test
    void contextLoads() {
    }
}
