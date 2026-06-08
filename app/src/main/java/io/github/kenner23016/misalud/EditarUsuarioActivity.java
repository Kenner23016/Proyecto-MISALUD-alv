package io.github.kenner23016.misalud;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.concurrent.Executors;

import io.github.kenner23016.misalud.data.AppDB;
import io.github.kenner23016.misalud.entities.Medico;
import io.github.kenner23016.misalud.entities.Paciente;
import io.github.kenner23016.misalud.entities.Usuario;
import io.github.kenner23016.misalud.util.AvatarUtils;
import io.github.kenner23016.misalud.util.Roles;

public class EditarUsuarioActivity extends AppCompatActivity {
    public static final String EXTRA_ID_USUARIO_OBJETIVO = "extra_id_usuario_objetivo";
    public static final String EXTRA_ID_USUARIO_ACTUAL = "extra_id_usuario_actual";
    public static final String EXTRA_MODO_ADMIN = "extra_modo_admin";

    private static final int REQ_SELECCIONAR_IMAGEN = 6101;

    private final String[] valoresRoles = {Roles.PACIENTE, Roles.MEDICO, Roles.ADMIN};
    private final String[] etiquetasRoles = {"Paciente", "Médico", "Administrador"};

    private AppDB db;
    private int idUsuarioObjetivo;
    private int idUsuarioActual;
    private boolean modoAdmin;
    private Usuario usuarioActualizado;

    private ShapeableImageView imgAvatarPrincipal;
    private ShapeableImageView[] avatarViews;
    private EditText edtNombre, edtCorreo, edtContrasena, edtFechaNacimiento, edtEspecialidad;
    private Spinner spinnerRol;
    private TextView tvRolAyuda;
    private LinearLayout layoutPaciente, layoutMedico;
    private Button btnGuardar, btnCancelar, btnEliminar, btnSeleccionarFoto;

    private String avatarSeleccionado = AvatarUtils.defaultAvatar();
    private String originalNombre = "";
    private String originalCorreo = "";
    private String originalContrasena = "";
    private String originalRol = Roles.PACIENTE;
    private String originalFechaNacimiento = "";
    private String originalEspecialidad = "";
    private String originalAvatar = AvatarUtils.defaultAvatar();
    private boolean datosCargados = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_usuario);

        db = AppDB.getInstance(this);
        idUsuarioObjetivo = getIntent().getIntExtra(EXTRA_ID_USUARIO_OBJETIVO, -1);
        idUsuarioActual = getIntent().getIntExtra(EXTRA_ID_USUARIO_ACTUAL, -1);
        modoAdmin = getIntent().getBooleanExtra(EXTRA_MODO_ADMIN, false);

        if (idUsuarioObjetivo <= 0) {
            Toast.makeText(this, "No se encontró el usuario a editar", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        enlazarVistas();
        configurarToolbar();
        configurarRoles();
        configurarAvatares();
        configurarBotones();
        cargarUsuario();
    }

    private void enlazarVistas() {
        imgAvatarPrincipal = findViewById(R.id.imgAvatarPrincipal);
        edtNombre = findViewById(R.id.edtEditarNombre);
        edtCorreo = findViewById(R.id.edtEditarCorreo);
        edtContrasena = findViewById(R.id.edtEditarContrasena);
        edtFechaNacimiento = findViewById(R.id.edtEditarFechaNacimiento);
        edtEspecialidad = findViewById(R.id.edtEditarEspecialidad);
        spinnerRol = findViewById(R.id.spinnerRol);
        tvRolAyuda = findViewById(R.id.tvRolAyuda);
        layoutPaciente = findViewById(R.id.layoutPaciente);
        layoutMedico = findViewById(R.id.layoutMedico);
        btnGuardar = findViewById(R.id.btnGuardarUsuario);
        btnCancelar = findViewById(R.id.btnCancelarUsuario);
        btnEliminar = findViewById(R.id.btnEliminarUsuario);
        btnSeleccionarFoto = findViewById(R.id.btnSeleccionarFoto);

        avatarViews = new ShapeableImageView[]{
                findViewById(R.id.imgAvatar1),
                findViewById(R.id.imgAvatar2),
                findViewById(R.id.imgAvatar3),
                findViewById(R.id.imgAvatar4),
                findViewById(R.id.imgAvatar5)
        };
    }

    private void configurarToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.topAppBarEditarUsuario);
        toolbar.setNavigationOnClickListener(v -> intentarSalir());
    }

    private void configurarRoles() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, etiquetasRoles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRol.setAdapter(adapter);
        spinnerRol.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                mostrarCamposSegunRol(valoresRoles[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                mostrarCamposSegunRol(Roles.PACIENTE);
            }
        });
    }

    private void configurarAvatares() {
        String[] avatares = AvatarUtils.basicAvatars();
        for (int i = 0; i < avatarViews.length; i++) {
            final String avatar = avatares[i];
            avatarViews[i].setOnClickListener(v -> seleccionarAvatar(avatar));
        }
        imgAvatarPrincipal.setOnClickListener(v -> abrirGaleria());
        btnSeleccionarFoto.setOnClickListener(v -> abrirGaleria());
    }

    private void configurarBotones() {
        btnGuardar.setOnClickListener(v -> guardarCambios());
        btnCancelar.setOnClickListener(v -> intentarSalir());
        btnEliminar.setOnClickListener(v -> confirmarEliminacion());
    }

    private void cargarUsuario() {
        Executors.newSingleThreadExecutor().execute(() -> {
            Usuario usuario = db.usuarioDAO().obtenerPorId(idUsuarioObjetivo);
            if (usuario == null) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "El usuario ya no existe", Toast.LENGTH_SHORT).show();
                    finish();
                });
                return;
            }

            Paciente paciente = db.pacienteDAO().obtenerPorUsuario(idUsuarioObjetivo);
            Medico medico = db.medicoDAO().obtenerPorUsuario(idUsuarioObjetivo);

            runOnUiThread(() -> pintarUsuario(usuario, paciente, medico));
        });
    }

    private void pintarUsuario(Usuario usuario, Paciente paciente, Medico medico) {
        usuarioActualizado = usuario;
        originalNombre = valor(usuario.nombre);
        originalCorreo = valor(usuario.correo);
        originalContrasena = valor(usuario.contrasena);
        originalRol = valor(usuario.rol).isEmpty() ? Roles.PACIENTE : usuario.rol;
        originalAvatar = valor(usuario.avatar).isEmpty() ? AvatarUtils.defaultAvatar() : usuario.avatar;
        originalFechaNacimiento = paciente != null ? valor(paciente.fechaNacimiento) : "";
        originalEspecialidad = medico != null ? valor(medico.especialidad) : "";
        avatarSeleccionado = originalAvatar;

        edtNombre.setText(originalNombre);
        edtCorreo.setText(originalCorreo);
        edtContrasena.setText(originalContrasena);
        edtFechaNacimiento.setText(originalFechaNacimiento);
        edtEspecialidad.setText(originalEspecialidad);
        spinnerRol.setSelection(posicionRol(originalRol));

        boolean puedeCambiarRol = modoAdmin && idUsuarioObjetivo != idUsuarioActual;
        spinnerRol.setEnabled(puedeCambiarRol);
        tvRolAyuda.setText(puedeCambiarRol
                ? "Como administrador, podés cambiar el rol de este usuario."
                : "El rol propio no se puede cambiar desde este formulario.");

        boolean puedeEliminar = modoAdmin && idUsuarioObjetivo != idUsuarioActual && !Roles.ADMIN.equals(originalRol);
        btnEliminar.setVisibility(puedeEliminar ? View.VISIBLE : View.GONE);

        AvatarUtils.setAvatar(imgAvatarPrincipal, avatarSeleccionado);
        marcarAvatarSeleccionado();
        mostrarCamposSegunRol(originalRol);
        datosCargados = true;
    }

    private void seleccionarAvatar(String avatar) {
        avatarSeleccionado = avatar;
        AvatarUtils.setAvatar(imgAvatarPrincipal, avatarSeleccionado);
        marcarAvatarSeleccionado();
    }

    private void marcarAvatarSeleccionado() {
        String[] avatares = AvatarUtils.basicAvatars();
        for (int i = 0; i < avatarViews.length; i++) {
            avatarViews[i].setBackgroundResource(avatares[i].equals(avatarSeleccionado)
                    ? R.drawable.bg_avatar_selected
                    : R.drawable.bg_avatar_choice);
        }
    }

    private void abrirGaleria() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try {
            startActivityForResult(intent, REQ_SELECCIONAR_IMAGEN);
        } catch (Exception e) {
            Toast.makeText(this, "No se pudo abrir el selector de imágenes", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_SELECCIONAR_IMAGEN && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) {
                // Algunos proveedores no entregan permiso persistente; aun así se intenta mostrar la imagen.
            }
            avatarSeleccionado = AvatarUtils.toUriValue(uri);
            AvatarUtils.setAvatar(imgAvatarPrincipal, avatarSeleccionado);
            marcarAvatarSeleccionado();
        }
    }

    private void mostrarCamposSegunRol(String rol) {
        layoutPaciente.setVisibility(Roles.PACIENTE.equals(rol) ? View.VISIBLE : View.GONE);
        layoutMedico.setVisibility(Roles.MEDICO.equals(rol) ? View.VISIBLE : View.GONE);
    }

    private void guardarCambios() {
        if (!datosCargados || usuarioActualizado == null) return;

        String nombre = edtNombre.getText().toString().trim();
        String correo = edtCorreo.getText().toString().trim();
        String contrasena = edtContrasena.getText().toString().trim();
        String rol = obtenerRolSeleccionado();
        String fechaNacimiento = edtFechaNacimiento.getText().toString().trim();
        String especialidad = edtEspecialidad.getText().toString().trim();

        if (nombre.isEmpty() || correo.isEmpty() || contrasena.isEmpty()) {
            Toast.makeText(this, "Completa nombre, correo y contraseña", Toast.LENGTH_SHORT).show();
            return;
        }
        if (Roles.MEDICO.equals(rol) && especialidad.isEmpty()) {
            Toast.makeText(this, "Ingresa la especialidad del médico", Toast.LENGTH_SHORT).show();
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            Usuario duplicado = db.usuarioDAO().buscarPorCorreo(correo);
            if (duplicado != null && duplicado.idUsuario != idUsuarioObjetivo) {
                runOnUiThread(() -> Toast.makeText(this, "Ese correo ya pertenece a otro usuario", Toast.LENGTH_SHORT).show());
                return;
            }

            Usuario usuario = db.usuarioDAO().obtenerPorId(idUsuarioObjetivo);
            if (usuario == null) {
                runOnUiThread(() -> Toast.makeText(this, "El usuario ya no existe", Toast.LENGTH_SHORT).show());
                return;
            }

            usuario.nombre = nombre;
            usuario.correo = correo;
            usuario.contrasena = contrasena;
            usuario.rol = rol;
            usuario.avatar = avatarSeleccionado;
            db.usuarioDAO().actualizar(usuario);

            aplicarDatosEspecificos(rol, nombre, fechaNacimiento, especialidad);

            runOnUiThread(() -> {
                datosCargados = false;
                originalNombre = nombre;
                originalCorreo = correo;
                originalContrasena = contrasena;
                originalRol = rol;
                originalFechaNacimiento = fechaNacimiento;
                originalEspecialidad = especialidad;
                originalAvatar = avatarSeleccionado;
                Toast.makeText(this, "Información actualizada", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            });
        });
    }

    private void aplicarDatosEspecificos(String rol, String nombre, String fechaNacimiento, String especialidad) {
        if (Roles.PACIENTE.equals(rol)) {
            Paciente paciente = db.pacienteDAO().obtenerPorUsuario(idUsuarioObjetivo);
            if (paciente == null) {
                db.pacienteDAO().insertar(new Paciente(idUsuarioObjetivo, nombre, fechaNacimiento));
            } else {
                paciente.nombre = nombre;
                paciente.fechaNacimiento = fechaNacimiento;
                db.pacienteDAO().actualizar(paciente);
            }
        }

        if (Roles.MEDICO.equals(rol)) {
            Medico medico = db.medicoDAO().obtenerPorUsuario(idUsuarioObjetivo);
            if (medico == null) {
                db.medicoDAO().insertar(new Medico(idUsuarioObjetivo, especialidad));
            } else {
                medico.especialidad = especialidad;
                db.medicoDAO().actualizar(medico);
            }
        }
    }

    private void confirmarEliminacion() {
        if (!datosCargados || usuarioActualizado == null) return;
        new AlertDialog.Builder(this)
                .setTitle("Eliminar usuario")
                .setMessage("Esta acción eliminará el usuario y sus datos asociados. ¿Deseás continuar?")
                .setPositiveButton("Eliminar", (dialog, which) -> eliminarUsuario())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarUsuario() {
        Executors.newSingleThreadExecutor().execute(() -> {
            Usuario usuario = db.usuarioDAO().obtenerPorId(idUsuarioObjetivo);
            if (usuario != null && idUsuarioObjetivo != idUsuarioActual && !Roles.ADMIN.equals(usuario.rol)) {
                db.usuarioDAO().eliminar(usuario);
            }
            runOnUiThread(() -> {
                Toast.makeText(this, "Usuario eliminado", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            });
        });
    }

    private String obtenerRolSeleccionado() {
        int pos = spinnerRol.getSelectedItemPosition();
        if (pos < 0 || pos >= valoresRoles.length) return Roles.PACIENTE;
        return valoresRoles[pos];
    }

    private int posicionRol(String rol) {
        for (int i = 0; i < valoresRoles.length; i++) {
            if (valoresRoles[i].equals(rol)) return i;
        }
        return 0;
    }

    private void intentarSalir() {
        if (hayCambiosSinGuardar()) {
            new AlertDialog.Builder(this)
                    .setTitle("Cambios sin guardar")
                    .setMessage("Modificaste información y todavía no la guardaste. ¿Querés salir sin guardar?")
                    .setPositiveButton("Salir sin guardar", (dialog, which) -> finish())
                    .setNegativeButton("Seguir editando", null)
                    .show();
        } else {
            finish();
        }
    }

    private boolean hayCambiosSinGuardar() {
        if (!datosCargados) return false;
        return !originalNombre.equals(edtNombre.getText().toString().trim())
                || !originalCorreo.equals(edtCorreo.getText().toString().trim())
                || !originalContrasena.equals(edtContrasena.getText().toString().trim())
                || !originalRol.equals(obtenerRolSeleccionado())
                || !originalFechaNacimiento.equals(edtFechaNacimiento.getText().toString().trim())
                || !originalEspecialidad.equals(edtEspecialidad.getText().toString().trim())
                || !originalAvatar.equals(avatarSeleccionado);
    }

    @Override
    public void onBackPressed() {
        intentarSalir();
    }

    private String valor(String texto) {
        return texto == null ? "" : texto;
    }
}
