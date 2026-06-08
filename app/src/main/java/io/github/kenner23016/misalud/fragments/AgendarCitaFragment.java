package io.github.kenner23016.misalud.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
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
import io.github.kenner23016.misalud.entities.Cita;
import io.github.kenner23016.misalud.entities.Medico;
import io.github.kenner23016.misalud.entities.Paciente;
import io.github.kenner23016.misalud.entities.Usuario;

public class AgendarCitaFragment extends Fragment {
    private AppDB db;
    private MainActivity main;
    private Spinner spMedicos;
    private EditText edtFechaHora, edtMotivo;
    private final List<Medico> medicos = new ArrayList<>();

    public static AgendarCitaFragment newInstance() {
        return new AgendarCitaFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_agendar_cita, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        main = (MainActivity) requireActivity();
        db = AppDB.getInstance(requireContext());
        spMedicos = view.findViewById(R.id.spMedicos);
        edtFechaHora = view.findViewById(R.id.edtFechaHora);
        edtMotivo = view.findViewById(R.id.edtMotivo);
        Button btnGuardar = view.findViewById(R.id.btnGuardar);
        Button btnCancelar = view.findViewById(R.id.btnCancelar);
        btnGuardar.setOnClickListener(v -> guardar());
        btnCancelar.setOnClickListener(v -> main.volver());
        cargarMedicos();
    }

    private void cargarMedicos() {
        Executors.newSingleThreadExecutor().execute(() -> {
            medicos.clear();
            medicos.addAll(db.medicoDAO().obtenerTodos());
            List<String> nombres = new ArrayList<>();
            for (Medico m : medicos) {
                Usuario u = db.usuarioDAO().obtenerPorId(m.idUsuario);
                nombres.add((u != null ? u.nombre : "Médico") + " - " + m.especialidad);
            }
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> spMedicos.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, nombres)));
        });
    }

    private void guardar() {
        String fecha = edtFechaHora.getText().toString().trim();
        String motivo = edtMotivo.getText().toString().trim();
        if (fecha.isEmpty() || motivo.isEmpty()) {
            Toast.makeText(requireContext(), "Completa fecha/hora y motivo", Toast.LENGTH_SHORT).show();
            return;
        }
        int pos = spMedicos.getSelectedItemPosition();
        if (pos < 0 || pos >= medicos.size()) {
            Toast.makeText(requireContext(), "No hay médicos disponibles", Toast.LENGTH_SHORT).show();
            return;
        }
        Executors.newSingleThreadExecutor().execute(() -> {
            Paciente paciente = db.pacienteDAO().obtenerPorUsuario(main.getIdUsuario());
            if (paciente == null) {
                if (isAdded()) requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "Este usuario no tiene perfil de paciente", Toast.LENGTH_LONG).show());
                return;
            }
            db.citaDAO().insertar(new Cita(paciente.idPaciente, medicos.get(pos).idMedico, fecha, Cita.ESTADO_PENDIENTE, motivo));
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), "Cita guardada", Toast.LENGTH_SHORT).show();
                main.volver();
            });
        });
    }
}
