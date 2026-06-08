package io.github.kenner23016.misalud.data;

import android.content.Context;

import java.util.concurrent.Executors;

import io.github.kenner23016.misalud.entities.Cita;
import io.github.kenner23016.misalud.entities.ConsultaMedica;
import io.github.kenner23016.misalud.entities.Expediente;
import io.github.kenner23016.misalud.entities.Medico;
import io.github.kenner23016.misalud.entities.Paciente;
import io.github.kenner23016.misalud.entities.Usuario;
import io.github.kenner23016.misalud.util.Roles;

/** Datos iniciales para pruebas. */
public class DatabaseSeeder {

    public static void insertarDatosIniciales(Context context) {
        Executors.newSingleThreadExecutor().execute(() -> insertarSincrono(context));
    }

    public static void insertarSincrono(Context context) {
        AppDB db = AppDB.getInstance(context);

        Usuario admin = db.usuarioDAO().buscarPorCorreo("admin@misalud.com");
        if (admin == null) {
            db.usuarioDAO().insertar(new Usuario("Administrador", "admin@misalud.com", "1234", Roles.ADMIN));
        }

        Usuario usuarioMedico = db.usuarioDAO().buscarPorCorreo("medico@misalud.com");
        if (usuarioMedico == null) {
            long idMedicoUsuario = db.usuarioDAO().insertar(new Usuario("Dra. Ana López", "medico@misalud.com", "1234", Roles.MEDICO));
            usuarioMedico = db.usuarioDAO().obtenerPorId((int) idMedicoUsuario);
        }
        Medico medico = db.medicoDAO().obtenerPorUsuario(usuarioMedico.idUsuario);
        if (medico == null) {
            long idMedico = db.medicoDAO().insertar(new Medico(usuarioMedico.idUsuario, "Medicina general"));
            medico = db.medicoDAO().obtenerPorId((int) idMedico);
        }

        Usuario usuarioPaciente = db.usuarioDAO().buscarPorCorreo("paciente@misalud.com");
        if (usuarioPaciente == null) {
            long idPacienteUsuario = db.usuarioDAO().insertar(new Usuario("Carlos Pérez", "paciente@misalud.com", "1234", Roles.PACIENTE));
            usuarioPaciente = db.usuarioDAO().obtenerPorId((int) idPacienteUsuario);
        }
        Paciente paciente = db.pacienteDAO().obtenerPorUsuario(usuarioPaciente.idUsuario);
        if (paciente == null) {
            long idPaciente = db.pacienteDAO().insertar(new Paciente(usuarioPaciente.idUsuario, usuarioPaciente.nombre, "01/01/2003"));
            paciente = db.pacienteDAO().obtenerPorId((int) idPaciente);
        }

        Expediente expediente = db.expedienteDAO().obtenerPorPaciente(paciente.idPaciente);
        if (expediente == null) {
            long idExpediente = db.expedienteDAO().insertar(new Expediente(
                    paciente.idPaciente,
                    "O+",
                    "Sin alergias registradas",
                    "Sin antecedentes relevantes",
                    "Expediente inicial de prueba"
            ));
            expediente = db.expedienteDAO().obtenerPorId((int) idExpediente);
        }

        if (db.citaDAO().obtenerTodas().isEmpty()) {
            long idCita = db.citaDAO().insertar(new Cita(
                    paciente.idPaciente,
                    medico.idMedico,
                    "10/06/2026 09:00",
                    Cita.ESTADO_CONFIRMADA,
                    "Dolor de cabeza frecuente"
            ));
            db.consultaMedicaDAO().insertar(new ConsultaMedica(
                    (int) idCita,
                    expediente.idExpediente,
                    "Cefalea tensional probable",
                    "Reposo, hidratación y control de síntomas",
                    "Consulta inicial de demostración"
            ));
        }
    }
}
