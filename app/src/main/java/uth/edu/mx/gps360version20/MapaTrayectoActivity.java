
package uth.edu.mx.gps360version20;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import uth.edu.mx.gps360version20.dto.Coordenadas;
import uth.edu.mx.gps360version20.dto.DetalleTrayectoResponse;
import uth.edu.mx.gps360version20.dto.EliminarTrayectoResponse;
import uth.edu.mx.gps360version20.ws.WebApiAdapter;

public class MapaTrayectoActivity extends AppCompatActivity {

    private MapView mapa;
    private TextView tvResumen;
    private TextView tvTitulo;
    private Button btnEliminarTrayecto;

    private String usuario;
    private String trayecto;
    private int idTrayecto;

    private boolean eliminando = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().setUserAgentValue(getPackageName());
        Configuration.getInstance().setOsmdroidBasePath(getCacheDir());

        setContentView(R.layout.activity_mapa_trayecto);

        tvTitulo = findViewById(R.id.tvTitulo);
        tvResumen = findViewById(R.id.tvResummen);
        mapa = findViewById(R.id.mapa);
        btnEliminarTrayecto = findViewById(R.id.btnEliminarTrayecto);

        // Configuración visual del mapa
        mapa.setTileSource(TileSourceFactory.MAPNIK);
        mapa.setMultiTouchControls(true);
        mapa.setBuiltInZoomControls(true);
        mapa.setTilesScaledToDpi(true);
        mapa.getController().setZoom(15.0);

        // Recibir datos del trayecto
        usuario = getIntent().getStringExtra("usuario");
        trayecto = getIntent().getStringExtra("trayecto");
        idTrayecto = getIntent().getIntExtra("id", -1);

        // Validar datos recibidos
        if (usuario == null || usuario.trim().isEmpty()
                || trayecto == null || trayecto.trim().isEmpty()
                || idTrayecto <= 0) {

            tvResumen.setText(
                    "No se recibieron correctamente los datos del trayecto"
            );

            tvTitulo.setText("Trayecto no disponible");
            btnEliminarTrayecto.setEnabled(false);

            return;
        }

        usuario = usuario.trim();
        trayecto = trayecto.trim();

        tvTitulo.setText(trayecto);
        tvResumen.setText("Consultando coordenadas...");

        obtenerCoordenadas();

        btnEliminarTrayecto.setOnClickListener(
                v -> confirmarEliminacion()
        );
    }

    // Consultar las coordenadas del trayecto
    private void obtenerCoordenadas() {

        WebApiAdapter.getApiService()
                .obtenerCoordenadas(usuario, trayecto)
                .enqueue(new Callback<DetalleTrayectoResponse>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<DetalleTrayectoResponse> call,
                            @NonNull Response<DetalleTrayectoResponse> response
                    ) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isEncontrado()) {

                            DetalleTrayectoResponse body = response.body();

                            dibujarTrayecto(body.getCoordenadas());

                        } else {

                            tvResumen.setText(
                                    "No se encontraron coordenadas para este trayecto. "
                                            + "Código: " + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<DetalleTrayectoResponse> call,
                            @NonNull Throwable t
                    ) {

                        tvResumen.setText(
                                "Error de conexión: " + t.getMessage()
                        );
                    }
                });
    }

    // Dibujar visualmente el recorrido
    private void dibujarTrayecto(List<Coordenadas> coordenadas) {

        if (coordenadas == null || coordenadas.isEmpty()) {

            tvResumen.setText(
                    "El trayecto no tiene coordenadas registradas"
            );

            return;
        }

        List<GeoPoint> puntos = new ArrayList<>();

        for (Coordenadas c : coordenadas) {

            GeoPoint punto = new GeoPoint(
                    c.getLatitud(),
                    c.getLongitud()
            );

            puntos.add(punto);
        }

        GeoPoint inicio = puntos.get(0);
        GeoPoint fin = puntos.get(puntos.size() - 1);

        // Limpiar elementos anteriores
        mapa.getOverlays().clear();

        // Borde blanco de la ruta
        Polyline bordeRuta = new Polyline(mapa);

        bordeRuta.setPoints(puntos);
        bordeRuta.getOutlinePaint().setColor(Color.WHITE);
        bordeRuta.getOutlinePaint().setStrokeWidth(17f);

        mapa.getOverlays().add(bordeRuta);

        // Línea principal azul
        Polyline ruta = new Polyline(mapa);

        ruta.setPoints(puntos);
        ruta.getOutlinePaint().setColor(
                Color.parseColor("#2563EB")
        );

        ruta.getOutlinePaint().setStrokeWidth(10f);

        mapa.getOverlays().add(ruta);

        // Marcador verde de inicio
        Marker marcadorInicio = new Marker(mapa);

        marcadorInicio.setPosition(inicio);

        marcadorInicio.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
        );

        marcadorInicio.setIcon(
                ContextCompat.getDrawable(
                        this,
                        R.drawable.ic_inicio_mapa
                )
        );

        marcadorInicio.setTitle("Inicio del trayecto");
        marcadorInicio.setSnippet("Primera coordenada registrada");

        mapa.getOverlays().add(marcadorInicio);

        // Automóvil en el último punto registrado
        Marker marcadorAuto = new Marker(mapa);

        marcadorAuto.setPosition(fin);

        marcadorAuto.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_CENTER
        );

        marcadorAuto.setIcon(
                ContextCompat.getDrawable(
                        this,
                        R.drawable.ic_auto_mapa
                )
        );

        marcadorAuto.setTitle("Vehículo");
        marcadorAuto.setSnippet(
                "Última posición registrada del trayecto"
        );

        mapa.getOverlays().add(marcadorAuto);

        // Ajustar el mapa al recorrido completo
        if (puntos.size() > 1) {

            BoundingBox limites = BoundingBox.fromGeoPoints(puntos);

            double diferenciaLatitud =
                    limites.getLatNorth() - limites.getLatSouth();

            double diferenciaLongitud =
                    limites.getLonEast() - limites.getLonWest();

            if (diferenciaLatitud < 0.0001
                    && diferenciaLongitud < 0.0001) {

                mapa.getController().setCenter(inicio);
                mapa.getController().setZoom(17.0);

            } else {

                mapa.zoomToBoundingBox(limites, true, 100);
            }

        } else {

            mapa.getController().setCenter(inicio);
            mapa.getController().setZoom(17.0);
        }

        mapa.invalidate();

        // Resumen del trayecto
        tvResumen.setText(
                "Puntos registrados: " + puntos.size()
                        + "\nInicio: " + inicio.getLatitude()
                        + ", " + inicio.getLongitude()
                        + "\nFinal: " + fin.getLatitude()
                        + ", " + fin.getLongitude()
        );
    }

    // Confirmar antes de eliminar
    private void confirmarEliminacion() {

        if (eliminando) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Eliminar trayecto")
                .setMessage(
                        "¿Estás seguro de que deseas eliminar el trayecto \""
                                + trayecto + "\"?\n\n"
                                + "Ya no aparecerá en tu lista, "
                                + "pero sus datos y coordenadas "
                                + "se conservarán en la base de datos."
                )
                .setPositiveButton("Sí, eliminar", (dialog, which) -> {
                    eliminarTrayecto();
                })
                .setNegativeButton("Cancelar", (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }

    // Enviar solicitud al Web Service
    private void eliminarTrayecto() {

        if (eliminando) {
            return;
        }

        eliminando = true;

        btnEliminarTrayecto.setEnabled(false);
        btnEliminarTrayecto.setText("Eliminando...");

        WebApiAdapter.getApiService()
                .eliminarTrayecto(usuario, idTrayecto)
                .enqueue(new Callback<EliminarTrayectoResponse>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<EliminarTrayectoResponse> call,
                            @NonNull Response<EliminarTrayectoResponse> response
                    ) {

                        EliminarTrayectoResponse body = response.body();

                        if (response.isSuccessful()
                                && body != null
                                && body.isEliminado()) {

                            Toast.makeText(
                                    MapaTrayectoActivity.this,
                                    body.getMensaje(),
                                    Toast.LENGTH_LONG
                            ).show();

                            finish();

                        } else {

                            eliminando = false;

                            btnEliminarTrayecto.setEnabled(true);
                            btnEliminarTrayecto.setText("Eliminar trayecto");

                            String mensaje = body != null
                                    && body.getMensaje() != null
                                    ? body.getMensaje()
                                    : "Error al eliminar el trayecto";

                            Toast.makeText(
                                    MapaTrayectoActivity.this,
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

                        eliminando = false;

                        btnEliminarTrayecto.setEnabled(true);
                        btnEliminarTrayecto.setText("Eliminar trayecto");

                        Toast.makeText(
                                MapaTrayectoActivity.this,
                                "Error de conexión: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (mapa != null) {
            mapa.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (mapa != null) {
            mapa.onPause();
        }
    }
}
