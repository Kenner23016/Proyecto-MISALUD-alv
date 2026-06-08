# MiSalud - Interfaz y navegación inicial

Esta versión conserva la base Room generada previamente y agrega la interfaz principal del proyecto.

## Usuarios de prueba

- Admin: admin@misalud.com / 1234
- Médico: medico@misalud.com / 1234
- Paciente: paciente@misalud.com / 1234

## Pantallas agregadas

- LoginActivity
- RegistroActivity
- PacienteHomeActivity
- MedicoHomeActivity
- AdminHomeActivity
- CitasActivity
- AgendarCitaActivity
- ExpedientesActivity
- ExpedienteFormActivity
- ConsultasActivity
- ConsultaFormActivity
- UsuariosActivity

## Flujo principal

Paciente:
- Inicia sesión.
- Agenda citas.
- Ve sus citas, expediente y consultas.

Médico:
- Ve citas asignadas.
- Crea o actualiza expedientes.
- Registra consultas médicas.

Admin:
- Ve usuarios, citas, expedientes y consultas.

## Nota

No se usa SharedPreferences. La sesión se guarda en la tabla `sesion_local`, siguiendo la indicación de manejar todo con base de datos local.
