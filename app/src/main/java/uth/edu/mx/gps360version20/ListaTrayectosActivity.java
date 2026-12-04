
package uth.edu.mx.gps360version20;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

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
    private View btnOrdenar;

    private String usuario;

    private List<Trayecto> trayectosActuales = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_trayectos);

        rvTrayectos = findViewById(R.id.rvTrayectos);
        progress = findViewById(R.id.progress);
        tvMensaje = findViewById(R.id.tvMensaje);
        btnOrdenar = findViewById(R.id.btnOrdenar);

        rvTrayectos.setLayoutManager(new LinearLayoutManager(this));

        rvTrayectos.addItemDecoration(
                new DividerItemDecoration(
                        this,
                        DividerItemDecoration.VERTICAL
                )
        );

        // Abrir menú de ordenamiento
        btnOrdenar.setOnClickListener(v -> mostrarMenuOrdenamiento());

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

                                trayectosActuales = new ArrayList<>(lista);

                                // Orden inicial: más recientes
                                ordenarRecientes();

                                mostrarLista();

                            } else {

                                trayectosActuales.clear();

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

    // Mostrar el menú de ordenamiento
    private void mostrarMenuOrdenamiento() {

        if (trayectosActuales.isEmpty()) {
            Toast.makeText(
                    this,
                    "No hay trayectos para ordenar",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        PopupMenu popup = new PopupMenu(this, btnOrdenar);

        popup.getMenu().add(0, 1, 0, "Nombre A-Z");
        popup.getMenu().add(0, 2, 1, "Nombre Z-A");
        popup.getMenu().add(0, 3, 2, "Más recientes");
        popup.getMenu().add(0, 4, 3, "Más antiguos");
        popup.getMenu().add(0, 5, 4, "Mayor distancia");
        popup.getMenu().add(0, 6, 5, "Menor distancia");

        popup.setOnMenuItemClickListener(item -> {

            switch (item.getItemId()) {

                case 1:
                    ordenarNombreAZ();
                    break;

                case 2:
                    ordenarNombreZA();
                    break;

                case 3:
                    ordenarRecientes();
                    break;

                case 4:
                    ordenarAntiguos();
                    break;

                case 5:
                    ordenarMayorDistancia();
                    break;

                case 6:
                    ordenarMenorDistancia();
                    break;

                default:
                    return false;
            }

            mostrarLista();

            return true;
        });

        popup.show();
    }

    // Nombre de A a Z
    private void ordenarNombreAZ() {

        Collections.sort(trayectosActuales,
                (a, b) -> obtenerNombre(a).compareToIgnoreCase(
                        obtenerNombre(b)
                ));
    }

    // Nombre de Z a A
    private void ordenarNombreZA() {

        Collections.sort(trayectosActuales,
                (a, b) -> obtenerNombre(b).compareToIgnoreCase(
                        obtenerNombre(a)
                ));
    }

    // Más recientes primero
    private void ordenarRecientes() {

        Collections.sort(trayectosActuales,
                (a, b) -> obtenerFecha(b).compareTo(
                        obtenerFecha(a)
                ));
    }

    // Más antiguos primero
    private void ordenarAntiguos() {

        Collections.sort(trayectosActuales,
                (a, b) -> obtenerFecha(a).compareTo(
                        obtenerFecha(b)
                ));
    }

    // Mayor distancia primero
    private void ordenarMayorDistancia() {

        Collections.sort(trayectosActuales,
                (a, b) -> Double.compare(
                        b.getDistancia_km(),
                        a.getDistancia_km()
                ));
    }

    // Menor distancia primero
    private void ordenarMenorDistancia() {

        Collections.sort(trayectosActuales,
                (a, b) -> Double.compare(
                        a.getDistancia_km(),
                        b.getDistancia_km()
                ));
    }

    private String obtenerNombre(Trayecto trayecto) {

        if (trayecto.getNombre() == null) {
            return "";
        }

        return trayecto.getNombre().toLowerCase(Locale.ROOT);
    }

    private String obtenerFecha(Trayecto trayecto) {

        if (trayecto.getCreado_en() == null) {
            return "";
        }

        return trayecto.getCreado_en();
    }

    // Actualizar el RecyclerView conservando sus acciones
    private void mostrarLista() {

        TrayectoAdapter adapter = new TrayectoAdapter(
                trayectosActuales,
                trayecto -> abrirTrayecto(trayecto),
                trayecto -> confirmarEliminar(trayecto)
        );

        rvTrayectos.setAdapter(adapter);

        rvTrayectos.setVisibility(View.VISIBLE);
        tvMensaje.setVisibility(View.GONE);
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
