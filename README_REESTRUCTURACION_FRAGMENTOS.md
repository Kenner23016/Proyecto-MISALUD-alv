# Reestructuración a Activity general + Fragments

Se reorganizó la aplicación para evitar inconsistencias entre pantallas y manejar la navegación desde un solo contenedor.

## Estructura principal

Ahora el proyecto usa solo dos Activities declaradas en el `AndroidManifest.xml`:

- `LoginActivity`: inicio de sesión y acceso al registro.
- `MainActivity`: Activity general con `FragmentContainerView` y `BottomNavigationView`.

Las pantallas internas pasaron a Fragments:

- `HomeFragment`
- `UsuariosFragment`
- `CitasFragment`
- `AgendarCitaFragment`
- `ExpedientesFragment`
- `ExpedienteFormFragment`
- `ConsultasFragment`
- `ConsultaFormFragment`
- `RegistroFragment`

## Navegación

`MainActivity` centraliza la navegación con:

- `FragmentContainerView` para cargar las vistas.
- `BottomNavigationView` persistente según el rol del usuario.
- Back stack para formularios, por ejemplo: agendar cita, expediente y consulta.

## Roles

El menú inferior se adapta al rol:

- Admin: inicio, usuarios, citas, expedientes y consultas.
- Médico: inicio, citas asignadas, expedientes y consultas.
- Paciente: inicio, mis citas, mi expediente y mis consultas.

## Datos locales

No se agregó SharedPreferences. La sesión y los datos siguen guardándose mediante Room, como se solicitó.

## Layouts

Los layouts internos fueron renombrados de `activity_*` a `fragment_*` para que la estructura sea más coherente con la nueva arquitectura.
