package io.github.kenner23016.misalud.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "pacientes",
        foreignKeys = {
                @ForeignKey(
                        entity = Usuario.class,
                        parentColumns = "id_usuario",
                        childColumns = "id_usuario",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = {"id_usuario"}, unique = true)
        }
)
public class Paciente {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_paciente")
    public int idPaciente;

    @ColumnInfo(name = "id_usuario")
    public int idUsuario;

    @ColumnInfo(name = "nombre")
    public String nombre;

    @ColumnInfo(name = "fecha_nacimiento")
    public String fechaNacimiento;

    public Paciente() {
    }

    public Paciente(int idUsuario, String nombre, String fechaNacimiento) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.fechaNacimiento = fechaNacimiento;
    }
}
