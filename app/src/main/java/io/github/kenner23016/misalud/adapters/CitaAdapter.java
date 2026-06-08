package io.github.kenner23016.misalud.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import io.github.kenner23016.misalud.R;
import io.github.kenner23016.misalud.models.CitaConDatos;

public class CitaAdapter extends RecyclerView.Adapter<CitaAdapter.CitaVH> {
    public interface OnItemClick { void onClick(CitaConDatos cita); }
    private final List<CitaConDatos> lista;
    private final OnItemClick listener;

    public CitaAdapter(List<CitaConDatos> lista, OnItemClick listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull @Override
    public CitaVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cita, parent, false);
        return new CitaVH(v);
    }

    @Override public void onBindViewHolder(@NonNull CitaVH h, int pos) {
        CitaConDatos c = lista.get(pos);
        h.tvPaciente.setText(c.paciente);
        h.tvMedico.setText(c.medico + " • " + c.especialidad);
        h.tvFecha.setText("Fecha: " + c.fechaHora);
        h.tvEstado.setText(c.estado);
        h.tvMotivo.setText("Motivo: " + c.motivo);
        h.itemView.setOnClickListener(v -> listener.onClick(c));
    }

    @Override public int getItemCount() { return lista.size(); }

    static class CitaVH extends RecyclerView.ViewHolder {
        TextView tvPaciente, tvMedico, tvFecha, tvEstado, tvMotivo;
        CitaVH(@NonNull View itemView) {
            super(itemView);
            tvPaciente = itemView.findViewById(R.id.tvPaciente);
            tvMedico = itemView.findViewById(R.id.tvMedico);
            tvFecha = itemView.findViewById(R.id.tvFecha);
            tvEstado = itemView.findViewById(R.id.tvEstado);
            tvMotivo = itemView.findViewById(R.id.tvMotivo);
        }
    }
}
