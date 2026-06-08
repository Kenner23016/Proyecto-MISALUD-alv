package io.github.kenner23016.misalud.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import io.github.kenner23016.misalud.R;
import io.github.kenner23016.misalud.models.ConsultaConDatos;

public class ConsultaAdapter extends RecyclerView.Adapter<ConsultaAdapter.ConsultaVH> {
    public interface OnItemClick { void onClick(ConsultaConDatos consulta); }
    private final List<ConsultaConDatos> lista;
    private final OnItemClick listener;

    public ConsultaAdapter(List<ConsultaConDatos> lista, OnItemClick listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull @Override
    public ConsultaVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_consulta, parent, false);
        return new ConsultaVH(v);
    }

    @Override public void onBindViewHolder(@NonNull ConsultaVH h, int pos) {
        ConsultaConDatos c = lista.get(pos);
        h.tvPaciente.setText(c.paciente);
        h.tvMedicoFecha.setText(c.medico + " • " + c.fechaHora);
        h.tvDiagnostico.setText("Diagnóstico: " + safe(c.diagnostico));
        h.tvTratamiento.setText("Tratamiento: " + safe(c.tratamiento));
        h.itemView.setOnClickListener(v -> listener.onClick(c));
    }

    private String safe(String s) { return s == null || s.isEmpty() ? "No registrado" : s; }
    @Override public int getItemCount() { return lista.size(); }

    static class ConsultaVH extends RecyclerView.ViewHolder {
        TextView tvPaciente, tvMedicoFecha, tvDiagnostico, tvTratamiento;
        ConsultaVH(@NonNull View itemView) {
            super(itemView);
            tvPaciente = itemView.findViewById(R.id.tvPaciente);
            tvMedicoFecha = itemView.findViewById(R.id.tvMedicoFecha);
            tvDiagnostico = itemView.findViewById(R.id.tvDiagnostico);
            tvTratamiento = itemView.findViewById(R.id.tvTratamiento);
        }
    }
}
