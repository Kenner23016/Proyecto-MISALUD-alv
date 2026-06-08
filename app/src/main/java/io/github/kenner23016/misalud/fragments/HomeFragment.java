package io.github.kenner23016.misalud.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import io.github.kenner23016.misalud.MainActivity;
import io.github.kenner23016.misalud.R;
import io.github.kenner23016.misalud.util.Roles;

public class HomeFragment extends Fragment {
    private MainActivity main;

    public static HomeFragment newInstance() {
        return new HomeFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        main = (MainActivity) requireActivity();
        TextView tvTitulo = view.findViewById(R.id.tvTitulo);
        TextView tvSubtitulo = view.findViewById(R.id.tvSubtitulo);
        Button btnAgendarCita = view.findViewById(R.id.btnAgendarCita);
        Button btnUsuarios = view.findViewById(R.id.btnUsuarios);
        Button btnCitas = view.findViewById(R.id.btnCitas);
        Button btnExpedientes = view.findViewById(R.id.btnExpedientes);
        Button btnConsultas = view.findViewById(R.id.btnConsultas);
        Button btnCerrarSesion = view.findViewById(R.id.btnCerrarSesion);

        btnAgendarCita.setVisibility(View.GONE);
        btnUsuarios.setVisibility(View.GONE);
        btnCitas.setVisibility(View.GONE);
        btnExpedientes.setVisibility(View.GONE);
        btnConsultas.setVisibility(View.GONE);

        String rol = main.getRol();
        if (Roles.ADMIN.equals(rol)) {
            tvTitulo.setText("Panel administrativo");
            tvSubtitulo.setText("Control general de usuarios, citas y expedientes.");
            configurarBoton(btnUsuarios, "Usuarios registrados", v -> main.seleccionarUsuarios());
            configurarBoton(btnCitas, "Todas las citas", v -> main.seleccionarCitas());
            configurarBoton(btnExpedientes, "Expedientes", v -> main.seleccionarExpedientes());
            configurarBoton(btnConsultas, "Consultas médicas", v -> main.seleccionarConsultas());
        } else if (Roles.MEDICO.equals(rol)) {
            tvTitulo.setText("Panel médico");
            tvSubtitulo.setText("Gestiona citas asignadas, expedientes y consultas.");
            configurarBoton(btnCitas, "Citas asignadas", v -> main.seleccionarCitas());
            configurarBoton(btnExpedientes, "Expedientes", v -> main.seleccionarExpedientes());
            configurarBoton(btnConsultas, "Consultas médicas", v -> main.seleccionarConsultas());
        } else {
            tvTitulo.setText("Panel del paciente");
            tvSubtitulo.setText("Agenda citas y revisa tu expediente médico.");
            configurarBoton(btnAgendarCita, "Agendar nueva cita", v -> main.abrirFragment(AgendarCitaFragment.newInstance(), true));
            configurarBoton(btnCitas, "Ver mis citas", v -> main.seleccionarCitas());
            configurarBoton(btnExpedientes, "Ver mi expediente", v -> main.seleccionarExpedientes());
            configurarBoton(btnConsultas, "Ver mis consultas médicas", v -> main.seleccionarConsultas());
        }

        btnCerrarSesion.setOnClickListener(v -> main.cerrarSesion());
    }

    private void configurarBoton(Button boton, String texto, View.OnClickListener listener) {
        boton.setVisibility(View.VISIBLE);
        boton.setText(texto);
        boton.setOnClickListener(listener);
    }

}
