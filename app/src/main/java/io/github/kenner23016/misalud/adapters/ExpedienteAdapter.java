package io.github.kenner23016.misalud.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import io.github.kenner23016.misalud.R;
import io.github.kenner23016.misalud.models.ExpedienteConPaciente;

public class ExpedienteAdapter extends RecyclerView.Adapter<ExpedienteAdapter.ExpedienteVH> {
    public interface OnItemClick { void onClick(ExpedienteConPaciente expediente); }
    private final List<ExpedienteConPaciente> lista;
    private final OnItemClick listener;

    public ExpedienteAdapter(List<ExpedienteConPaciente> lista, OnItemClick listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull @Override
    public ExpedienteVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_expediente, parent, false);
        return new ExpedienteVH(v);
    }

    @Override public void onBindViewHolder(@NonNull ExpedienteVH h, int pos) {
        ExpedienteConPaciente e = lista.get(pos);
        h.tvPaciente.setText(e.paciente);
        h.tvNacimiento.setText("Nacimiento: " + e.fechaNacimiento);
        h.tvSangre.setText(e.tipoSangre == null || e.tipoSangre.isEmpty() ? "N/D" : e.tipoSangre);
        h.tvAlergias.setText("Alergias: " + safe(e.alergias));
        h.tvAntecedentes.setText("Antecedentes: " + safe(e.antecedentes));
        h.itemView.setOnClickListener(v -> listener.onClick(e));
    }

    private String safe(String s) { return s == null || s.isEmpty() ? "No registrado" : s; }
    @Override public int getItemCount() { return lista.size(); }

    static class ExpedienteVH extends RecyclerView.ViewHolder {
        TextView tvPaciente, tvNacimiento, tvSangre, tvAlergias, tvAntecedentes;
        ExpedienteVH(@NonNull View itemView) {
            super(itemView);
            tvPaciente = itemView.findViewById(R.id.tvPaciente);
            tvNacimiento = itemView.findViewById(R.id.tvNacimiento);
            tvSangre = itemView.findViewById(R.id.tvSangre);
            tvAlergias = itemView.findViewById(R.id.tvAlergias);
            tvAntecedentes = itemView.findViewById(R.id.tvAntecedentes);
        }
    }
}
