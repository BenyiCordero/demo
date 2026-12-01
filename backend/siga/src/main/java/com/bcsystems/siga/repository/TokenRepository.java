package com.bcsystems.siga.repository;

import org.springframework.data.mongodb.repository.Update;
import org.springframework.data.mongodb.repository.Query;
import com.bcsystems.siga.repository.support.SigaRepository;
import com.bcsystems.siga.domain.Token;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TokenRepository extends SigaRepository<Token> {

    Optional<Token> findByTokenHash(String tokenHash);
    Optional<Token> findByRefreshTokenHash(String refreshTokenHash);

    @Query("{ 'personaIdPersona' : ?0, 'isExpired' : false, 'isRevoked' : false }")
    List<Token> findAllValidTokensByPersona(Integer personaId);

    @Query("{ 'idToken' : ?0, 'isRevoked' : false, 'isExpired' : false }")
    @Update("{ '$set' : { 'isRevoked' : true, 'isExpired' : true } }")
    int consumeRefreshToken(Integer id);

    @Query("{ 'personaIdPersona' : ?0, 'isRevoked' : false, 'isExpired' : false }")
    @Update("{ '$set' : { 'isRevoked' : true, 'isExpired' : true } }")
    int revokeAllByPersonaId(Integer personaId);

    @Query("{ 'sessionFamily' : ?0, 'isRevoked' : false, 'isExpired' : false }")
    @Update("{ '$set' : { 'isRevoked' : true, 'isExpired' : true } }")
    int revokeAllBySessionFamily(String family);
}
