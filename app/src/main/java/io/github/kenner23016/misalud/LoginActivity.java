package io.github.kenner23016.misalud;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.Executors;

import io.github.kenner23016.misalud.data.AppDB;
import io.github.kenner23016.misalud.data.DatabaseSeeder;
import io.github.kenner23016.misalud.entities.SesionLocal;
import io.github.kenner23016.misalud.entities.Usuario;
import io.github.kenner23016.misalud.util.ExtraKeys;

public class LoginActivity extends AppCompatActivity {
    private EditText edtCorreo, edtContrasena;
    private AppDB db;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        db = AppDB.getInstance(this);
        DatabaseSeeder.insertarDatosIniciales(this);

        edtCorreo = findViewById(R.id.edtCorreo);
        edtContrasena = findViewById(R.id.edtContrasena);
        Button btnIngresar = findViewById(R.id.btnIngresar);
        Button btnRegistro = findViewById(R.id.btnRegistro);

        btnIngresar.setOnClickListener(v -> login());
        btnRegistro.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra(ExtraKeys.MODO, ExtraKeys.MODO_REGISTRO);
            startActivity(intent);
        });

        revisarSesionGuardada();
    }

    private void revisarSesionGuardada() {
        Executors.newSingleThreadExecutor().execute(() -> {
            SesionLocal sesion = db.sesionDAO().obtenerSesion();

            if (sesion == null || !sesion.activa || sesion.idUsuario == null || sesion.rol == null) {
                return;
            }

            Usuario usuario = db.usuarioDAO().obtenerPorId(sesion.idUsuario);
            if (usuario == null) {
                db.sesionDAO().cerrarSesion();
                return;
            }

            runOnUiThread(() -> abrirPanel(usuario.idUsuario, usuario.rol));
        });
    }

    private void login() {
        String correo = edtCorreo.getText().toString().trim();
        String contra = edtContrasena.getText().toString().trim();
        if (correo.isEmpty() || contra.isEmpty()) {
            Toast.makeText(this, "Ingresa correo y contraseña", Toast.LENGTH_SHORT).show();
            return;
        }
        Executors.newSingleThreadExecutor().execute(() -> {
            Usuario usuario = db.usuarioDAO().login(correo, contra);
            runOnUiThread(() -> {
                if (usuario == null) {
                    Toast.makeText(this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
                } else {
                    guardarSesionYEntrar(usuario);
                }
            });
        });
    }

    private void guardarSesionYEntrar(Usuario usuario) {
        Executors.newSingleThreadExecutor().execute(() -> {
            String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
            db.sesionDAO().guardarSesion(new SesionLocal(usuario.idUsuario, usuario.rol, fecha, true));
            runOnUiThread(() -> abrirPanel(usuario.idUsuario, usuario.rol));
        });
    }

    private void abrirPanel(int idUsuario, String rol) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(ExtraKeys.ID_USUARIO, idUsuario);
        intent.putExtra(ExtraKeys.ROL, rol);
        startActivity(intent);
        finish();
    }
}
