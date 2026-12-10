
package uth.edu.mx.gps360version20;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.location.Location;
import android.os.Build;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import uth.edu.mx.gps360version20.dto.CoordenadaResponse;
import uth.edu.mx.gps360version20.ws.WebApiAdapter;

public class CapturaService extends Service {

    private static final String TAG = "CapturaService";
    private static final String CANAL_ID = "canal_gps360";
    private static final int NOTIFICACION_ID = 360;

    // Datos recibidos desde TrayectoActivity
    public static final String EXTRA_USUARIO = "usuario";
    public static final String EXTRA_NOMBRE = "nombreTrayecto";
    public static final String EXTRA_PUNTOS_INICIALES =
            "puntosIniciales";

    // Comunicación con TrayectoActivity
    public static final String ACTION_ACTUALIZAR =
            "uth.edu.mx.gps360version20.ACTUALIZAR_GPS";

    public static final String EXTRA_LATITUD = "latitud";
    public static final String EXTRA_LONGITUD = "longitud";
    public static final String EXTRA_VELOCIDAD = "velocidad";
    public static final String EXTRA_PUNTOS = "puntosEnviados";
    public static final String EXTRA_TRAYECTO_ID = "trayectoId";
    public static final String EXTRA_COORDENADA_NUEVA =
            "coordenadaNueva";
    public static final String EXTRA_GUARDADO = "guardado";

    private NotificationManager manager;

    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;

    private String usuario;
    private String nombreTrayecto;

    private int puntosEnviados = 0;
    private int trayectoId = -1;

    private boolean servicioActivo = false;
    private boolean actualizacionesSolicitadas = false;

    @Override
    public void onCreate() {
        super.onCreate();

        manager = getSystemService(NotificationManager.class);

        crearCanal();

        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);

        configurarLocationCallback();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        if (intent == null) {
            stopSelf(startId);
            return START_NOT_STICKY;
        }

        // Evitar duplicar una captura ya activa
        if (servicioActivo) {
            return START_NOT_STICKY;
        }

        usuario = intent.getStringExtra(EXTRA_USUARIO);
        nombreTrayecto = intent.getStringExtra(EXTRA_NOMBRE);

        if (usuario == null || usuario.trim().isEmpty()
                || nombreTrayecto == null
                || nombreTrayecto.trim().isEmpty()) {

            Log.e(TAG, "Faltan datos del trayecto.");
            stopSelf(startId);
            return START_NOT_STICKY;
        }

        usuario = usuario.trim();
        nombreTrayecto = nombreTrayecto.trim();

        // Recuperar contador inicial
        puntosEnviados = intent.getIntExtra(
                EXTRA_PUNTOS_INICIALES,
                0
        );

        if (puntosEnviados < 0) {
            puntosEnviados = 0;
        }

        trayectoId = -1;

        if (!tienePermisoUbicacion()) {
            Log.e(TAG, "No existe permiso de ubicación.");
            stopSelf(startId);
            return START_NOT_STICKY;
        }

        // Iniciar servicio en primer plano
        Notification notificacion = crearNotificacion();

        try {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

                startForeground(
                        NOTIFICACION_ID,
                        notificacion,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
                );

            } else {

                startForeground(
                        NOTIFICACION_ID,
                        notificacion
                );
            }

        } catch (Exception e) {

            Log.e(TAG, "Error iniciando servicio en primer plano", e);
            stopSelf(startId);
            return START_NOT_STICKY;
        }

        servicioActivo = true;

        iniciarActualizacionesUbicacion();

        Log.d(TAG,
                "Servicio GPS iniciado. Puntos iniciales: "
                        + puntosEnviados);

        return START_NOT_STICKY;
    }

    // Comprobar permisos de ubicación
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

    // Configurar receptor GPS
    private void configurarLocationCallback() {

        locationCallback = new LocationCallback() {

            @Override
            public void onLocationResult(LocationResult locationResult) {

                if (locationResult == null || !servicioActivo) {
                    return;
                }

                for (Location location :
                        locationResult.getLocations()) {

                    if (location != null) {
                        procesarNuevaUbicacion(location);
                    }
                }
            }
        };
    }

    // Iniciar captura GPS
    @SuppressLint("MissingPermission")
    private void iniciarActualizacionesUbicacion() {

        if (!tienePermisoUbicacion()) {
            detenerServicio();
            return;
        }

        LocationRequest request =
                new LocationRequest.Builder(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        2000
                )
                        .setMinUpdateIntervalMillis(1000)
                        .build();

        try {

            fusedLocationClient.requestLocationUpdates(
                    request,
                    locationCallback,
                    Looper.getMainLooper()
            ).addOnSuccessListener(unused -> {

                actualizacionesSolicitadas = true;

                Log.d(TAG, "Actualizaciones GPS activadas.");

            }).addOnFailureListener(e -> {

                Log.e(TAG, "No se pudieron activar las actualizaciones GPS", e);
                detenerServicio();

            });

        } catch (SecurityException e) {

            Log.e(TAG, "Error de permisos GPS", e);
            detenerServicio();
        }
    }

    // Procesar ubicación recibida
    private void procesarNuevaUbicacion(Location location) {

        if (!servicioActivo) {
            return;
        }

        double latitud = location.getLatitude();
        double longitud = location.getLongitude();

        float velocidad = location.hasSpeed()
                ? location.getSpeed() * 3.6f
                : 0f;

        Log.d(TAG,
                "Ubicación: " + latitud + ", " + longitud);

        // Actualizar mapa y pantalla
        enviarActualizacion(
                latitud,
                longitud,
                velocidad,
                true,
                false
        );

        // Guardar coordenada en servidor
        enviarCoordenadaAlServidor(latitud, longitud);
    }

    // Enviar coordenada mediante Retrofit
    private void enviarCoordenadaAlServidor(
            double latitud,
            double longitud) {

        WebApiAdapter.getApiService()
                .guardarCoordenada(
                        usuario,
                        nombreTrayecto,
                        latitud,
                        longitud
                )
                .enqueue(new Callback<CoordenadaResponse>() {

                    @Override
                    public void onResponse(
                            Call<CoordenadaResponse> call,
                            Response<CoordenadaResponse> response) {

                        if (!response.isSuccessful()
                                || response.body() == null
                                || !response.body().isGuardado()) {

                            Log.e(TAG,
                                    "No se guardó la coordenada. HTTP: "
                                            + response.code());

                            return;
                        }

                        // Incrementar únicamente si el servidor confirmó
                        // el guardado.
                        puntosEnviados++;

                        try {

                            String id =
                                    response.body().getTrayectoId();

                            if (id != null && !id.trim().isEmpty()) {
                                trayectoId = Integer.parseInt(id);
                            }

                        } catch (NumberFormatException e) {

                            Log.e(TAG, "Error recuperando ID del trayecto", e);
                        }

                        // Actualizar notificación
                        if (manager != null && servicioActivo) {

                            manager.notify(
                                    NOTIFICACION_ID,
                                    crearNotificacion()
                            );
                        }

                        // Comunicar contador actualizado
                        enviarActualizacion(
                                0,
                                0,
                                0,
                                false,
                                true
                        );

                        Log.d(TAG,
                                "Puntos guardados: " + puntosEnviados);
                    }

                    @Override
                    public void onFailure(
                            Call<CoordenadaResponse> call,
                            Throwable t) {

                        Log.e(TAG,
                                "Error enviando coordenada: "
                                        + t.getMessage(),
                                t);
                    }
                });
    }

    // Enviar información a TrayectoActivity
    private void enviarActualizacion(
            double latitud,
            double longitud,
            float velocidad,
            boolean coordenadaNueva,
            boolean guardado) {

        Intent intent = new Intent(ACTION_ACTUALIZAR);

        intent.setPackage(getPackageName());

        intent.putExtra(EXTRA_LATITUD, latitud);
        intent.putExtra(EXTRA_LONGITUD, longitud);
        intent.putExtra(EXTRA_VELOCIDAD, velocidad);

        intent.putExtra(EXTRA_PUNTOS, puntosEnviados);
        intent.putExtra(EXTRA_TRAYECTO_ID, trayectoId);

        intent.putExtra(
                EXTRA_COORDENADA_NUEVA,
                coordenadaNueva
        );

        intent.putExtra(EXTRA_GUARDADO, guardado);

        sendBroadcast(intent);
    }

    // Crear canal de notificaciones
    private void crearCanal() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel canal =
                    new NotificationChannel(
                            CANAL_ID,
                            "GPS 360 - Captura de trayectos",
                            NotificationManager.IMPORTANCE_LOW
                    );

            canal.setDescription(
                    "Estado de la captura GPS en segundo plano"
            );

            manager.createNotificationChannel(canal);
        }
    }

    // Crear notificación persistente
    private Notification crearNotificacion() {

        Intent abrir = new Intent(this, TrayectoActivity.class);

        abrir.putExtra(EXTRA_USUARIO, usuario);
        abrir.putExtra(EXTRA_NOMBRE, nombreTrayecto);
        abrir.putExtra(EXTRA_PUNTOS_INICIALES, puntosEnviados);

        PendingIntent pendiente = PendingIntent.getActivity(
                this,
                360,
                abrir,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CANAL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .setContentTitle("GPS 360 - Capturando trayecto")
                .setContentText(
                        nombreTrayecto + " · "
                                + puntosEnviados + " puntos enviados"
                )
                .setContentIntent(pendiente)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .build();
    }

    // Detener servicio
    private void detenerServicio() {

        servicioActivo = false;

        if (fusedLocationClient != null
                && locationCallback != null) {

            fusedLocationClient.removeLocationUpdates(locationCallback);
        }

        stopForeground(STOP_FOREGROUND_REMOVE);
        stopSelf();
    }

    @Override
    public void onDestroy() {

        servicioActivo = false;

        if (fusedLocationClient != null && locationCallback != null) {

            fusedLocationClient.removeLocationUpdates(locationCallback);
        }

        stopForeground(STOP_FOREGROUND_REMOVE);

        Log.d(TAG, "Servicio GPS detenido.");

        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
