package io.github.kenner23016.misalud.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import io.github.kenner23016.misalud.dao.CitaDAO;
import io.github.kenner23016.misalud.dao.ConsultaMedicaDAO;
import io.github.kenner23016.misalud.dao.ExpedienteDAO;
import io.github.kenner23016.misalud.dao.MedicoDAO;
import io.github.kenner23016.misalud.dao.PacienteDAO;
import io.github.kenner23016.misalud.dao.SesionDAO;
import io.github.kenner23016.misalud.dao.UsuarioDAO;
import io.github.kenner23016.misalud.entities.Cita;
import io.github.kenner23016.misalud.entities.ConsultaMedica;
import io.github.kenner23016.misalud.entities.Expediente;
import io.github.kenner23016.misalud.entities.Medico;
import io.github.kenner23016.misalud.entities.Paciente;
import io.github.kenner23016.misalud.entities.SesionLocal;
import io.github.kenner23016.misalud.entities.Usuario;

@Database(
        entities = {
                Usuario.class,
                Paciente.class,
                Medico.class,
                Expediente.class,
                Cita.class,
                ConsultaMedica.class,
                SesionLocal.class
        },
        version = 2,
        exportSchema = false
)
public abstract class AppDB extends RoomDatabase {

    private static volatile AppDB instancia;

    public abstract UsuarioDAO usuarioDAO();
    public abstract PacienteDAO pacienteDAO();
    public abstract MedicoDAO medicoDAO();
    public abstract ExpedienteDAO expedienteDAO();
    public abstract CitaDAO citaDAO();
    public abstract ConsultaMedicaDAO consultaMedicaDAO();
    public abstract SesionDAO sesionDAO();

    public static AppDB getInstance(Context context) {
        if (instancia == null) {
            synchronized (AppDB.class) {
                if (instancia == null) {
                    instancia = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDB.class,
                                    "misalud_db"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instancia;
    }
}
