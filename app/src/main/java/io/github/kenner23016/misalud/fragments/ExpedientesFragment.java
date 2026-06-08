package io.github.kenner23016.misalud.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

import io.github.kenner23016.misalud.MainActivity;
import io.github.kenner23016.misalud.R;
import io.github.kenner23016.misalud.adapters.ExpedienteAdapter;
import io.github.kenner23016.misalud.data.AppDB;
import io.github.kenner23016.misalud.entities.Expediente;
import io.github.kenner23016.misalud.entities.Paciente;
import io.github.kenner23016.misalud.models.CitaConDatos;
import io.github.kenner23016.misalud.models.ConsultaConDatos;
import io.github.kenner23016.misalud.models.ExpedienteConPaciente;
import io.github.kenner23016.misalud.util.Roles;

public class ExpedientesFragment extends Fragment {
    private AppDB db;
    private MainActivity main;
    private RecyclerView rv;
    private TextView tvSinDatos, btnAgregar;

    public static ExpedientesFragment newInstance() {
        return new ExpedientesFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_expedientes, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        main = (MainActivity) requireActivity();
        db = AppDB.getInstance(requireContext());
        rv = view.findViewById(R.id.rvExpedientes);
        tvSinDatos = view.findViewById(R.id.tvSinDatos);
        btnAgregar = view.findViewById(R.id.btnAgregar);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        if (Roles.PACIENTE.equals(main.getRol())) {
            btnAgregar.setVisibility(View.GONE);
        } else {
            btnAgregar.setVisibility(View.VISIBLE);
            btnAgregar.setOnClickListener(v -> main.abrirFragment(ExpedienteFormFragment.newInstance(-1, -1), true));
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        cargar();
    }

    private void cargar() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<ExpedienteConPaciente> lista = new ArrayList<>();
            if (Roles.PACIENTE.equals(main.getRol())) {
                Paciente p = db.pacienteDAO().obtenerPorUsuario(main.getIdUsuario());
                if (p != null) {
                    for (ExpedienteConPaciente e : db.expedienteDAO().obtenerExpedientesConPaciente()) {
                        if (e.idPaciente == p.idPaciente) lista.add(e);
                    }
                }
            } else {
                lista = db.expedienteDAO().obtenerExpedientesConPaciente();
            }
            List<ExpedienteConPaciente> finalLista = lista;
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                tvSinDatos.setVisibility(finalLista.isEmpty() ? View.VISIBLE : View.GONE);
                rv.setAdapter(new ExpedienteAdapter(finalLista, this::accionExpediente));
            });
        });
    }

    private void accionExpediente(ExpedienteConPaciente e) {
        if (Roles.PACIENTE.equals(main.getRol())) {
            mostrarDetalleExpediente(e);
            return;
        }

        String[] opciones = {"Ver historial clínico", "Editar expediente", "Eliminar expediente"};
        new AlertDialog.Builder(requireContext())
                .setTitle("Acciones de expediente")
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0) mostrarDetalleExpediente(e);
                    else if (which == 1) main.abrirFragment(ExpedienteFormFragment.newInstance(e.idPaciente, e.idExpediente), true);
                    else confirmarEliminarExpediente(e);
                })
                .show();
    }

    private void mostrarDetalleExpediente(ExpedienteConPaciente e) {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<CitaConDatos> citas = db.citaDAO().obtenerCitasConDatosPorPaciente(e.idPaciente);
            List<ConsultaConDatos> consultas = db.consultaMedicaDAO().obtenerConsultasConDatosPorPaciente(e.idPaciente);
            String detalle = construirDetalleExpediente(e, citas, consultas);
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> mostrarDialogoScrollable("Expediente de " + e.paciente, detalle));
        });
    }

    private String construirDetalleExpediente(ExpedienteConPaciente e, List<CitaConDatos> citas, List<ConsultaConDatos> consultas) {
        StringBuilder sb = new StringBuilder();
        sb.append("DATOS DEL PACIENTE\n");
        sb.append("Paciente: ").append(safe(e.paciente)).append("\n");
        sb.append("Fecha de nacimiento: ").append(safe(e.fechaNacimiento)).append("\n\n");

        sb.append("INFORMACIÓN CLÍNICA\n");
        sb.append("Tipo de sangre: ").append(safe(e.tipoSangre)).append("\n");
        sb.append("Alergias: ").append(safe(e.alergias)).append("\n");
        sb.append("Antecedentes: ").append(safe(e.antecedentes)).append("\n");
        sb.append("Observaciones: ").append(safe(e.observaciones)).append("\n\n");

        sb.append("HISTORIAL DE CITAS\n");
        if (citas == null || citas.isEmpty()) {
            sb.append("No hay citas registradas para este paciente.\n");
        } else {
            for (int i = 0; i < citas.size(); i++) {
                CitaConDatos cita = citas.get(i);
                sb.append(i + 1).append(". Fecha: ").append(safe(cita.fechaHora)).append("\n");
                sb.append("   Médico: ").append(safe(cita.medico));
                if (cita.especialidad != null && !cita.especialidad.trim().isEmpty()) {
                    sb.append(" - ").append(cita.especialidad);
                }
                sb.append("\n");
                sb.append("   Estado: ").append(safe(cita.estado)).append("\n");
                sb.append("   Motivo: ").append(safe(cita.motivo)).append("\n\n");
            }
        }

        sb.append("HISTORIAL DE CONSULTAS Y RECETAS\n");
        if (consultas == null || consultas.isEmpty()) {
            sb.append("No hay consultas médicas registradas para este paciente.\n");
        } else {
            for (int i = 0; i < consultas.size(); i++) {
                ConsultaConDatos consulta = consultas.get(i);
                sb.append(i + 1).append(". Fecha: ").append(safe(consulta.fechaHora)).append("\n");
                sb.append("   Médico: ").append(safe(consulta.medico)).append("\n");
                sb.append("   Diagnóstico: ").append(safe(consulta.diagnostico)).append("\n");
                sb.append("   Tratamiento/receta: ").append(safe(consulta.tratamiento)).append("\n");
                sb.append("   Observaciones: ").append(safe(consulta.observaciones)).append("\n\n");
            }
        }
        return sb.toString();
    }

    private void mostrarDialogoScrollable(String titulo, String mensaje) {
        TextView tvMensaje = new TextView(requireContext());
        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        tvMensaje.setPadding(padding, padding, padding, padding);
        tvMensaje.setText(mensaje);
        tvMensaje.setTextSize(15f);
        tvMensaje.setTextColor(getResources().getColor(R.color.ms_text, requireContext().getTheme()));

        ScrollView scrollView = new ScrollView(requireContext());
        scrollView.addView(tvMensaje);

        new AlertDialog.Builder(requireContext())
                .setTitle(titulo)
                .setView(scrollView)
                .setPositiveButton("Cerrar", null)
                .show();
    }

    private void confirmarEliminarExpediente(ExpedienteConPaciente e) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Eliminar expediente")
                .setMessage("¿Deseas eliminar el expediente de " + e.paciente + "?\n\nTambién se eliminarán las consultas médicas asociadas a este expediente. El paciente y sus citas no se eliminarán.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Eliminar", (dialog, which) -> eliminarExpediente(e.idExpediente))
                .show();
    }

    private void eliminarExpediente(int idExpediente) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                Expediente expediente = db.expedienteDAO().obtenerPorId(idExpediente);
                if (expediente != null) db.expedienteDAO().eliminar(expediente);
                if (!isAdded()) return;
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Expediente eliminado", Toast.LENGTH_SHORT).show();
                    cargar();
                });
            } catch (Exception ex) {
                if (!isAdded()) return;
                requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "No se pudo eliminar el expediente", Toast.LENGTH_LONG).show());
            }
        });
    }

    private String safe(String s) {
        return s == null || s.trim().isEmpty() ? "No registrado" : s;
    }
}
