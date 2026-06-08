package io.github.kenner23016.misalud.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import io.github.kenner23016.misalud.entities.Paciente;

@Dao
public interface PacienteDAO {

    @Insert
    long insertar(Paciente paciente);

    @Update
    void actualizar(Paciente paciente);

    @Delete
    void eliminar(Paciente paciente);

    @Query("SELECT p.* FROM pacientes p INNER JOIN usuarios u ON p.id_usuario = u.id_usuario WHERE u.rol = 'paciente' ORDER BY p.nombre ASC")
    List<Paciente> obtenerTodos();

    @Query("SELECT * FROM pacientes WHERE id_paciente = :idPaciente LIMIT 1")
    Paciente obtenerPorId(int idPaciente);

    @Query("SELECT * FROM pacientes WHERE id_usuario = :idUsuario LIMIT 1")
    Paciente obtenerPorUsuario(int idUsuario);

    @Query("DELETE FROM pacientes WHERE id_usuario = :idUsuario")
    void eliminarPorUsuario(int idUsuario);
}
