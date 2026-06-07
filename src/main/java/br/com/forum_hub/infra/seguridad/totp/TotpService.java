package br.com.forum_hub.infra.seguridad.totp;

import br.com.forum_hub.domain.usuario.Usuario;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import org.springframework.stereotype.Service;
import dev.samstevens.totp.code.CodeGenerator;
import dev.samstevens.totp.code.CodeVerifier;
import dev.samstevens.totp.code.DefaultCodeGenerator;
import dev.samstevens.totp.code.DefaultCodeVerifier;
import dev.samstevens.totp.time.SystemTimeProvider;
import dev.samstevens.totp.time.TimeProvider;


@Service
public class TotpService {

    public String generarSecreto(){
        var generadorSecreto = new DefaultSecretGenerator();
        return generadorSecreto.generate();
    }

    public String generarCodigoQrUrl(Usuario usuario){
        String issuer = "Forum%20Hub";
        return String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s",
                issuer, usuario.getUsername(), usuario.getSecreto(), issuer);
    }

    public boolean verificarCodigo(String secreto, String codigoDigitado){
        TimeProvider timeProvider = new SystemTimeProvider();
        CodeGenerator codeGenerator = new DefaultCodeGenerator();
        CodeVerifier verifier = new DefaultCodeVerifier(codeGenerator, timeProvider);

        return verifier.isValidCode(secreto, codigoDigitado);
    }
}
