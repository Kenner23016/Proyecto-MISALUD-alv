package io.github.kenner23016.misalud.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.concurrent.Executors;

import io.github.kenner23016.misalud.MainActivity;
import io.github.kenner23016.misalud.R;
import io.github.kenner23016.misalud.adapters.CitaAdapter;
import io.github.kenner23016.misalud.data.AppDB;
import io.github.kenner23016.misalud.entities.Cita;
import io.github.kenner23016.misalud.entities.Expediente;
import io.github.kenner23016.misalud.entities.Medico;
import io.github.kenner23016.misalud.entities.Paciente;
import io.github.kenner23016.misalud.models.CitaConDatos;
import io.github.kenner23016.misalud.util.Roles;

public class CitasFragment extends Fragment {
    private AppDB db;
    private MainActivity main;
    private RecyclerView rv;
    private TextView tvSinDatos, btnAgregar;

    public static CitasFragment newInstance() {
        return new CitasFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_citas, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        main = (MainActivity) requireActivity();
        db = AppDB.getInstance(requireContext());
        rv = view.findViewById(R.id.rvCitas);
        tvSinDatos = view.findViewById(R.id.tvSinDatos);
        btnAgregar = view.findViewById(R.id.btnAgregar);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        if (!Roles.PACIENTE.equals(main.getRol())) {
            btnAgregar.setVisibility(View.GONE);
        } else {
            btnAgregar.setVisibility(View.VISIBLE);
            btnAgregar.setOnClickListener(v -> main.abrirFragment(AgendarCitaFragment.newInstance(), true));
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        cargar();
    }

    private void cargar() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<CitaConDatos> lista;
            String rol = main.getRol();
            int idUsuario = main.getIdUsuario();
            if (Roles.PACIENTE.equals(rol)) {
                Paciente p = db.pacienteDAO().obtenerPorUsuario(idUsuario);
                lista = p == null ? java.util.Collections.emptyList() : db.citaDAO().obtenerCitasConDatosPorPaciente(p.idPaciente);
            } else if (Roles.MEDICO.equals(rol)) {
                Medico m = db.medicoDAO().obtenerPorUsuario(idUsuario);
                lista = m == null ? java.util.Collections.emptyList() : db.citaDAO().obtenerCitasConDatosPorMedico(m.idMedico);
            } else {
                lista = db.citaDAO().obtenerCitasConDatos();
            }
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                tvSinDatos.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
                rv.setAdapter(new CitaAdapter(lista, this::abrirAcciones));
            });
        });
    }

    private void abrirAcciones(CitaConDatos cita) {
        if (Roles.PACIENTE.equals(main.getRol())) {
            mostrarDetalleCita(cita);
            return;
        }
        String[] opciones = {
                "Ver detalle",
                "Marcar confirmada",
                "Marcar atendida",
                "Crear/editar expediente",
                "Crear/editar consulta",
                "Eliminar cita"
        };
        new AlertDialog.Builder(requireContext())
                .setTitle("Acciones de cita")
                .setItems(opciones, (d, which) -> {
                    if (which == 0) mostrarDetalleCita(cita);
                    else if (which == 1) cambiarEstado(cita.idCita, Cita.ESTADO_CONFIRMADA);
                    else if (which == 2) cambiarEstado(cita.idCita, Cita.ESTADO_ATENDIDA);
                    else if (which == 3) abrirExpedienteDeCita(cita.idCita);
                    else if (which == 4) abrirConsulta(cita.idCita);
                    else confirmarEliminarCita(cita);
                })
                .show();
    }

    private void mostrarDetalleCita(CitaConDatos cita) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Detalle de cita")
                .setMessage("Paciente: " + safe(cita.paciente) +
                        "\nMédico: " + safe(cita.medico) +
                        "\nEspecialidad: " + safe(cita.especialidad) +
                        "\nFecha: " + safe(cita.fechaHora) +
                        "\nEstado: " + safe(cita.estado) +
                        "\nMotivo: " + safe(cita.motivo))
                .setPositiveButton("OK", null)
                .show();
    }

    private void cambiarEstado(int idCita, String estado) {
        Executors.newSingleThreadExecutor().execute(() -> {
            db.citaDAO().actualizarEstado(idCita, estado);
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                Toast.makeText(requireContext(), "Estado actualizado", Toast.LENGTH_SHORT).show();
                cargar();
            });
        });
    }

    private void abrirExpedienteDeCita(int idCita) {
        Executors.newSingleThreadExecutor().execute(() -> {
            Cita cita = db.citaDAO().obtenerPorId(idCita);
            if (!isAdded() || cita == null) return;
            requireActivity().runOnUiThread(() -> main.abrirFragment(ExpedienteFormFragment.newInstance(cita.idPaciente, -1), true));
        });
    }

    private void abrirConsulta(int idCita) {
        Executors.newSingleThreadExecutor().execute(() -> {
            Cita cita = db.citaDAO().obtenerPorId(idCita);
            if (cita == null) return;
            Expediente expediente = db.expedienteDAO().obtenerPorPaciente(cita.idPaciente);
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                if (expediente == null) {
                    Toast.makeText(requireContext(), "Primero crea el expediente del paciente", Toast.LENGTH_LONG).show();
                    main.abrirFragment(ExpedienteFormFragment.newInstance(cita.idPaciente, -1), true);
                } else {
                    main.abrirFragment(ConsultaFormFragment.newInstance(idCita), true);
                }
            });
        });
    }

    private void confirmarEliminarCita(CitaConDatos cita) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Eliminar cita")
                .setMessage("¿Deseas eliminar esta cita de " + cita.paciente + "?\n\nSi la cita ya tiene una consulta médica registrada, esa consulta también se eliminará por la relación de la base de datos.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Eliminar", (dialog, which) -> eliminarCita(cita.idCita))
                .show();
    }

    private void eliminarCita(int idCita) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                Cita cita = db.citaDAO().obtenerPorId(idCita);
                if (cita != null) db.citaDAO().eliminar(cita);
                if (!isAdded()) return;
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Cita eliminada", Toast.LENGTH_SHORT).show();
                    cargar();
                });
            } catch (Exception ex) {
                if (!isAdded()) return;
                requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "No se pudo eliminar la cita", Toast.LENGTH_LONG).show());
            }
        });
    }

    private String safe(String s) {
        return s == null || s.trim().isEmpty() ? "No registrado" : s;
    }
}
