package backend.repository;

import java.util.Optional;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import backend.model.Verificacion;

public interface VerificacionRepository extends CrudRepository<Verificacion, Integer> {
    // Obtiene el último código generado no usado para este usuario
    @Query("SELECT * FROM Verificacion WHERE Usuarios_idUsuarios = :idUsuario AND usado = FALSE ORDER BY fecha_creacion DESC LIMIT 1")
    Optional<Verificacion> findUltimoCodigoActivo(@Param("idUsuario") Integer idUsuario);
}
