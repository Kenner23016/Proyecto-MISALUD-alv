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
import io.github.kenner23016.misalud.adapters.ConsultaAdapter;
import io.github.kenner23016.misalud.data.AppDB;
import io.github.kenner23016.misalud.entities.ConsultaMedica;
import io.github.kenner23016.misalud.entities.Medico;
import io.github.kenner23016.misalud.entities.Paciente;
import io.github.kenner23016.misalud.models.ConsultaConDatos;
import io.github.kenner23016.misalud.util.Roles;

public class ConsultasFragment extends Fragment {
    private AppDB db;
    private MainActivity main;
    private RecyclerView rv;
    private TextView tvSinDatos, btnAgregar;

    public static ConsultasFragment newInstance() {
        return new ConsultasFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_consultas, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        main = (MainActivity) requireActivity();
        db = AppDB.getInstance(requireContext());
        rv = view.findViewById(R.id.rvConsultas);
        tvSinDatos = view.findViewById(R.id.tvSinDatos);
        btnAgregar = view.findViewById(R.id.btnAgregar);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        btnAgregar.setVisibility(View.GONE);
    }

    @Override
    public void onResume() {
        super.onResume();
        cargar();
    }

    private void cargar() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<ConsultaConDatos> lista;
            String rol = main.getRol();
            int idUsuario = main.getIdUsuario();
            if (Roles.PACIENTE.equals(rol)) {
                Paciente p = db.pacienteDAO().obtenerPorUsuario(idUsuario);
                lista = p == null ? java.util.Collections.emptyList() : db.consultaMedicaDAO().obtenerConsultasConDatosPorPaciente(p.idPaciente);
            } else if (Roles.MEDICO.equals(rol)) {
                Medico m = db.medicoDAO().obtenerPorUsuario(idUsuario);
                lista = m == null ? java.util.Collections.emptyList() : db.consultaMedicaDAO().obtenerConsultasConDatosPorMedico(m.idMedico);
            } else {
                lista = db.consultaMedicaDAO().obtenerConsultasConDatos();
            }
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                tvSinDatos.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
                rv.setAdapter(new ConsultaAdapter(lista, this::accionConsulta));
            });
        });
    }

    private void accionConsulta(ConsultaConDatos consulta) {
        if (Roles.PACIENTE.equals(main.getRol())) {
            mostrarDetalleConsulta(consulta);
            return;
        }

        String[] opciones = {"Ver detalle", "Editar consulta", "Eliminar consulta"};
        new AlertDialog.Builder(requireContext())
                .setTitle("Acciones de consulta")
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0) mostrarDetalleConsulta(consulta);
                    else if (which == 1) main.abrirFragment(ConsultaFormFragment.newInstance(consulta.idCita), true);
                    else confirmarEliminarConsulta(consulta);
                })
                .show();
    }

    private void mostrarDetalleConsulta(ConsultaConDatos consulta) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Consulta médica")
                .setMessage("Paciente: " + safe(consulta.paciente) +
                        "\nMédico: " + safe(consulta.medico) +
                        "\nFecha: " + safe(consulta.fechaHora) +
                        "\n\nDiagnóstico: " + safe(consulta.diagnostico) +
                        "\nTratamiento/receta: " + safe(consulta.tratamiento) +
                        "\nObservaciones: " + safe(consulta.observaciones))
                .setPositiveButton("OK", null)
                .show();
    }

    private void confirmarEliminarConsulta(ConsultaConDatos consulta) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Eliminar consulta")
                .setMessage("¿Deseas eliminar esta consulta médica de " + consulta.paciente + "?\n\nLa cita relacionada se conservará, pero ya no tendrá diagnóstico ni tratamiento asociado.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Eliminar", (dialog, which) -> eliminarConsulta(consulta.idConsulta))
                .show();
    }

    private void eliminarConsulta(int idConsulta) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                ConsultaMedica consulta = db.consultaMedicaDAO().obtenerPorId(idConsulta);
                if (consulta != null) db.consultaMedicaDAO().eliminar(consulta);
                if (!isAdded()) return;
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Consulta eliminada", Toast.LENGTH_SHORT).show();
                    cargar();
                });
            } catch (Exception ex) {
                if (!isAdded()) return;
                requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "No se pudo eliminar la consulta", Toast.LENGTH_LONG).show());
            }
        });
    }

    private String safe(String s) {
        return s == null || s.trim().isEmpty() ? "No registrado" : s;
    }
}
