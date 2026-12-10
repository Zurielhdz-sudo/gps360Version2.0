
package uth.edu.mx.gps360version20;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Polyline;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import uth.edu.mx.gps360version20.dto.Coordenadas;
import uth.edu.mx.gps360version20.dto.FinalizarTrayectoResponse;
import uth.edu.mx.gps360version20.dto.Trayecto;
import uth.edu.mx.gps360version20.ws.WebApiAdapter;

public class TrayectoActivity extends AppCompatActivity {

    private enum EstadoCaptura {
        DETENIDO,
        EN_CURSO,
        PAUSADO,
        FINALIZADO
    }

    private EstadoCaptura estadoActual = EstadoCaptura.DETENIDO;

    // Mapa
    private MapView mapView;
    private Polyline polylineRuta;
    private MyLocationNewOverlay locationOverlay;

    // Datos del recorrido
    private final List<GeoPoint> puntosMapa = new ArrayList<>();
    private final List<Coordenadas> listaCoordenadasDTO = new ArrayList<>();

    private Location ultimaUbicacion = null;

    private float distanciaTotalMetros = 0f;

    private String usuario;

    private int trayectoId = -1;
    private int puntosEnviadosActividad = 0;

    private boolean receiverRegistrado = false;

    // Vistas
    private EditText etNombreRecorrido;

    private TextView tvEstado;
    private TextView tvCronometro;
    private TextView tvDistancia;
    private TextView tvVelocidad;
    private TextView tvPuntos;

    private Button btnIniciarReanudar;
    private Button btnPausar;
    private Button btnFinalizar;

    // Cronómetro
    private final Handler handlerCronometro =
            new Handler(Looper.getMainLooper());

    private long tiempoInicioMs = 0L;
    private long tiempoAcumuladoMs = 0L;

    private final Runnable runnableCronometro = new Runnable() {

        @Override
        public void run() {

            if (estadoActual == EstadoCaptura.EN_CURSO) {

                long tiempoActualMs = tiempoAcumuladoMs
                        + (SystemClock.elapsedRealtime() - tiempoInicioMs);

                actualizarTextoCronometro(tiempoActualMs);

                handlerCronometro.postDelayed(this, 500);
            }
        }
    };

    // Solicitud de permisos de ubicación
    private final ActivityResultLauncher<String[]> requestPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {

                        Boolean fineGranted = result.getOrDefault(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                false
                        );

                        Boolean coarseGranted = result.getOrDefault(
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                false
                        );

                        if (Boolean.TRUE.equals(fineGranted)
                                || Boolean.TRUE.equals(coarseGranted)) {

                            activarOverlayUbicacionOSM();

                            solicitarPermisoNotificaciones();

                        } else {

                            mostrarDialogoPermisoDenegado();
                        }
                    }
            );

    // Solicitud de permisos de notificaciones
    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    concedido -> verificarGPSActivoYArrancar()
            );

    // Recibir información del servicio GPS
    private final BroadcastReceiver capturaReceiver =
            new BroadcastReceiver() {

                @Override
                public void onReceive(Context context, Intent intent) {

                    if (intent == null) {
                        return;
                    }

                    boolean coordenadaNueva = intent.getBooleanExtra(
                            CapturaService.EXTRA_COORDENADA_NUEVA,
                            false
                    );

                    boolean guardado = intent.getBooleanExtra(
                            CapturaService.EXTRA_GUARDADO,
                            false
                    );

                    // Recibir ubicación para dibujar en el mapa
                    if (coordenadaNueva) {

                        double latitud = intent.getDoubleExtra(
                                CapturaService.EXTRA_LATITUD,
                                0
                        );

                        double longitud = intent.getDoubleExtra(
                                CapturaService.EXTRA_LONGITUD,
                                0
                        );

                        float velocidad = intent.getFloatExtra(
                                CapturaService.EXTRA_VELOCIDAD,
                                0
                        );

                        actualizarUbicacionDesdeServicio(
                                latitud,
                                longitud,
                                velocidad
                        );
                    }

                    // Recibir confirmación de MySQL
                    if (guardado) {

                        puntosEnviadosActividad = intent.getIntExtra(
                                CapturaService.EXTRA_PUNTOS,
                                puntosEnviadosActividad
                        );

                        trayectoId = intent.getIntExtra(
                                CapturaService.EXTRA_TRAYECTO_ID,
                                trayectoId
                        );

                        tvPuntos.setText(
                                puntosEnviadosActividad + " pts"
                        );

                        Log.d(
                                "TrayectoActivity",
                                "Puntos confirmados: "
                                        + puntosEnviadosActividad
                        );
                    }
                }
            };

    // ==========================================
    // CICLO DE VIDA
    // ==========================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Context ctx = getApplicationContext();

        Configuration.getInstance().load(
                ctx,
                PreferenceManager.getDefaultSharedPreferences(ctx)
        );

        Configuration.getInstance().setUserAgentValue(getPackageName());

        setContentView(R.layout.activity_trayecto);

        usuario = getIntent().getStringExtra("usuario");

        if (usuario == null || usuario.trim().isEmpty()) {
            usuario = "invitado";
        }

        usuario = usuario.trim();

        vincularVistas();

        configurarMapaOSM();

        if (tienePermisoUbicacion()) {
            activarOverlayUbicacionOSM();
        }

        configurarBotones();

        actualizarUIEstado();
    }

    @Override
    protected void onStart() {
        super.onStart();

        registrarReceiver();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (mapView != null) {
            mapView.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (mapView != null) {
            mapView.onPause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        handlerCronometro.removeCallbacks(runnableCronometro);

        liberarReceiver();
    }

    // ==========================================
    // REGISTRO DEL BROADCAST RECEIVER
    // ==========================================

    private void registrarReceiver() {

        if (!receiverRegistrado) {

            IntentFilter filter = new IntentFilter(
                    CapturaService.ACTION_ACTUALIZAR
            );

            ContextCompat.registerReceiver(
                    this,
                    capturaReceiver,
                    filter,
                    ContextCompat.RECEIVER_NOT_EXPORTED
            );

            receiverRegistrado = true;
        }
    }

    private void liberarReceiver() {

        if (receiverRegistrado) {

            unregisterReceiver(capturaReceiver);

            receiverRegistrado = false;
        }
    }

    // ==========================================
    // VINCULAR VISTAS
    // ==========================================

    private void vincularVistas() {

        mapView = findViewById(R.id.map);

        etNombreRecorrido = findViewById(R.id.etNombreRecorrido);

        tvEstado = findViewById(R.id.tvEstado);
        tvCronometro = findViewById(R.id.tvCronometro);
        tvDistancia = findViewById(R.id.tvDistancia);
        tvVelocidad = findViewById(R.id.tvVelocidad);
        tvPuntos = findViewById(R.id.tvPuntos);

        btnIniciarReanudar = findViewById(R.id.btnIniciarReanudar);
        btnPausar = findViewById(R.id.btnPausar);
        btnFinalizar = findViewById(R.id.btnFinalizar);
    }

    // ==========================================
    // CONFIGURACIÓN DEL MAPA
    // ==========================================

    private void configurarMapaOSM() {

        mapView.setTileSource(TileSourceFactory.MAPNIK);

        mapView.setMultiTouchControls(true);

        mapView.getController().setZoom(17.0);

        polylineRuta = new Polyline(mapView);

        polylineRuta.getOutlinePaint().setColor(
                android.graphics.Color.parseColor("#1976D2")
        );

        polylineRuta.getOutlinePaint().setStrokeWidth(12f);

        mapView.getOverlays().add(polylineRuta);
    }

    private void activarOverlayUbicacionOSM() {

        if (locationOverlay == null && tienePermisoUbicacion()) {

            locationOverlay = new MyLocationNewOverlay(
                    new GpsMyLocationProvider(this),
                    mapView
            );

            locationOverlay.enableMyLocation();
            locationOverlay.enableFollowLocation();

            mapView.getOverlays().add(locationOverlay);

            mapView.invalidate();
        }
    }

    // ==========================================
    // RECIBIR UBICACIONES DEL SERVICIO
    // ==========================================

    private void actualizarUbicacionDesdeServicio(
            double latitud,
            double longitud,
            float velocidad
    ) {

        if (estadoActual != EstadoCaptura.EN_CURSO) {
            return;
        }

        Location location = new Location("GPS360");

        location.setLatitude(latitud);
        location.setLongitude(longitud);
        location.setSpeed(velocidad / 3.6f);

        // Calcular distancia
        if (ultimaUbicacion != null) {

            distanciaTotalMetros +=
                    ultimaUbicacion.distanceTo(location);
        }

        ultimaUbicacion = location;

        // Crear punto para el mapa
        GeoPoint nuevoPunto = new GeoPoint(
                latitud,
                longitud
        );

        puntosMapa.add(nuevoPunto);

        polylineRuta.setPoints(puntosMapa);

        mapView.getController().animateTo(nuevoPunto);

        mapView.invalidate();

        // Crear DTO para el resumen
        Coordenadas coord = new Coordenadas();

        coord.setLatitud(latitud);
        coord.setLongitud(longitud);

        SimpleDateFormat sdf = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
        );

        coord.setFecha_registro(
                sdf.format(new Date())
        );

        listaCoordenadasDTO.add(coord);

        // Actualizar distancia
        tvDistancia.setText(
                String.format(
                        Locale.getDefault(),
                        "%.2f km",
                        distanciaTotalMetros / 1000f
                )
        );

        // Actualizar velocidad
        tvVelocidad.setText(
                String.format(
                        Locale.getDefault(),
                        "%.1f km/h",
                        velocidad
                )
        );
    }

    // ==========================================
    // CONFIGURAR BOTONES
    // ==========================================

    private void configurarBotones() {

        btnIniciarReanudar.setOnClickListener(
                v -> verificarPermisosYArrancar()
        );

        btnPausar.setOnClickListener(
                v -> pausarCaptura()
        );

        btnFinalizar.setOnClickListener(
                v -> finalizarCaptura()
        );
    }

    // ==========================================
    // PERMISOS
    // ==========================================

    private boolean tienePermisoUbicacion() {

        return ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

                || ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
    }

    private void verificarPermisosYArrancar() {

        if (tienePermisoUbicacion()) {

            activarOverlayUbicacionOSM();

            solicitarPermisoNotificaciones();

        } else {

            requestPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void solicitarPermisoNotificaciones() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                notificationPermissionLauncher.launch(
                        Manifest.permission.POST_NOTIFICATIONS
                );

                return;
            }
        }

        verificarGPSActivoYArrancar();
    }

    private void verificarGPSActivoYArrancar() {

        LocationManager locationManager =
                (LocationManager) getSystemService(
                        Context.LOCATION_SERVICE
                );

        boolean gpsEncendido = locationManager != null
                && locationManager.isProviderEnabled(
                LocationManager.GPS_PROVIDER
        );

        if (!gpsEncendido) {

            new AlertDialog.Builder(this)
                    .setTitle("GPS desactivado")
                    .setMessage(
                            "Para registrar tu trayecto debes encender "
                                    + "la ubicación de tu dispositivo."
                    )
                    .setCancelable(false)
                    .setPositiveButton(
                            "Activar GPS",
                            (dialog, which) ->
                                    startActivity(
                                            new Intent(
                                                    Settings.ACTION_LOCATION_SOURCE_SETTINGS
                                            )
                                    )
                    )
                    .setNegativeButton("Cancelar", null)
                    .show();

            return;
        }

        iniciarOReanudarCaptura();
    }

    private void mostrarDialogoPermisoDenegado() {

        new AlertDialog.Builder(this)
                .setTitle("Permiso de ubicación necesario")
                .setMessage(
                        "La aplicación requiere acceso a tu ubicación "
                                + "para medir la distancia y trazar tu recorrido."
                )
                .setPositiveButton(
                        "Ir a Ajustes",
                        (dialog, which) -> {

                            Intent intent = new Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                            );

                            intent.setData(
                                    Uri.fromParts(
                                            "package",
                                            getPackageName(),
                                            null
                                    )
                            );

                            startActivity(intent);
                        }
                )
                .setNegativeButton("Cerrar", null)
                .show();
    }

    // ==========================================
    // INICIAR SERVICIO GPS
    // ==========================================

    private void iniciarServicioCaptura() {

        if (!tienePermisoUbicacion()) {

            Toast.makeText(
                    this,
                    "Primero debes conceder el permiso de ubicación",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        String nombre = etNombreRecorrido.getText()
                .toString()
                .trim();

        Intent servicio = new Intent(
                this,
                CapturaService.class
        );

        servicio.putExtra(
                CapturaService.EXTRA_USUARIO,
                usuario
        );

        servicio.putExtra(
                CapturaService.EXTRA_NOMBRE,
                nombre
        );

        servicio.putExtra(
                CapturaService.EXTRA_PUNTOS_INICIALES,
                puntosEnviadosActividad
        );

        ContextCompat.startForegroundService(
                this,
                servicio
        );
    }

    private void detenerServicioCaptura() {

        Intent servicio = new Intent(
                this,
                CapturaService.class
        );

        stopService(servicio);
    }

    // ==========================================
    // INICIAR O REANUDAR CAPTURA
    // ==========================================

    private void iniciarOReanudarCaptura() {

        if (estadoActual == EstadoCaptura.DETENIDO
                || estadoActual == EstadoCaptura.FINALIZADO) {

            String nombre =
                    etNombreRecorrido.getText().toString().trim();

            if (nombre.isEmpty()) {

                nombre = "Recorrido "
                        + new SimpleDateFormat(
                        "dd/MM HH:mm",
                        Locale.getDefault()
                ).format(new Date());

                etNombreRecorrido.setText(nombre);
            }

            // Reiniciar datos de un nuevo trayecto
            puntosMapa.clear();
            listaCoordenadasDTO.clear();

            polylineRuta.setPoints(puntosMapa);

            mapView.invalidate();

            distanciaTotalMetros = 0f;
            ultimaUbicacion = null;

            tiempoAcumuladoMs = 0L;

            puntosEnviadosActividad = 0;

            trayectoId = -1;

            tvCronometro.setText("00:00:00");
            tvDistancia.setText("0.00 km");
            tvVelocidad.setText("0.0 km/h");
            tvPuntos.setText("0 pts");
        }

        etNombreRecorrido.setEnabled(false);

        estadoActual = EstadoCaptura.EN_CURSO;

        tiempoInicioMs = SystemClock.elapsedRealtime();

        handlerCronometro.removeCallbacks(runnableCronometro);

        handlerCronometro.post(runnableCronometro);

        // Iniciar servicio de captura
        iniciarServicioCaptura();

        actualizarUIEstado();
    }

    // ==========================================
    // PAUSAR CAPTURA
    // ==========================================

    private void pausarCaptura() {

        if (estadoActual != EstadoCaptura.EN_CURSO) {
            return;
        }

        estadoActual = EstadoCaptura.PAUSADO;

        tiempoAcumuladoMs +=
                SystemClock.elapsedRealtime() - tiempoInicioMs;

        handlerCronometro.removeCallbacks(runnableCronometro);

        // Detener servicio GPS
        detenerServicioCaptura();

        ultimaUbicacion = null;

        tvVelocidad.setText("0.0 km/h");

        actualizarUIEstado();
    }

    // ==========================================
    // FINALIZAR CAPTURA
    // ==========================================

    private void finalizarCaptura() {

        if (estadoActual != EstadoCaptura.EN_CURSO
                && estadoActual != EstadoCaptura.PAUSADO) {

            return;
        }

        if (estadoActual == EstadoCaptura.EN_CURSO) {

            tiempoAcumuladoMs +=
                    SystemClock.elapsedRealtime() - tiempoInicioMs;
        }

        actualizarTextoCronometro(tiempoAcumuladoMs);

        estadoActual = EstadoCaptura.FINALIZADO;

        handlerCronometro.removeCallbacks(runnableCronometro);

        // Detener servicio GPS
        detenerServicioCaptura();

        etNombreRecorrido.setEnabled(true);

        tvVelocidad.setText("0.0 km/h");

        actualizarUIEstado();

        String nombreFinal =
                etNombreRecorrido.getText().toString().trim();

        String fechaCreacion = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
        ).format(new Date());

        Trayecto trayectoFinal = new Trayecto();

        trayectoFinal.setUsuario(usuario);
        trayectoFinal.setNombre(nombreFinal);
        trayectoFinal.setCreado_en(fechaCreacion);
        trayectoFinal.setPuntos(puntosEnviadosActividad);

        float distanciaKm = distanciaTotalMetros / 1000f;

        String tiempoFormateado = tvCronometro.getText().toString();

        new AlertDialog.Builder(this)
                .setTitle("Resumen del Trayecto")
                .setMessage(
                        "Usuario: " + trayectoFinal.getUsuario() + "\n"
                                + "Nombre: " + trayectoFinal.getNombre() + "\n"
                                + "Fecha: " + trayectoFinal.getCreado_en() + "\n"
                                + "Distancia: "
                                + String.format(
                                Locale.getDefault(),
                                "%.2f km",
                                distanciaKm
                        ) + "\n"
                                + "Tiempo: " + tiempoFormateado + "\n"
                                + "Puntos GPS enviados: "
                                + trayectoFinal.getPuntos()
                )
                .setPositiveButton(
                        "Guardar y salir",
                        (dialog, which) -> {

                            guardarResumenEnServidor(
                                    nombreFinal,
                                    distanciaKm,
                                    tiempoFormateado
                            );
                        }
                )
                .setNegativeButton(
                        "Cerrar",
                        (dialog, which) -> {
                            // El trayecto permanece finalizado.
                        }
                )
                .show();
    }

    // ==========================================
    // GUARDAR RESUMEN EN MYSQL
    // ==========================================

    private void guardarResumenEnServidor(
            String nombreTrayecto,
            double distanciaKm,
            String duracion
    ) {

        WebApiAdapter.getApiService()
                .finalizarTrayecto(
                        Math.max(trayectoId, 0),
                        usuario,
                        nombreTrayecto,
                        distanciaKm,
                        duracion
                )
                .enqueue(new Callback<FinalizarTrayectoResponse>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<FinalizarTrayectoResponse> call,
                            @NonNull Response<FinalizarTrayectoResponse> response
                    ) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().isGuardado()) {

                            Toast.makeText(
                                    TrayectoActivity.this,
                                    "¡Trayecto guardado correctamente!",
                                    Toast.LENGTH_LONG
                            ).show();

                            finish();

                        } else {

                            String mensaje =
                                    "No se pudo guardar el resumen";

                            if (response.body() != null) {
                                mensaje = response.body().getMensaje();
                            }

                            Toast.makeText(
                                    TrayectoActivity.this,
                                    mensaje,
                                    Toast.LENGTH_LONG
                            ).show();

                            Log.e("TrayectoWS", mensaje);
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<FinalizarTrayectoResponse> call,
                            @NonNull Throwable t
                    ) {

                        Toast.makeText(
                                TrayectoActivity.this,
                                "Error de conexión. El trayecto no se confirmó en el servidor.",
                                Toast.LENGTH_LONG
                        ).show();

                        Log.e(
                                "TrayectoWS",
                                "Error al finalizar trayecto",
                                t
                        );
                    }
                });
    }

    // ==========================================
    // ACTUALIZAR CRONÓMETRO
    // ==========================================

    private void actualizarTextoCronometro(long milisegundos) {

        int segundosTotales = (int) (milisegundos / 1000);

        int horas = segundosTotales / 3600;
        int minutos = (segundosTotales % 3600) / 60;
        int segundos = segundosTotales % 60;

        tvCronometro.setText(
                String.format(
                        Locale.getDefault(),
                        "%02d:%02d:%02d",
                        horas,
                        minutos,
                        segundos
                )
        );
    }

    // ==========================================
    // ACTUALIZAR ESTADO DE LA INTERFAZ
    // ==========================================

    private void actualizarUIEstado() {

        switch (estadoActual) {

            case DETENIDO:

                tvEstado.setText("Listo para iniciar");

                btnIniciarReanudar.setText("Iniciar");
                btnIniciarReanudar.setEnabled(true);

                btnPausar.setEnabled(false);
                btnFinalizar.setEnabled(false);

                break;

            case EN_CURSO:

                tvEstado.setText("En curso");

                btnIniciarReanudar.setEnabled(false);
                btnPausar.setEnabled(true);
                btnFinalizar.setEnabled(true);

                break;

            case PAUSADO:

                tvEstado.setText("Pausado");

                btnIniciarReanudar.setText("Reanudar");
                btnIniciarReanudar.setEnabled(true);

                btnPausar.setEnabled(false);
                btnFinalizar.setEnabled(true);

                break;

            case FINALIZADO:

                tvEstado.setText("Finalizado");

                btnIniciarReanudar.setText("Nuevo");
                btnIniciarReanudar.setEnabled(true);

                btnPausar.setEnabled(false);
                btnFinalizar.setEnabled(false);

                break;
        }
    }
}
