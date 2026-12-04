
package uth.edu.mx.gps360version20;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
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
import uth.edu.mx.gps360version20.dto.EliminarTrayectoResponse;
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
                new DividerItemDecoration(
                        this,
                        DividerItemDecoration.VERTICAL
                )
        );

        usuario = getIntent().getStringExtra("usuario");

        if (usuario == null || usuario.trim().isEmpty()) {
            mostrarMensaje("No se recibió un usuario válido");
            return;
        }

        usuario = usuario.trim();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (usuario != null && !usuario.isEmpty()
                && rvTrayectos != null) {
            cargarTrayectos();
        }
    }

    // Consultar los trayectos del usuario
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

                        if (response.isSuccessful()
                                && response.body() != null) {

                            TrayectoResponse body = response.body();

                            List<Trayecto> lista = body.getTrayectos();

                            if (body.isEncontrado()
                                    && lista != null
                                    && !lista.isEmpty()) {

                                TrayectoAdapter adapter =
                                        new TrayectoAdapter(
                                                lista,
                                                trayecto -> abrirTrayecto(trayecto),
                                                trayecto -> confirmarEliminar(trayecto)
                                        );

                                rvTrayectos.setAdapter(adapter);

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

    // Mostrar confirmación antes de eliminar
    private void confirmarEliminar(Trayecto trayecto) {

        if (trayecto == null || trayecto.getId() <= 0) {
            Toast.makeText(
                    this,
                    "No se pudo identificar el trayecto",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String nombre = trayecto.getNombre();

        if (nombre == null || nombre.trim().isEmpty()) {
            nombre = "este trayecto";
        }

        new AlertDialog.Builder(this)
                .setTitle("Eliminar trayecto")
                .setMessage(
                        "¿Estás seguro de que deseas ocultar \""
                                + nombre
                                + "\" de tu lista?"
                )
                .setNegativeButton("Cancelar", (dialog, which) -> {
                    dialog.dismiss();
                })
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    eliminarTrayecto(trayecto);
                })
                .show();
    }

    // Enviar solicitud de eliminación lógica al servidor
    private void eliminarTrayecto(Trayecto trayecto) {

        progress.setVisibility(View.VISIBLE);

        WebApiAdapter.getApiService()
                .eliminarTrayecto(usuario, trayecto.getId())
                .enqueue(new Callback<EliminarTrayectoResponse>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<EliminarTrayectoResponse> call,
                            @NonNull Response<EliminarTrayectoResponse> response
                    ) {

                        progress.setVisibility(View.GONE);

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isEliminado()) {

                            Toast.makeText(
                                    ListaTrayectosActivity.this,
                                    response.body().getMensaje(),
                                    Toast.LENGTH_SHORT
                            ).show();

                            // Actualizar la lista
                            cargarTrayectos();

                        } else {

                            String mensaje = "No se pudo eliminar el trayecto";

                            if (response.body() != null
                                    && response.body().getMensaje() != null) {

                                mensaje = response.body().getMensaje();
                            }

                            Toast.makeText(
                                    ListaTrayectosActivity.this,
                                    mensaje,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<EliminarTrayectoResponse> call,
                            @NonNull Throwable t
                    ) {

                        progress.setVisibility(View.GONE);

                        Toast.makeText(
                                ListaTrayectosActivity.this,
                                "Error de conexión: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    // Mostrar mensajes en pantalla
    private void mostrarMensaje(String texto) {

        tvMensaje.setText(texto);
        tvMensaje.setVisibility(View.VISIBLE);

        rvTrayectos.setVisibility(View.GONE);
        progress.setVisibility(View.GONE);
    }

    // Abrir el mapa del trayecto seleccionado
    private void abrirTrayecto(Trayecto trayecto) {

        Intent intent = new Intent(
                ListaTrayectosActivity.this,
                MapaTrayectoActivity.class
        );

        intent.putExtra("id", trayecto.getId());
        intent.putExtra("usuario", usuario);
        intent.putExtra("trayecto", trayecto.getNombre());

        startActivity(intent);
    }
}
