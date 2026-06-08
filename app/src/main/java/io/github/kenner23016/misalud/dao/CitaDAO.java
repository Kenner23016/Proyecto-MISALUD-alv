package io.github.kenner23016.misalud.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import io.github.kenner23016.misalud.entities.Cita;
import io.github.kenner23016.misalud.models.CitaConDatos;

@Dao
public interface CitaDAO {

    @Insert
    long insertar(Cita cita);

    @Update
    void actualizar(Cita cita);

    @Delete
    void eliminar(Cita cita);

    @Query("SELECT * FROM citas ORDER BY fecha_hora DESC")
    List<Cita> obtenerTodas();

    @Query("SELECT * FROM citas WHERE id_cita = :idCita LIMIT 1")
    Cita obtenerPorId(int idCita);

    @Query("SELECT * FROM citas WHERE id_paciente = :idPaciente ORDER BY fecha_hora DESC")
    List<Cita> obtenerPorPaciente(int idPaciente);

    @Query("SELECT * FROM citas WHERE id_medico = :idMedico ORDER BY fecha_hora DESC")
    List<Cita> obtenerPorMedico(int idMedico);

    @Query("UPDATE citas SET estado = :estado WHERE id_cita = :idCita")
    void actualizarEstado(int idCita, String estado);

    @Query("SELECT c.id_cita AS idCita, " +
            "p.nombre AS paciente, " +
            "u.nombre AS medico, " +
            "m.especialidad AS especialidad, " +
            "c.fecha_hora AS fechaHora, " +
            "c.estado AS estado, " +
            "c.motivo AS motivo " +
            "FROM citas c " +
            "INNER JOIN pacientes p ON c.id_paciente = p.id_paciente " +
            "INNER JOIN medicos m ON c.id_medico = m.id_medico " +
            "INNER JOIN usuarios u ON m.id_usuario = u.id_usuario " +
            "ORDER BY c.fecha_hora DESC")
    List<CitaConDatos> obtenerCitasConDatos();

    @Query("SELECT c.id_cita AS idCita, " +
            "p.nombre AS paciente, " +
            "u.nombre AS medico, " +
            "m.especialidad AS especialidad, " +
            "c.fecha_hora AS fechaHora, " +
            "c.estado AS estado, " +
            "c.motivo AS motivo " +
            "FROM citas c " +
            "INNER JOIN pacientes p ON c.id_paciente = p.id_paciente " +
            "INNER JOIN medicos m ON c.id_medico = m.id_medico " +
            "INNER JOIN usuarios u ON m.id_usuario = u.id_usuario " +
            "WHERE c.id_medico = :idMedico " +
            "ORDER BY c.fecha_hora DESC")
    List<CitaConDatos> obtenerCitasConDatosPorMedico(int idMedico);

    @Query("SELECT c.id_cita AS idCita, " +
            "p.nombre AS paciente, " +
            "u.nombre AS medico, " +
            "m.especialidad AS especialidad, " +
            "c.fecha_hora AS fechaHora, " +
            "c.estado AS estado, " +
            "c.motivo AS motivo " +
            "FROM citas c " +
            "INNER JOIN pacientes p ON c.id_paciente = p.id_paciente " +
            "INNER JOIN medicos m ON c.id_medico = m.id_medico " +
            "INNER JOIN usuarios u ON m.id_usuario = u.id_usuario " +
            "WHERE c.id_paciente = :idPaciente " +
            "ORDER BY c.fecha_hora DESC")
    List<CitaConDatos> obtenerCitasConDatosPorPaciente(int idPaciente);
}
