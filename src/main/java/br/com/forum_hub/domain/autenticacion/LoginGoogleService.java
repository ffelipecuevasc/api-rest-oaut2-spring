package br.com.forum_hub.domain.autenticacion;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import com.auth0.jwt.JWT;

import java.util.Map;

@Service
public class LoginGoogleService {

    @Value("${google.oauth.client.secret}")
    private String clientSecret;

    @Value("${google.oauth.client.id}")
    private String clientId;

    private final String redirectUri = "http://localhost:8080/login/google/autorizado";
    private final RestClient restClient;

    public LoginGoogleService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    public String generarUrl() {
        return "https://accounts.google.com/o/oauth2/v2/auth" +
                "?client_id=" + clientId +
                "&redirect_uri=" + redirectUri +
                "&response_type=code" +
                "&scope=https://www.googleapis.com/auth/userinfo.email";
    }

    private String obtenerToken(String code) {
        var body = new LinkedMultiValueMap<String, String>();
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("code", code);
        body.add("redirect_uri", redirectUri);
        body.add("grant_type", "authorization_code");

        var respuesta = this.restClient.post()
                .uri("https://oauth2.googleapis.com/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .accept(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

        return respuesta.get("id_token").toString();
    }

    public String obtenerEmail(String code){
        var idToken = this.obtenerToken(code);
        System.out.println("ID Token = " + idToken);

        var jwtDecodificado = JWT.decode(idToken);
        System.out.println("Declaraciones devueltas por Google: " + jwtDecodificado.getClaims());

        return jwtDecodificado.getClaim("email").asString();
    }
}