# Base de datos local - MiSalud

Esta versión del proyecto agrega la capa de datos local con SQLite + Room para la app de citas médicas y expediente médico.

## Tablas principales

1. `usuarios`
   - Guarda credenciales y rol: `admin`, `medico`, `paciente`.

2. `pacientes`
   - Perfil de paciente asociado a un usuario.
   - Relación 1 a 1 con `usuarios` mediante `id_usuario`.

3. `medicos`
   - Perfil de médico asociado a un usuario.
   - Relación 1 a 1 con `usuarios` mediante `id_usuario`.

4. `expedientes`
   - Expediente clínico único por paciente.
   - Relación 1 a 1 con `pacientes` mediante `id_paciente`.

5. `citas`
   - Citas agendadas por un paciente con un médico.
   - Relación N a 1 con `pacientes` y N a 1 con `medicos`.

6. `consultas_medicas`
   - Resultado médico de una cita atendida.
   - Relación 1 a 0..1 con `citas` mediante `id_cita` único.
   - Relación N a 1 con `expedientes`.

7. `sesion_local`
   - Sustituye SharedPreferences para guardar la sesión activa en base de datos.

## Paquetes agregados

- `entities`: clases Room Entity.
- `dao`: interfaces DAO con operaciones CRUD y consultas por rol.
- `data`: clase `AppDB` y datos iniciales de prueba.
- `models`: POJOs para resultados de consultas con JOIN.
- `util`: constantes de roles.

## Usuarios iniciales de prueba

La clase `DatabaseSeeder` crea estos usuarios si la base está vacía:

- Admin: `admin@misalud.com` / `1234`
- Médico: `medico@misalud.com` / `1234`
- Paciente: `paciente@misalud.com` / `1234`

## Recomendación de flujo

- Login: consultar `usuarioDAO().login(correo, contrasena)`.
- Según `usuario.rol`, abrir la pantalla correspondiente.
- Paciente: crear citas y ver expediente/consultas.
- Médico: ver citas asignadas, crear/actualizar expediente y registrar consulta médica.
- Admin: gestionar usuarios, médicos, pacientes y catálogos.
