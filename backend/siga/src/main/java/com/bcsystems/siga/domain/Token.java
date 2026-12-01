package com.bcsystems.siga.domain;

import com.bcsystems.siga.mongo.RefValue;
import com.bcsystems.siga.mongo.AutoIncrement;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import com.bcsystems.siga.domain.en.TokenType;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("token")
public class Token {

    @Id
    private String id;

    @AutoIncrement
    @Indexed(unique = true)
    private Integer idToken;

    @Indexed(unique = true, sparse = true)
    private String tokenHash;

    @Transient
    private String token;

    @Indexed(unique = true, sparse = true)
    private String refreshTokenHash;

    @Transient
    private String refreshToken;


    private String sessionFamily;

    private Boolean isRevoked;
    private Boolean isExpired;

    @Builder.Default
    private TokenType type = TokenType.BEARER;

    @DBRef(lazy = true)
    private Persona persona;

    /** Vencimiento del refresh token; Mongo borra el documento 1 día después (índice TTL). */
    @Indexed(expireAfter = "1d")
    private java.time.Instant expiraEn;

    // --- Desnormalizados (ver @RefValue): permiten consultar por id a través de @DBRef ---
    @RefValue("persona.idPersona")
    @Indexed
    private Integer personaIdPersona;
}
