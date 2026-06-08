package io.github.kenner23016.misalud.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import io.github.kenner23016.misalud.entities.Medico;

@Dao
public interface MedicoDAO {

    @Insert
    long insertar(Medico medico);

    @Update
    void actualizar(Medico medico);

    @Delete
    void eliminar(Medico medico);

    @Query("SELECT m.* FROM medicos m INNER JOIN usuarios u ON m.id_usuario = u.id_usuario WHERE u.rol = 'medico' ORDER BY m.especialidad ASC")
    List<Medico> obtenerTodos();

    @Query("SELECT * FROM medicos WHERE id_medico = :idMedico LIMIT 1")
    Medico obtenerPorId(int idMedico);

    @Query("SELECT * FROM medicos WHERE id_usuario = :idUsuario LIMIT 1")
    Medico obtenerPorUsuario(int idUsuario);

    @Query("DELETE FROM medicos WHERE id_usuario = :idUsuario")
    void eliminarPorUsuario(int idUsuario);
}
