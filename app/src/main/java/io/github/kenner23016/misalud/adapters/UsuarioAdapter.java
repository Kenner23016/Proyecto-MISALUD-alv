package io.github.kenner23016.misalud.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.imageview.ShapeableImageView;

import java.util.List;

import io.github.kenner23016.misalud.R;
import io.github.kenner23016.misalud.entities.Usuario;
import io.github.kenner23016.misalud.util.AvatarUtils;

public class UsuarioAdapter extends RecyclerView.Adapter<UsuarioAdapter.UsuarioVH> {
    public interface OnUsuarioClickListener {
        void onUsuarioClick(Usuario usuario);
    }

    private final List<Usuario> lista;
    private final OnUsuarioClickListener listener;

    public UsuarioAdapter(List<Usuario> lista) {
        this(lista, null);
    }

    public UsuarioAdapter(List<Usuario> lista, OnUsuarioClickListener listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UsuarioVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_usuario, parent, false);
        return new UsuarioVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull UsuarioVH h, int pos) {
        Usuario u = lista.get(pos);
        h.tvNombre.setText(u.nombre);
        h.tvCorreo.setText(u.correo);
        h.tvRol.setText(nombreRol(u.rol));
        AvatarUtils.setAvatar(h.imgAvatar, u.avatar);
        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onUsuarioClick(u);
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    private String nombreRol(String rol) {
        if ("admin".equals(rol)) return "Admin";
        if ("medico".equals(rol)) return "Médico";
        return "Paciente";
    }

    static class UsuarioVH extends RecyclerView.ViewHolder {
        ShapeableImageView imgAvatar;
        TextView tvNombre, tvCorreo, tvRol;

        UsuarioVH(@NonNull View itemView) {
            super(itemView);
            imgAvatar = itemView.findViewById(R.id.imgUsuarioAvatar);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvCorreo = itemView.findViewById(R.id.tvCorreo);
            tvRol = itemView.findViewById(R.id.tvRol);
        }
    }
}
