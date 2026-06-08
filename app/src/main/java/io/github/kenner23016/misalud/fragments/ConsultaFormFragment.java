package io.github.kenner23016.misalud.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.concurrent.Executors;

import io.github.kenner23016.misalud.MainActivity;
import io.github.kenner23016.misalud.R;
import io.github.kenner23016.misalud.data.AppDB;
import io.github.kenner23016.misalud.entities.Cita;
import io.github.kenner23016.misalud.entities.ConsultaMedica;
import io.github.kenner23016.misalud.entities.Expediente;
import io.github.kenner23016.misalud.entities.Medico;
import io.github.kenner23016.misalud.entities.Paciente;
import io.github.kenner23016.misalud.entities.Usuario;
import io.github.kenner23016.misalud.util.ExtraKeys;

public class ConsultaFormFragment extends Fragment {
    private AppDB db;
    private MainActivity main;
    private int idCita;
    private TextView tvDatosCita;
    private EditText edtDiagnostico, edtTratamiento, edtObservaciones;
    private ConsultaMedica consultaActual;
    private Expediente expediente;

    public static ConsultaFormFragment newInstance(int idCita) {
        ConsultaFormFragment fragment = new ConsultaFormFragment();
        Bundle args = new Bundle();
        args.putInt(ExtraKeys.ID_CITA, idCita);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_consulta_form, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        main = (MainActivity) requireActivity();
        db = AppDB.getInstance(requireContext());
        Bundle args = getArguments();
        idCita = args == null ? -1 : args.getInt(ExtraKeys.ID_CITA, -1);
        tvDatosCita = view.findViewById(R.id.tvDatosCita);
        edtDiagnostico = view.findViewById(R.id.edtDiagnostico);
        edtTratamiento = view.findViewById(R.id.edtTratamiento);
        edtObservaciones = view.findViewById(R.id.edtObservaciones);
        Button btnGuardar = view.findViewById(R.id.btnGuardar);
        Button btnCancelar = view.findViewById(R.id.btnCancelar);
        btnGuardar.setOnClickListener(v -> guardar());
        btnCancelar.setOnClickListener(v -> main.volver());
        cargar();
    }

    private void cargar() {
        Executors.newSingleThreadExecutor().execute(() -> {
            Cita cita = db.citaDAO().obtenerPorId(idCita);
            if (cita == null) {
                if (isAdded()) requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Cita no encontrada", Toast.LENGTH_SHORT).show();
                    main.volver();
                });
                return;
            }
            Paciente p = db.pacienteDAO().obtenerPorId(cita.idPaciente);
            Medico m = db.medicoDAO().obtenerPorId(cita.idMedico);
            Usuario uMedico = m == null ? null : db.usuarioDAO().obtenerPorId(m.idUsuario);
            expediente = db.expedienteDAO().obtenerPorPaciente(cita.idPaciente);
            consultaActual = db.consultaMedicaDAO().obtenerPorCita(idCita);
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                tvDatosCita.setText("Paciente: " + (p != null ? p.nombre : "") + "\nMédico: " + (uMedico != null ? uMedico.nombre : "") + "\nFecha: " + cita.fechaHora);
                if (consultaActual != null) {
                    edtDiagnostico.setText(consultaActual.diagnostico);
                    edtTratamiento.setText(consultaActual.tratamiento);
                    edtObservaciones.setText(consultaActual.observaciones);
                }
            });
        });
    }

    private void guardar() {
        String diagnostico = edtDiagnostico.getText().toString().trim();
        String tratamiento = edtTratamiento.getText().toString().trim();
        String observaciones = edtObservaciones.getText().toString().trim();
        if (diagnostico.isEmpty() || tratamiento.isEmpty()) {
            Toast.makeText(requireContext(), "Completa diagnóstico y tratamiento", Toast.LENGTH_SHORT).show();
            return;
        }
        Executors.newSingleThreadExecutor().execute(() -> {
            if (expediente == null) {
                if (isAdded()) requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "Primero crea el expediente del paciente", Toast.LENGTH_LONG).show());
                return;
            }
            if (consultaActual == null) {
                db.consultaMedicaDAO().insertar(new ConsultaMedica(idCita, expediente.idExpediente, diagnostico, tratamiento, observaciones));
            } else {
                consultaActual.diagnostico = diagnostico;
                consultaActual.tratamiento = tratamiento;
                consultaActual.observaciones = observaciones;
                db.consultaMedicaDAO().actualizar(consultaActual);
            }
            db.citaDAO().actualizarEstado(idCita, Cita.ESTADO_ATENDIDA);
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), "Consulta guardada", Toast.LENGTH_SHORT).show();
                main.volver();
            });
        });
    }
}
