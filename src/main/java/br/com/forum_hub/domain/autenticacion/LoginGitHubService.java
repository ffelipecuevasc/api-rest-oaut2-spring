package br.com.forum_hub.domain.autenticacion;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class LoginGitHubService {

    @Value("${github.oauth.client.secret}")
    private String clientSecret;

    @Value("${github.oauth.client.id}")
    private String clientId;

    private final String redirectUri = "http://localhost:8080/login/github/autorizado";
    private final RestClient restClient;

    public LoginGitHubService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    public String generarUrl() {
        return "https://github.com/login/oauth/authorize" +
                "?client_id=" + clientId +
                "&redirect_uri=" + redirectUri +
                "&scope=read:user,user:email";
    }

    private String obtenerToken(String code) {
        var body = Map.of(
                "client_id", clientId,
                "client_secret", clientSecret,
                "code", code,
                "redirect_uri", redirectUri
        );

        var respuesta = this.restClient.post()
                .uri("https://github.com/login/oauth/access_token")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

        return respuesta.get("access_token").toString();
    }

    public String obtenerEmail(String code){
        var token = this.obtenerToken(code);
        var headers = new HttpHeaders();
        headers.setBearerAuth(token);

        var respuesta = this.restClient.get()
                .uri("https://api.github.com/user/emails")
                .accept(MediaType.APPLICATION_JSON)
                .headers(h -> h.setBearerAuth(token))
                .retrieve()
                .body(DatosEmail[].class);

        if(respuesta != null){
            for(DatosEmail d : respuesta){
                if(d.primary() && d.verified()){
                    return d.email();
                }
            }
        }

        return null;
    }
}