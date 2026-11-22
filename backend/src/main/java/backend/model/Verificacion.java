package backend.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.Getter;
import lombok.Setter;

@Table("Verificacion")
@Getter
@Setter
public class Verificacion {
    @Id
    private Integer id;
    @Column("Usuarios_idUsuarios")
    private Integer idUsuario;
    @Column("code_hash")
    private String codeHash;
    @Column("fecha_expiracion")
    private LocalDateTime fechaExpiracion;
    @Column("intentos")
    private Integer intentos;
    @Column("usado")
    private Boolean usado;
    @Column("fecha_creacion")
    private LocalDateTime fechaCreacion;
}
