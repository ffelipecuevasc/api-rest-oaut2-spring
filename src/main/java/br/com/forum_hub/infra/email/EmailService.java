package br.com.forum_hub.infra.email;

import br.com.forum_hub.domain.usuario.Usuario;
import br.com.forum_hub.infra.exception.ReglaDeNegocioException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;

@Service
public class EmailService {

    private final JavaMailSender remitenteEmail;
    private static final String EMAIL_ORIGEN = "forumhub@email.com";
    private static final String NOMBRE_REMITENTE = "Forum Hub";

    public static final String URL_SITE = "http://localhost:8080"; //"forumhub.com.br"

    public EmailService(JavaMailSender remitenteEmail) {
        this.remitenteEmail = remitenteEmail;
    }
    @Async
    private void enviarEmail(String emailUsuario, String asunto, String contenido) {
        MimeMessage message = remitenteEmail.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message);

        try {
            helper.setFrom(EMAIL_ORIGEN, NOMBRE_REMITENTE);
            helper.setTo(emailUsuario);
            helper.setSubject(asunto);
            helper.setText(contenido, true);
        } catch(MessagingException | UnsupportedEncodingException e){
            throw new ReglaDeNegocioException("Error al enviar el email");
        }

        remitenteEmail.send(message);
    }

    public void enviarEmailVerificacion(Usuario usuario) {
        String asunto = "Aquí está tu enlace para verificar el email";
        String contenido = generarContenidoEmail("Hola [[name]],<br>"
                + "Por favor haz clic en el enlace de abajo para verificar tu cuenta:<br>"
                + "<h3><a href=\"[[URL]]\" target=\"_self\">VERIFICAR</a></h3>"
                + "Gracias,<br>"
                + "Fórum Hub :).", usuario.getNombreCompleto(), URL_SITE + "/verificar-conta?codigo=" + usuario.getToken());

        enviarEmail(usuario.getUsername(), asunto, contenido);
    }

    private String generarContenidoEmail(String template, String nombre, String url) {
        return template.replace("[[name]]", nombre).replace("[[URL]]", url);
    }
}