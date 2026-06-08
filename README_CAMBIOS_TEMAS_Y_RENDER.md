# Cambios aplicados en MiSalud

## 1. Corrección del error de render del XML
El error del preview de Android Studio:

`Cannot invoke "java.io.InputStream.available()" because "assetStream" is null`

se corrigió cambiando la fuente global del tema de:

`android:fontFamily = sans`

a:

`android:fontFamily = sans-serif`

El valor `sans` puede provocar problemas en el renderizador del editor visual. `sans-serif` es la familia válida y segura para Android.

Archivos modificados:

- `app/src/main/res/values/themes.xml`
- `app/src/main/res/values-night/themes.xml`

Después de abrir el proyecto en Android Studio, usa:

1. **File > Sync Project with Gradle Files**
2. En el XML: **Build & Refresh** o **Refresh Layout**
3. Si sigue mostrando el error viejo: **File > Invalidate Caches / Restart**

## 2. Implementación de temas claro y oscuro
Se aplicó la lógica solicitada en la guía de temas:

- Paleta de colores en `values/colors.xml`.
- Paleta modo oscuro en `values-night/colors.xml`.
- Tema base `Base.Theme.MiSalud`.
- Tema final `Theme.MiSalud`.
- Estilos globales para:
  - `TextView`
  - `EditText`
  - `Button`
  - `MaterialButton`
  - `BottomNavigationView`

Esto ayuda a que la aplicación mantenga una línea visual consistente en modo claro y modo oscuro.

## 3. Botones con texto más claro
Se reemplazaron los botones flotantes que solo mostraban `+` por etiquetas visibles:

- En citas: `Nueva cita`
- En consultas: `Nueva consulta`
- En expedientes: `Nuevo expediente`

También se agregó `contentDescription`, `clickable` y `focusable` para que sean más claros y accesibles.

Archivos modificados:

- `app/src/main/res/layout/activity_citas.xml`
- `app/src/main/res/layout/activity_consultas.xml`
- `app/src/main/res/layout/activity_expedientes.xml`

## 4. Menú inferior más orientativo
Se ajustaron algunos textos del BottomNavigationView:

- Médico: `Citas asignadas`
- Paciente: `Mis citas`, `Mi expediente`, `Mis consultas`

Archivos modificados:

- `app/src/main/res/menu/menu_medico.xml`
- `app/src/main/res/menu/menu_paciente.xml`
