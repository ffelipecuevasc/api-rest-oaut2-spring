package br.com.forum_hub.domain.autenticacion;

import br.com.forum_hub.domain.usuario.Usuario;
import br.com.forum_hub.infra.exception.ReglaDeNegocioException;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class TokenService {
    public String generarToken(Usuario usuario){
        try {
            Algorithm algorithm = Algorithm.HMAC256("12345678");
            return JWT.create()
                    .withIssuer("Forum Hub")
                    .withSubject(usuario.getUsername())
                    .withExpiresAt(expiracion(30))
                    .sign(algorithm);
        } catch (JWTCreationException exception){
            throw new ReglaDeNegocioException("¡Error al generar el token JWT de acceso!");
        }
    }

    public String generarRefreshToken(Usuario usuario) {
        try {
            Algorithm algorithm = Algorithm.HMAC256("12345678");
            return JWT.create()
                    .withIssuer("Forum Hub")
                    .withSubject(usuario.getId().toString())
                    .withExpiresAt(expiracion(120))
                    .sign(algorithm);
        } catch (JWTCreationException exception){
            throw new ReglaDeNegocioException("¡Error al generar el token JWT de actualización!");
        }
    }

    public String verificarToken(String token){
        DecodedJWT decodedJWT;
        try {
            Algorithm algorithm = Algorithm.HMAC256("12345678");
            JWTVerifier verifier = JWT.require(algorithm)
                    .withIssuer("Forum Hub")
                    .build();

            decodedJWT = verifier.verify(token);
            return decodedJWT.getSubject();
        } catch (JWTVerificationException exception){
            throw new ReglaDeNegocioException("¡Error al verificar el token JWT de acceso!");
        }
    }

    private Instant expiracion(Integer minutos) {
        return LocalDateTime.now().plusMinutes(minutos).toInstant(ZoneOffset.of("-03:00"));
    }
}