package io.github.kenner23016.misalud.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "citas",
        foreignKeys = {
                @ForeignKey(
                        entity = Paciente.class,
                        parentColumns = "id_paciente",
                        childColumns = "id_paciente",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Medico.class,
                        parentColumns = "id_medico",
                        childColumns = "id_medico",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = {"id_paciente"}),
                @Index(value = {"id_medico"})
        }
)
public class Cita {

    public static final String ESTADO_PENDIENTE = "pendiente";
    public static final String ESTADO_CONFIRMADA = "confirmada";
    public static final String ESTADO_ATENDIDA = "atendida";
    public static final String ESTADO_CANCELADA = "cancelada";

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_cita")
    public int idCita;

    @ColumnInfo(name = "id_paciente")
    public int idPaciente;

    @ColumnInfo(name = "id_medico")
    public int idMedico;

    @ColumnInfo(name = "fecha_hora")
    public String fechaHora;

    @ColumnInfo(name = "estado")
    public String estado;

    @ColumnInfo(name = "motivo")
    public String motivo;

    public Cita() {
    }

    public Cita(int idPaciente, int idMedico, String fechaHora, String estado, String motivo) {
        this.idPaciente = idPaciente;
        this.idMedico = idMedico;
        this.fechaHora = fechaHora;
        this.estado = estado;
        this.motivo = motivo;
    }
}
