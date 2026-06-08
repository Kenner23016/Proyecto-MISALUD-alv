package io.github.kenner23016.misalud;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.concurrent.Executors;

import io.github.kenner23016.misalud.data.AppDB;
import io.github.kenner23016.misalud.entities.Usuario;
import io.github.kenner23016.misalud.fragments.CitasFragment;
import io.github.kenner23016.misalud.fragments.ConsultasFragment;
import io.github.kenner23016.misalud.fragments.ExpedientesFragment;
import io.github.kenner23016.misalud.fragments.HomeFragment;
import io.github.kenner23016.misalud.fragments.RegistroFragment;
import io.github.kenner23016.misalud.fragments.UsuariosFragment;
import io.github.kenner23016.misalud.util.AvatarUtils;
import io.github.kenner23016.misalud.util.ExtraKeys;
import io.github.kenner23016.misalud.util.Roles;

public class MainActivity extends AppCompatActivity {
    private int idUsuario;
    private String rol;
    private DrawerLayout drawerLayout;
    private MaterialToolbar topAppBar;
    private NavigationView navigationView;
    private BottomNavigationView bottomNavigation;
    private boolean navigationReady = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawerLayout);
        topAppBar = findViewById(R.id.topAppBar);
        navigationView = findViewById(R.id.navigationView);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        String modo = getIntent().getStringExtra(ExtraKeys.MODO);
        if (ExtraKeys.MODO_REGISTRO.equals(modo)) {
            abrirModoRegistro(savedInstanceState);
            return;
        }

        idUsuario = getIntent().getIntExtra(ExtraKeys.ID_USUARIO, -1);
        rol = getIntent().getStringExtra(ExtraKeys.ROL);
        if (rol == null) rol = Roles.PACIENTE;

        configurarToolbar();
        configurarBottomNavigation();
        configurarNavigationView();
        actualizarCabeceraNavigationView();

        if (savedInstanceState == null) {
            seleccionarInicio();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (idUsuario > 0 && navigationView != null) {
            actualizarCabeceraNavigationView();
        }
    }

    private void abrirModoRegistro(Bundle savedInstanceState) {
        idUsuario = -1;
        rol = Roles.PACIENTE;
        navigationReady = false;
        bottomNavigation.setVisibility(View.GONE);
        topAppBar.setVisibility(View.GONE);
        navigationView.setVisibility(View.GONE);
        drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);

        if (savedInstanceState == null) {
            cambiarFragment(new RegistroFragment(), false);
        }
    }

    private void configurarToolbar() {
        topAppBar.setTitle("MiSalud");
        topAppBar.setNavigationOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
    }

    private void configurarBottomNavigation() {
        bottomNavigation.getMenu().clear();
        if (Roles.ADMIN.equals(rol)) {
            bottomNavigation.inflateMenu(R.menu.menu_admin);
        } else if (Roles.MEDICO.equals(rol)) {
            bottomNavigation.inflateMenu(R.menu.menu_medico);
        } else {
            bottomNavigation.inflateMenu(R.menu.menu_paciente);
        }

        navigationReady = true;
        bottomNavigation.setOnItemSelectedListener(item -> abrirPorMenu(item.getItemId()));
    }

    private void configurarNavigationView() {
        navigationView.getMenu().clear();
        if (Roles.ADMIN.equals(rol)) {
            navigationView.inflateMenu(R.menu.menu_drawer_admin);
        } else if (Roles.MEDICO.equals(rol)) {
            navigationView.inflateMenu(R.menu.menu_drawer_medico);
        } else {
            navigationView.inflateMenu(R.menu.menu_drawer_paciente);
        }

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            drawerLayout.closeDrawer(GravityCompat.START);

            if (id == R.id.nav_logout) {
                cerrarSesion();
                return true;
            }

            seleccionarMenu(id);
            return true;
        });
    }

    private void actualizarCabeceraNavigationView() {
        View header = navigationView.getHeaderView(0);
        TextView tvHeaderUsuario = header.findViewById(R.id.tvHeaderUsuario);
        TextView tvHeaderRol = header.findViewById(R.id.tvHeaderRol);
        ShapeableImageView imgHeaderAvatar = header.findViewById(R.id.imgHeaderAvatar);
        View layoutHeaderAvatar = header.findViewById(R.id.layoutHeaderAvatar);
        View layoutHeaderInfo = header.findViewById(R.id.layoutHeaderInfo);

        View.OnClickListener abrirPerfil = v -> abrirEditorPerfilPropio();
        imgHeaderAvatar.setOnClickListener(abrirPerfil);
        layoutHeaderAvatar.setOnClickListener(abrirPerfil);
        layoutHeaderInfo.setOnClickListener(abrirPerfil);

        tvHeaderRol.setText("Rol: " + obtenerNombreRol(rol));
        tvHeaderUsuario.setText("Usuario activo");
        AvatarUtils.setAvatar(imgHeaderAvatar, AvatarUtils.defaultAvatar());

        Executors.newSingleThreadExecutor().execute(() -> {
            Usuario usuario = AppDB.getInstance(this).usuarioDAO().obtenerPorId(idUsuario);
            if (usuario == null) {
                AppDB.getInstance(this).sesionDAO().cerrarSesion();
                runOnUiThread(this::cerrarYVolverLogin);
                return;
            }
            runOnUiThread(() -> {
                tvHeaderUsuario.setText(usuario.nombre);
                tvHeaderRol.setText("Rol: " + obtenerNombreRol(usuario.rol));
                AvatarUtils.setAvatar(imgHeaderAvatar, usuario.avatar);
            });
        });
    }

    private void abrirEditorPerfilPropio() {
        Intent intent = new Intent(this, EditarUsuarioActivity.class);
        intent.putExtra(EditarUsuarioActivity.EXTRA_ID_USUARIO_OBJETIVO, idUsuario);
        intent.putExtra(EditarUsuarioActivity.EXTRA_ID_USUARIO_ACTUAL, idUsuario);
        intent.putExtra(EditarUsuarioActivity.EXTRA_MODO_ADMIN, false);
        startActivity(intent);
    }

    private String obtenerNombreRol(String rol) {
        if (Roles.ADMIN.equals(rol)) return "Administrador";
        if (Roles.MEDICO.equals(rol)) return "Médico";
        return "Paciente";
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public String getRol() {
        return rol;
    }

    public void seleccionarInicio() {
        seleccionarMenu(R.id.nav_inicio);
    }

    public void seleccionarUsuarios() {
        seleccionarMenu(R.id.nav_usuarios);
    }

    public void seleccionarCitas() {
        seleccionarMenu(R.id.nav_citas);
    }

    public void seleccionarExpedientes() {
        seleccionarMenu(Roles.PACIENTE.equals(rol) ? R.id.nav_expediente : R.id.nav_expedientes);
    }

    public void seleccionarConsultas() {
        seleccionarMenu(R.id.nav_consultas);
    }

    public void abrirFragment(Fragment fragment, boolean agregarAlHistorial) {
        cambiarFragment(fragment, agregarAlHistorial);
    }

    public void volver() {
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        } else {
            seleccionarInicio();
        }
    }

    public void cerrarSesion() {
        Executors.newSingleThreadExecutor().execute(() -> {
            AppDB.getInstance(this).sesionDAO().cerrarSesion();
            runOnUiThread(this::cerrarYVolverLogin);
        });
    }

    public void cerrarYVolverLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void seleccionarMenu(int idMenu) {
        if (!navigationReady || bottomNavigation.getMenu().findItem(idMenu) == null) return;
        if (bottomNavigation.getSelectedItemId() == idMenu) {
            abrirPorMenu(idMenu);
        } else {
            bottomNavigation.setSelectedItemId(idMenu);
        }
    }

    private boolean abrirPorMenu(int id) {
        marcarItemDrawer(id);
        actualizarTituloToolbar(id);

        if (id == R.id.nav_inicio) {
            cambiarFragment(HomeFragment.newInstance(), false);
            return true;
        } else if (id == R.id.nav_usuarios) {
            cambiarFragment(UsuariosFragment.newInstance(), false);
            return true;
        } else if (id == R.id.nav_citas) {
            cambiarFragment(CitasFragment.newInstance(), false);
            return true;
        } else if (id == R.id.nav_expedientes || id == R.id.nav_expediente) {
            cambiarFragment(ExpedientesFragment.newInstance(), false);
            return true;
        } else if (id == R.id.nav_consultas) {
            cambiarFragment(ConsultasFragment.newInstance(), false);
            return true;
        }
        return false;
    }

    private void marcarItemDrawer(int id) {
        if (navigationView != null && navigationView.getMenu().findItem(id) != null) {
            navigationView.setCheckedItem(id);
        }
    }

    private void actualizarTituloToolbar(int id) {
        if (topAppBar == null) return;
        android.view.MenuItem item = navigationView.getMenu().findItem(id);
        if (item == null) item = bottomNavigation.getMenu().findItem(id);
        topAppBar.setTitle(item != null ? item.getTitle() : "MiSalud");
    }

    private void cambiarFragment(Fragment fragment, boolean agregarAlHistorial) {
        androidx.fragment.app.FragmentManager fragmentManager = getSupportFragmentManager();
        if (!agregarAlHistorial) {
            fragmentManager.popBackStackImmediate(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
        }

        androidx.fragment.app.FragmentTransaction transaction = fragmentManager
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment);
        if (agregarAlHistorial) {
            transaction.addToBackStack(null);
        }
        transaction.commit();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
