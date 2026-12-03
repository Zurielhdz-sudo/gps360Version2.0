package uth.edu.mx.gps360version20;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import uth.edu.mx.gps360version20.adapters.TrayectoAdapter;
import uth.edu.mx.gps360version20.dto.Trayecto;
import uth.edu.mx.gps360version20.dto.TrayectoResponse;
import uth.edu.mx.gps360version20.ws.WebApiAdapter;

public class ListaTrayectosActivity extends AppCompatActivity {

    private RecyclerView rvTrayectos;
    private ProgressBar progress;
    private TextView tvMensaje;

    private String usuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_trayectos);

        rvTrayectos = findViewById(R.id.rvTrayectos);
        progress = findViewById(R.id.progress);
        tvMensaje = findViewById(R.id.tvMensaje);

        rvTrayectos.setLayoutManager(new LinearLayoutManager(this));

        rvTrayectos.addItemDecoration(
                new DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        );

        usuario = getIntent().getStringExtra("usuario");

        if (usuario == null || usuario.trim().isEmpty()) {
            mostrarMensaje("No se recibió un usuario válido");
            return;
        }

        usuario = usuario.trim();
        cargarTrayectos();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Se actualiza al regresar de otra pantalla.
        if (usuario != null && !usuario.isEmpty()
                && rvTrayectos != null) {
            cargarTrayectos();
        }
    }

    private void cargarTrayectos() {

        progress.setVisibility(View.VISIBLE);
        tvMensaje.setVisibility(View.GONE);
        rvTrayectos.setVisibility(View.GONE);

        WebApiAdapter.getApiService()
                .listaTrayectos(usuario)
                .enqueue(new Callback<TrayectoResponse>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<TrayectoResponse> call,
                            @NonNull Response<TrayectoResponse> response
                    ) {
                        progress.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {

                            TrayectoResponse body = response.body();
                            List<Trayecto> lista = body.getTrayectos();

                            if (body.isEncontrado()
                                    && lista != null
                                    && !lista.isEmpty()) {

                                rvTrayectos.setAdapter(
                                        new TrayectoAdapter(
                                                lista,
                                                trayecto -> abrirTrayecto(trayecto)
                                        )
                                );

                                rvTrayectos.setVisibility(View.VISIBLE);
                                tvMensaje.setVisibility(View.GONE);

                            } else {
                                mostrarMensaje(
                                        "Aún no tienes trayectos registrados"
                                );
                            }

                        } else {
                            mostrarMensaje(
                                    "Error al consultar los trayectos: "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<TrayectoResponse> call,
                            @NonNull Throwable t
                    ) {
                        progress.setVisibility(View.GONE);

                        mostrarMensaje(
                                "Error de conexión: " + t.getMessage()
                        );
                    }
                });
    }

    private void mostrarMensaje(String texto) {
        tvMensaje.setText(texto);
        tvMensaje.setVisibility(View.VISIBLE);
        rvTrayectos.setVisibility(View.GONE);
        progress.setVisibility(View.GONE);
    }

    private void abrirTrayecto(Trayecto trayecto) {

        if (trayecto == null
                || trayecto.getNombre() == null
                || trayecto.getNombre().trim().isEmpty()) {

            mostrarMensaje(
                    "No se pudo identificar el trayecto seleccionado"
            );
            return;
        }

        Intent intent = new Intent(
                ListaTrayectosActivity.this,
                MapaTrayectoActivity.class
        );

        intent.putExtra("usuario", usuario);
        intent.putExtra("trayecto", trayecto.getNombre());

        startActivity(intent);
    }
}