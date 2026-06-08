package io.github.kenner23016.misalud.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

import io.github.kenner23016.misalud.MainActivity;
import io.github.kenner23016.misalud.R;
import io.github.kenner23016.misalud.data.AppDB;
import io.github.kenner23016.misalud.entities.Expediente;
import io.github.kenner23016.misalud.entities.Paciente;
import io.github.kenner23016.misalud.util.ExtraKeys;

public class ExpedienteFormFragment extends Fragment {
    private AppDB db;
    private MainActivity main;
    private Spinner spPacientes;
    private TextView tvPaciente;
    private EditText edtTipoSangre, edtAlergias, edtAntecedentes, edtObservaciones;
    private final List<Paciente> pacientes = new ArrayList<>();
    private int idPacienteExtra = -1;
    private int idExpedienteExtra = -1;
    private Expediente expedienteActual;

    public static ExpedienteFormFragment newInstance(int idPaciente, int idExpediente) {
        ExpedienteFormFragment fragment = new ExpedienteFormFragment();
        Bundle args = new Bundle();
        args.putInt(ExtraKeys.ID_PACIENTE, idPaciente);
        args.putInt(ExtraKeys.ID_EXPEDIENTE, idExpediente);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_expediente_form, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        main = (MainActivity) requireActivity();
        db = AppDB.getInstance(requireContext());
        Bundle args = getArguments();
        if (args != null) {
            idPacienteExtra = args.getInt(ExtraKeys.ID_PACIENTE, -1);
            idExpedienteExtra = args.getInt(ExtraKeys.ID_EXPEDIENTE, -1);
        }
        spPacientes = view.findViewById(R.id.spPacientes);
        tvPaciente = view.findViewById(R.id.tvPaciente);
        edtTipoSangre = view.findViewById(R.id.edtTipoSangre);
        edtAlergias = view.findViewById(R.id.edtAlergias);
        edtAntecedentes = view.findViewById(R.id.edtAntecedentes);
        edtObservaciones = view.findViewById(R.id.edtObservaciones);
        Button btnGuardar = view.findViewById(R.id.btnGuardar);
        Button btnCancelar = view.findViewById(R.id.btnCancelar);
        btnGuardar.setOnClickListener(v -> guardar());
        btnCancelar.setOnClickListener(v -> main.volver());
        cargarPacientes();
    }

    private void cargarPacientes() {
        Executors.newSingleThreadExecutor().execute(() -> {
            pacientes.clear();
            pacientes.addAll(db.pacienteDAO().obtenerTodos());
            List<String> nombres = new ArrayList<>();
            int seleccionado = 0;
            for (int i = 0; i < pacientes.size(); i++) {
                Paciente p = pacientes.get(i);
                nombres.add(p.nombre + " - " + p.fechaNacimiento);
                if (p.idPaciente == idPacienteExtra) seleccionado = i;
            }
            if (idExpedienteExtra > 0) expedienteActual = db.expedienteDAO().obtenerPorId(idExpedienteExtra);
            else if (idPacienteExtra > 0) expedienteActual = db.expedienteDAO().obtenerPorPaciente(idPacienteExtra);
            int finalSeleccionado = seleccionado;
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                spPacientes.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, nombres));
                if (!pacientes.isEmpty()) spPacientes.setSelection(finalSeleccionado);
                if (idPacienteExtra > 0 && !pacientes.isEmpty()) {
                    spPacientes.setVisibility(View.GONE);
                    tvPaciente.setText("Paciente: " + pacientes.get(finalSeleccionado).nombre);
                }
                llenarCampos();
            });
        });
    }

    private void llenarCampos() {
        if (expedienteActual == null) return;
        edtTipoSangre.setText(expedienteActual.tipoSangre);
        edtAlergias.setText(expedienteActual.alergias);
        edtAntecedentes.setText(expedienteActual.antecedentes);
        edtObservaciones.setText(expedienteActual.observaciones);
    }

    private void guardar() {
        int pos = spPacientes.getSelectedItemPosition();
        int idPaciente = idPacienteExtra;
        if (idPaciente <= 0) {
            if (pos < 0 || pos >= pacientes.size()) {
                Toast.makeText(requireContext(), "Selecciona un paciente", Toast.LENGTH_SHORT).show();
                return;
            }
            idPaciente = pacientes.get(pos).idPaciente;
        }
        String sangre = edtTipoSangre.getText().toString().trim();
        String alergias = edtAlergias.getText().toString().trim();
        String antecedentes = edtAntecedentes.getText().toString().trim();
        String observaciones = edtObservaciones.getText().toString().trim();
        int finalIdPaciente = idPaciente;
        Executors.newSingleThreadExecutor().execute(() -> {
            Expediente existente = expedienteActual != null ? expedienteActual : db.expedienteDAO().obtenerPorPaciente(finalIdPaciente);
            if (existente == null) {
                db.expedienteDAO().insertar(new Expediente(finalIdPaciente, sangre, alergias, antecedentes, observaciones));
            } else {
                existente.tipoSangre = sangre;
                existente.alergias = alergias;
                existente.antecedentes = antecedentes;
                existente.observaciones = observaciones;
                db.expedienteDAO().actualizar(existente);
            }
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), "Expediente guardado", Toast.LENGTH_SHORT).show();
                main.volver();
            });
        });
    }
}
