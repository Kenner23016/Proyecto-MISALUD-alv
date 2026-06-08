package io.github.kenner23016.misalud.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.concurrent.Executors;

import io.github.kenner23016.misalud.R;
import io.github.kenner23016.misalud.data.AppDB;
import io.github.kenner23016.misalud.entities.Paciente;
import io.github.kenner23016.misalud.entities.Usuario;
import io.github.kenner23016.misalud.util.Roles;

public class RegistroFragment extends Fragment {
    private EditText edtNombre, edtCorreo, edtContrasena, edtFechaNacimiento;
    private AppDB db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_registro, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AppDB.getInstance(requireContext());
        edtNombre = view.findViewById(R.id.edtNombre);
        edtCorreo = view.findViewById(R.id.edtCorreo);
        edtContrasena = view.findViewById(R.id.edtContrasena);
        edtFechaNacimiento = view.findViewById(R.id.edtFechaNacimiento);
        Button btnGuardar = view.findViewById(R.id.btnGuardar);
        Button btnVolver = view.findViewById(R.id.btnVolver);
        btnGuardar.setOnClickListener(v -> guardar());
        btnVolver.setOnClickListener(v -> requireActivity().finish());
    }

    private void guardar() {
        String nombre = edtNombre.getText().toString().trim();
        String correo = edtCorreo.getText().toString().trim();
        String contra = edtContrasena.getText().toString().trim();
        String fecha = edtFechaNacimiento.getText().toString().trim();
        if (nombre.isEmpty() || correo.isEmpty() || contra.isEmpty()) {
            Toast.makeText(requireContext(), "Completa nombre, correo y contraseña", Toast.LENGTH_SHORT).show();
            return;
        }
        Executors.newSingleThreadExecutor().execute(() -> {
            if (db.usuarioDAO().buscarPorCorreo(correo) != null) {
                if (isAdded()) requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "Ese correo ya está registrado", Toast.LENGTH_SHORT).show());
                return;
            }
            long idUsuario = db.usuarioDAO().insertar(new Usuario(nombre, correo, contra, Roles.PACIENTE));
            db.pacienteDAO().insertar(new Paciente((int) idUsuario, nombre, fecha));
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), "Paciente registrado correctamente", Toast.LENGTH_SHORT).show();
                requireActivity().finish();
            });
        });
    }
}
