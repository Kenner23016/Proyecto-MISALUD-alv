package io.github.kenner23016.misalud.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "medicos",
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
public class Medico {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_medico")
    public int idMedico;

    @ColumnInfo(name = "id_usuario")
    public int idUsuario;

    @ColumnInfo(name = "especialidad")
    public String especialidad;

    public Medico() {
    }

    public Medico(int idUsuario, String especialidad) {
        this.idUsuario = idUsuario;
        this.especialidad = especialidad;
    }
}
