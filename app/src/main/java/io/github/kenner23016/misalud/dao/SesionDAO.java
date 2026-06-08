package io.github.kenner23016.misalud.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import io.github.kenner23016.misalud.entities.SesionLocal;

@Dao
public interface SesionDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void guardarSesion(SesionLocal sesionLocal);

    @Query("SELECT * FROM sesion_local WHERE id_sesion = 1 LIMIT 1")
    SesionLocal obtenerSesion();

    @Query("UPDATE sesion_local SET activa = 0, id_usuario = NULL, rol = NULL, fecha_inicio = NULL WHERE id_sesion = 1")
    void cerrarSesion();
}
