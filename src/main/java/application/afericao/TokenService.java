package application.afericao;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;

@Service
public class TokenService {

    // 🔐 Chave secreta e nome do emissor podem vir do application.properties
    @Value("${jwt.secret:123456789}")
    private String tokenKey;

    @Value("${jwt.issuer:Afericoes API}")
    private String issuer;

    /**
     * Define o tempo de expiração do token (2 horas).
     */
    private Instant expirationDate() {
        return LocalDateTime.now()
                .plusHours(2)
                .toInstant(ZoneOffset.of("-03:00"));
    }

    /**
     * Gera um token JWT para o usuário autenticado.
     */
    public String generateToken(Usuario usuario) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(this.tokenKey);

            return JWT.create()
                    .withIssuer(this.issuer)
                    .withSubject(usuario.getNomeDeUsuario())
                    .withExpiresAt(this.expirationDate())
                    .sign(algorithm);

        } catch (JWTCreationException exception) {
            throw new RuntimeException("❌ Erro ao gerar o token: " + exception.getMessage());
        }
    }

    /**
     * Extrai o "subject" (usuário) de um token válido.
     */
    public String getSubject(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(this.tokenKey);
            return JWT.require(algorithm)
                    .withIssuer(this.issuer)
                    .build()
                    .verify(token)
                    .getSubject();

        } catch (JWTVerificationException exception) {
            throw new RuntimeException("❌ Token inválido ou expirado: " + exception.getMessage());
        }
    }
}
