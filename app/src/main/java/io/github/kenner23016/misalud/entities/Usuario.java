package io.github.kenner23016.misalud.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "usuarios",
        indices = {
                @Index(value = {"correo"}, unique = true)
        }
)
public class Usuario {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_usuario")
    public int idUsuario;

    @ColumnInfo(name = "nombre")
    public String nombre;

    @ColumnInfo(name = "correo")
    public String correo;

    @ColumnInfo(name = "contrasena")
    public String contrasena;

    /** Roles permitidos: admin, medico, paciente */
    @ColumnInfo(name = "rol")
    public String rol;

    /** Avatar local seleccionado o URI persistente de una foto del dispositivo. */
    @ColumnInfo(name = "avatar")
    public String avatar;

    public Usuario() {
    }

    public Usuario(String nombre, String correo, String contrasena, String rol) {
        this(nombre, correo, contrasena, rol, "avatar_1");
    }

    public Usuario(String nombre, String correo, String contrasena, String rol, String avatar) {
        this.nombre = nombre;
        this.correo = correo;
        this.contrasena = contrasena;
        this.rol = rol;
        this.avatar = avatar;
    }
}
