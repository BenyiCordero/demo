package com.bcsystems.siga.config;

import com.bcsystems.siga.repository.support.SigaMongoRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

/**
 * Configuración de MongoDB. Requiere replica set para soportar transacciones
 * (los @Transactional de los servicios dependen de {@link MongoTransactionManager}).
 */
@Configuration
@EnableMongoRepositories(basePackages = "com.bcsystems.siga.repository", repositoryBaseClass = SigaMongoRepository.class)
@EnableMongoAuditing
public class MongoConfig {

    @Bean
    MongoTransactionManager transactionManager(MongoDatabaseFactory dbFactory) {
        return new MongoTransactionManager(dbFactory);
    }
}
