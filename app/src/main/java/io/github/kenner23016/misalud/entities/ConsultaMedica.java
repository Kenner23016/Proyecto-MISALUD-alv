package io.github.kenner23016.misalud.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "consultas_medicas",
        foreignKeys = {
                @ForeignKey(
                        entity = Cita.class,
                        parentColumns = "id_cita",
                        childColumns = "id_cita",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Expediente.class,
                        parentColumns = "id_expediente",
                        childColumns = "id_expediente",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = {"id_cita"}, unique = true),
                @Index(value = {"id_expediente"})
        }
)
public class ConsultaMedica {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_consulta")
    public int idConsulta;

    @ColumnInfo(name = "id_cita")
    public int idCita;

    @ColumnInfo(name = "id_expediente")
    public int idExpediente;

    @ColumnInfo(name = "diagnostico")
    public String diagnostico;

    @ColumnInfo(name = "tratamiento")
    public String tratamiento;

    @ColumnInfo(name = "observaciones")
    public String observaciones;

    public ConsultaMedica() {
    }

    public ConsultaMedica(int idCita, int idExpediente, String diagnostico, String tratamiento, String observaciones) {
        this.idCita = idCita;
        this.idExpediente = idExpediente;
        this.diagnostico = diagnostico;
        this.tratamiento = tratamiento;
        this.observaciones = observaciones;
    }
}
