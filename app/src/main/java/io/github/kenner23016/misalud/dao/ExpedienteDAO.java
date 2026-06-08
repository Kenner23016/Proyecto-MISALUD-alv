package io.github.kenner23016.misalud.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import io.github.kenner23016.misalud.entities.Expediente;
import io.github.kenner23016.misalud.models.ExpedienteConPaciente;

@Dao
public interface ExpedienteDAO {

    @Insert
    long insertar(Expediente expediente);

    @Update
    void actualizar(Expediente expediente);

    @Delete
    void eliminar(Expediente expediente);

    @Query("SELECT * FROM expedientes ORDER BY id_expediente DESC")
    List<Expediente> obtenerTodos();

    @Query("SELECT * FROM expedientes WHERE id_expediente = :idExpediente LIMIT 1")
    Expediente obtenerPorId(int idExpediente);

    @Query("SELECT * FROM expedientes WHERE id_paciente = :idPaciente LIMIT 1")
    Expediente obtenerPorPaciente(int idPaciente);

    @Query("SELECT e.id_expediente AS idExpediente, " +
            "p.id_paciente AS idPaciente, " +
            "p.nombre AS paciente, " +
            "p.fecha_nacimiento AS fechaNacimiento, " +
            "e.tipo_sangre AS tipoSangre, " +
            "e.alergias AS alergias, " +
            "e.antecedentes AS antecedentes, " +
            "e.observaciones AS observaciones " +
            "FROM expedientes e " +
            "INNER JOIN pacientes p ON e.id_paciente = p.id_paciente " +
            "ORDER BY p.nombre ASC")
    List<ExpedienteConPaciente> obtenerExpedientesConPaciente();
}
