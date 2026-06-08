package io.github.kenner23016.misalud.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import io.github.kenner23016.misalud.entities.ConsultaMedica;
import io.github.kenner23016.misalud.models.ConsultaConDatos;

@Dao
public interface ConsultaMedicaDAO {

    @Insert
    long insertar(ConsultaMedica consultaMedica);

    @Update
    void actualizar(ConsultaMedica consultaMedica);

    @Delete
    void eliminar(ConsultaMedica consultaMedica);

    @Query("SELECT * FROM consultas_medicas ORDER BY id_consulta DESC")
    List<ConsultaMedica> obtenerTodas();

    @Query("SELECT * FROM consultas_medicas WHERE id_consulta = :idConsulta LIMIT 1")
    ConsultaMedica obtenerPorId(int idConsulta);

    @Query("SELECT * FROM consultas_medicas WHERE id_cita = :idCita LIMIT 1")
    ConsultaMedica obtenerPorCita(int idCita);

    @Query("SELECT * FROM consultas_medicas WHERE id_expediente = :idExpediente ORDER BY id_consulta DESC")
    List<ConsultaMedica> obtenerPorExpediente(int idExpediente);

    @Query("SELECT cm.* FROM consultas_medicas cm " +
            "INNER JOIN expedientes e ON cm.id_expediente = e.id_expediente " +
            "WHERE e.id_paciente = :idPaciente " +
            "ORDER BY cm.id_consulta DESC")
    List<ConsultaMedica> obtenerPorPaciente(int idPaciente);

    @Query("SELECT cm.id_consulta AS idConsulta, " +
            "cm.id_cita AS idCita, " +
            "cm.id_expediente AS idExpediente, " +
            "p.nombre AS paciente, " +
            "u.nombre AS medico, " +
            "c.fecha_hora AS fechaHora, " +
            "cm.diagnostico AS diagnostico, " +
            "cm.tratamiento AS tratamiento, " +
            "cm.observaciones AS observaciones " +
            "FROM consultas_medicas cm " +
            "INNER JOIN citas c ON cm.id_cita = c.id_cita " +
            "INNER JOIN expedientes e ON cm.id_expediente = e.id_expediente " +
            "INNER JOIN pacientes p ON e.id_paciente = p.id_paciente " +
            "INNER JOIN medicos m ON c.id_medico = m.id_medico " +
            "INNER JOIN usuarios u ON m.id_usuario = u.id_usuario " +
            "ORDER BY cm.id_consulta DESC")
    List<ConsultaConDatos> obtenerConsultasConDatos();

    @Query("SELECT cm.id_consulta AS idConsulta, " +
            "cm.id_cita AS idCita, " +
            "cm.id_expediente AS idExpediente, " +
            "p.nombre AS paciente, " +
            "u.nombre AS medico, " +
            "c.fecha_hora AS fechaHora, " +
            "cm.diagnostico AS diagnostico, " +
            "cm.tratamiento AS tratamiento, " +
            "cm.observaciones AS observaciones " +
            "FROM consultas_medicas cm " +
            "INNER JOIN citas c ON cm.id_cita = c.id_cita " +
            "INNER JOIN expedientes e ON cm.id_expediente = e.id_expediente " +
            "INNER JOIN pacientes p ON e.id_paciente = p.id_paciente " +
            "INNER JOIN medicos m ON c.id_medico = m.id_medico " +
            "INNER JOIN usuarios u ON m.id_usuario = u.id_usuario " +
            "WHERE p.id_paciente = :idPaciente " +
            "ORDER BY cm.id_consulta DESC")
    List<ConsultaConDatos> obtenerConsultasConDatosPorPaciente(int idPaciente);

    @Query("SELECT cm.id_consulta AS idConsulta, " +
            "cm.id_cita AS idCita, " +
            "cm.id_expediente AS idExpediente, " +
            "p.nombre AS paciente, " +
            "u.nombre AS medico, " +
            "c.fecha_hora AS fechaHora, " +
            "cm.diagnostico AS diagnostico, " +
            "cm.tratamiento AS tratamiento, " +
            "cm.observaciones AS observaciones " +
            "FROM consultas_medicas cm " +
            "INNER JOIN citas c ON cm.id_cita = c.id_cita " +
            "INNER JOIN expedientes e ON cm.id_expediente = e.id_expediente " +
            "INNER JOIN pacientes p ON e.id_paciente = p.id_paciente " +
            "INNER JOIN medicos m ON c.id_medico = m.id_medico " +
            "INNER JOIN usuarios u ON m.id_usuario = u.id_usuario " +
            "WHERE m.id_medico = :idMedico " +
            "ORDER BY cm.id_consulta DESC")
    List<ConsultaConDatos> obtenerConsultasConDatosPorMedico(int idMedico);

}
