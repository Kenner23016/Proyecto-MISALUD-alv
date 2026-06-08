package io.github.kenner23016.misalud.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import io.github.kenner23016.misalud.entities.Usuario;

@Dao
public interface UsuarioDAO {

    @Insert
    long insertar(Usuario usuario);

    @Update
    void actualizar(Usuario usuario);

    @Delete
    void eliminar(Usuario usuario);

    @Query("SELECT * FROM usuarios ORDER BY nombre ASC")
    List<Usuario> obtenerTodos();

    @Query("SELECT * FROM usuarios WHERE id_usuario = :idUsuario LIMIT 1")
    Usuario obtenerPorId(int idUsuario);

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    Usuario buscarPorCorreo(String correo);

    @Query("SELECT * FROM usuarios WHERE correo = :correo AND contrasena = :contrasena LIMIT 1")
    Usuario login(String correo, String contrasena);

    @Query("SELECT * FROM usuarios WHERE rol = :rol ORDER BY nombre ASC")
    List<Usuario> obtenerPorRol(String rol);

    @Query("SELECT COUNT(*) FROM usuarios")
    int contarUsuarios();
}
