package io.github.kenner23016.misalud.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.concurrent.Executors;

import io.github.kenner23016.misalud.EditarUsuarioActivity;
import io.github.kenner23016.misalud.MainActivity;
import io.github.kenner23016.misalud.R;
import io.github.kenner23016.misalud.adapters.UsuarioAdapter;
import io.github.kenner23016.misalud.data.AppDB;
import io.github.kenner23016.misalud.entities.Usuario;
import io.github.kenner23016.misalud.util.Roles;

public class UsuariosFragment extends Fragment {
    private AppDB db;
    private RecyclerView rv;
    private TextView tvSinDatos;

    public static UsuariosFragment newInstance() {
        return new UsuariosFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_usuarios, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AppDB.getInstance(requireContext());
        rv = view.findViewById(R.id.rvUsuarios);
        tvSinDatos = view.findViewById(R.id.tvSinDatos);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
    }

    @Override
    public void onResume() {
        super.onResume();
        cargar();
    }

    private void cargar() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Usuario> lista = db.usuarioDAO().obtenerTodos();
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                tvSinDatos.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
                rv.setAdapter(new UsuarioAdapter(lista, this::abrirEditorAdmin));
            });
        });
    }

    private void abrirEditorAdmin(Usuario usuario) {
        if (!(requireActivity() instanceof MainActivity)) return;
        MainActivity mainActivity = (MainActivity) requireActivity();
        if (!Roles.ADMIN.equals(mainActivity.getRol())) return;

        Intent intent = new Intent(requireContext(), EditarUsuarioActivity.class);
        intent.putExtra(EditarUsuarioActivity.EXTRA_ID_USUARIO_OBJETIVO, usuario.idUsuario);
        intent.putExtra(EditarUsuarioActivity.EXTRA_ID_USUARIO_ACTUAL, mainActivity.getIdUsuario());
        intent.putExtra(EditarUsuarioActivity.EXTRA_MODO_ADMIN, true);
        startActivity(intent);
    }
}
