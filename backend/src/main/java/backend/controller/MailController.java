package backend.controller;

import org.springframework.web.bind.annotation.RestController;

import backend.dto.LoginResponse;
import backend.dto.RequestCorreoCodigo;
import backend.model.Usuario;
import backend.security.JwtService;
import backend.service.EmailService;
import backend.service.VerificacionService;



import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("api/")
public class MailController {

    // Realizo la inyección de dependencias:
    private final EmailService emailService;
    private final VerificacionService verificacionService;
    private final JwtService jwtService;

    public MailController(EmailService emailService, VerificacionService verificacionService, JwtService jwtService) {
        this.emailService = emailService;
        this.verificacionService = verificacionService;
        this.jwtService = jwtService;
    }

    // Método para enviar el correo con el código correspondiente:

    // Esta es una funcion solamente de prueba para corroborar la conexion a nivel
    // smtp.
    @GetMapping("correo")
    public String probarEnvio(@RequestParam String para) {
        emailService.enviarTest(para, "Llegó el laburo", "Felicidades entraste al laburo!!");
        return "Correo enviado con exito" + para;
    }

    // Endpoint para enviar validar el código dado por el usuario:
    @PostMapping("verificar")
    public ResponseEntity<?> verificarCorreo(@RequestBody RequestCorreoCodigo request) {
        Usuario usuario = verificacionService.verificarCodigo(request.getCorreo(), request.getCodigo());
        // Luego genero el JWT para que el usuario acceda a la plataforma sin más:
        String token = jwtService.generarToken(usuario);
        // Simplemente envío un mensaje informativo.
        return ResponseEntity.ok(new LoginResponse(
                token,
                usuario.getNombreUsuarios(),
                usuario.getCorreo(),
                usuario.getExperiencia() != null ? usuario.getExperiencia() : 0));
    }
    //Luego el frontend decidirá donde alojar el token.


}
