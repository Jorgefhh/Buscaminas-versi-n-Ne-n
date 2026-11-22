package backend.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import backend.model.Usuario;
import backend.model.Verificacion;
import backend.repository.UsuarioRepository;
import backend.repository.VerificacionRepository;

@Service
public class VerificacionService {

    private final VerificacionRepository verificacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    // Ahora realizo la inyección de dependecias por el constructor.

    public VerificacionService(VerificacionRepository verificacionRepository, UsuarioRepository usuarioRepository,
            EmailService emailService, PasswordEncoder passwordEncoder) {
        this.verificacionRepository = verificacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    public void enviarCodigoVerificacion(Usuario usuario) {
        SecureRandom random = new SecureRandom();
        int numero = 100000 + random.nextInt(900000);
        String codigoPlano = String.valueOf(numero);

        // Guardar el codigo en la base de datos a traves de una operación hash.
        Verificacion verif = new Verificacion();
        verif.setIdUsuario(usuario.getIdUsuarios());
        verif.setCodeHash(passwordEncoder.encode(codigoPlano));
        verif.setFechaCreacion(LocalDateTime.now());

        // Ahora creamos la expiración del mismo:
        verif.setFechaExpiracion(LocalDateTime.now().plusMinutes(15)); // Defino 15 min de duración.
        verif.setIntentos(0);
        verif.setUsado(false);

        // Finalmente guardo todo en la base de datos usando el valor de repository:
        verificacionRepository.save(verif);

        // A continuación envío la información al usuario:
        emailService.enviarCodigo(usuario.getCorreo(), codigoPlano);

    }

    // VALIDACIÓN DEL CÓDIGO:
    public Usuario verificarCodigo(String correo, String codigoIngresado) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException("No existe ningun usuario registrado con este correo."));
        Verificacion verif = verificacionRepository.findUltimoCodigoActivo(usuario.getIdUsuarios())
                .orElseThrow(() -> new RuntimeException("No hay codigos de verificacion pendientes."));
        // Compración de expiración:
        if (LocalDateTime.now().isAfter(verif.getFechaExpiracion())) {
            throw new RuntimeException("El código ha expirado. Solicita uno nuevo.");
        }

        // Comprobar limite de intentos: (evitar fuerza bruta)
        if (verif.getIntentos() >= 3) {
            verif.setUsado(true);
            verificacionRepository.save(verif);
            throw new RuntimeException("Demasiados intentos fallidos. Solicita un nuevo código.");
        }

        // Si todo sale bien recién analizo el hash.
        // Comparación del hash:

        if (!passwordEncoder.matches(codigoIngresado, verif.getCodeHash())) {
            verif.setIntentos(verif.getIntentos() + 1);
            verificacionRepository.save(verif);
            throw new RuntimeException("Código incorrecto.");

        }

        // Éxito: marcar código como usado y activar usuario:
        usuario.setCorreoVerificado(true);
        verif.setUsado(true);
        verificacionRepository.save(verif); // Quizás es redundante.

        usuarioRepository.save(usuario);

        return usuario; // Entonrces por diseño nunca retorna falso.
    }

}
