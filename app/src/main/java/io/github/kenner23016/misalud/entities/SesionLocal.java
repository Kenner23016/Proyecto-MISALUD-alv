package io.github.kenner23016.misalud.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "sesion_local",
        foreignKeys = {
                @ForeignKey(
                        entity = Usuario.class,
                        parentColumns = "id_usuario",
                        childColumns = "id_usuario",
                        onDelete = ForeignKey.SET_NULL
                )
        },
        indices = {
                @Index(value = {"id_usuario"})
        }
)
public class SesionLocal {

    @PrimaryKey
    @ColumnInfo(name = "id_sesion")
    public int idSesion = 1;

    @ColumnInfo(name = "id_usuario")
    public Integer idUsuario;

    @ColumnInfo(name = "rol")
    public String rol;

    @ColumnInfo(name = "fecha_inicio")
    public String fechaInicio;

    @ColumnInfo(name = "activa")
    public boolean activa;

    public SesionLocal() {
    }

    public SesionLocal(Integer idUsuario, String rol, String fechaInicio, boolean activa) {
        this.idSesion = 1;
        this.idUsuario = idUsuario;
        this.rol = rol;
        this.fechaInicio = fechaInicio;
        this.activa = activa;
    }
}
