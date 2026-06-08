package io.github.kenner23016.misalud.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "expedientes",
        foreignKeys = {
                @ForeignKey(
                        entity = Paciente.class,
                        parentColumns = "id_paciente",
                        childColumns = "id_paciente",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = {"id_paciente"}, unique = true)
        }
)
public class Expediente {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_expediente")
    public int idExpediente;

    @ColumnInfo(name = "id_paciente")
    public int idPaciente;

    @ColumnInfo(name = "tipo_sangre")
    public String tipoSangre;

    @ColumnInfo(name = "alergias")
    public String alergias;

    @ColumnInfo(name = "antecedentes")
    public String antecedentes;

    @ColumnInfo(name = "observaciones")
    public String observaciones;

    public Expediente() {
    }

    public Expediente(int idPaciente, String tipoSangre, String alergias, String antecedentes, String observaciones) {
        this.idPaciente = idPaciente;
        this.tipoSangre = tipoSangre;
        this.alergias = alergias;
        this.antecedentes = antecedentes;
        this.observaciones = observaciones;
    }
}
