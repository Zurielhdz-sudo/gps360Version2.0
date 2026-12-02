
package uth.edu.mx.gps360version20;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import uth.edu.mx.gps360version20.dto.CoordenadaResponse;
import uth.edu.mx.gps360version20.ws.WebApiAdapter;

public class TrayectoActivity extends AppCompatActivity {

    private static final long INTERVALO_MS = 10000;

    private EditText etTrayecto;
    private Button btnCaptura;
    private TextView tvEstado;
    private TextView tvUltimaCoordenada;

    private FusedLocationProviderClient clienteUbicacion;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;

    private boolean capturando = false;
    private int puntosEnviados = 0;

    private String usuario;
    private String trayecto;

    private final ActivityResultLauncher<String[]> permisosLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    resultado -> {

                        boolean permisoPreciso = Boolean.TRUE.equals(
                                resultado.get(Manifest.permission.ACCESS_FINE_LOCATION)
                        );

                        boolean permisoAproximado = Boolean.TRUE.equals(
                                resultado.get(Manifest.permission.ACCESS_COARSE_LOCATION)
                        );

                        if (permisoPreciso || permisoAproximado) {
                            iniciarCaptura();
                        } else {
                            Toast.makeText(
                                    this,
                                    "Se necesita permiso de ubicación para capturar el trayecto",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_trayecto);

        etTrayecto = findViewById(R.id.etTrayecto);
        btnCaptura = findViewById(R.id.btnCaptura);
        tvEstado = findViewById(R.id.tvEstado);
        tvUltimaCoordenada = findViewById(R.id.tvUltimaCoordenada);

        usuario = getIntent().getStringExtra("usuario");

        if (usuario == null || usuario.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "No se recibió un usuario válido. Inicia sesión nuevamente.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        usuario = usuario.trim();

        clienteUbicacion =
                LocationServices.getFusedLocationProviderClient(this);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location ubicacion = locationResult.getLastLocation();

                if (ubicacion != null && capturando) {
                    enviarCoordenada(
                            ubicacion.getLatitude(),
                            ubicacion.getLongitude()
                    );
                }
            }
        };

        btnCaptura.setOnClickListener(v -> {
            if (capturando) {
                detenerCaptura();
            } else {
                validarYComenzar();
            }
        });

        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        if (capturando) {
                            Toast.makeText(
                                    TrayectoActivity.this,
                                    "Detén la captura antes de salir",
                                    Toast.LENGTH_SHORT
                            ).show();
                        } else {
                            setEnabled(false);
                            getOnBackPressedDispatcher().onBackPressed();
                        }
                    }
                }
        );

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );
    }

    private void validarYComenzar() {

        if (usuario == null || usuario.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "No hay un usuario válido",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        trayecto = etTrayecto.getText().toString().trim();

        if (trayecto.isEmpty()) {
            etTrayecto.setError("Escribe el nombre del trayecto");
            etTrayecto.requestFocus();
            return;
        }

        boolean permisoPreciso =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        boolean permisoAproximado =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        if (permisoPreciso || permisoAproximado) {
            iniciarCaptura();
        } else {
            permisosLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    @SuppressLint("MissingPermission")
    private void iniciarCaptura() {

        boolean permisoPreciso =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        boolean permisoAproximado =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        if (!permisoPreciso && !permisoAproximado) {
            Toast.makeText(
                    this,
                    "No tienes permiso de ubicación",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        int prioridad = permisoPreciso
                ? Priority.PRIORITY_HIGH_ACCURACY
                : Priority.PRIORITY_BALANCED_POWER_ACCURACY;

        locationRequest = new LocationRequest.Builder(
                prioridad,
                INTERVALO_MS
        )
                .setMinUpdateIntervalMillis(INTERVALO_MS / 2)
                .build();

        capturando = true;
        puntosEnviados = 0;

        etTrayecto.setEnabled(false);
        btnCaptura.setText("Detener captura");

        tvEstado.setText("Capturando... esperando la primera coordenada");
        tvUltimaCoordenada.setText("Última: esperando ubicación");

        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        );

        clienteUbicacion.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
        );
    }

    private void enviarCoordenada(double latitud, double longitud) {

        tvUltimaCoordenada.setText(
                String.format(
                        Locale.US,
                        "Última: %.7f, %.7f",
                        latitud,
                        longitud
                )
        );

        WebApiAdapter.getApiService()
                .guardarCoordenada(
                        usuario,
                        trayecto,
                        latitud,
                        longitud
                )
                .enqueue(new Callback<CoordenadaResponse>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<CoordenadaResponse> call,
                            @NonNull Response<CoordenadaResponse> response
                    ) {

                        CoordenadaResponse body = response.body();

                        if (response.isSuccessful()
                                && body != null
                                && body.isGuardado()) {

                            puntosEnviados++;

                            tvEstado.setText(
                                    "Capturando... puntos guardados: "
                                            + puntosEnviados
                            );

                        } else {
                            tvEstado.setText(
                                    "Error al guardar coordenada. Código: "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<CoordenadaResponse> call,
                            @NonNull Throwable t
                    ) {
                        tvEstado.setText(
                                "Sin conexión. Se intentará con la siguiente coordenada."
                        );
                    }
                });
    }

    private void detenerCaptura() {

        if (clienteUbicacion != null && locationCallback != null) {
            clienteUbicacion.removeLocationUpdates(locationCallback);
        }

        capturando = false;

        etTrayecto.setEnabled(true);
        btnCaptura.setText("Iniciar captura");

        tvEstado.setText(
                "Captura detenida. Puntos guardados: " + puntosEnviados
        );

        getWindow().clearFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        );
    }

    @Override
    protected void onDestroy() {
        if (clienteUbicacion != null && locationCallback != null) {
            clienteUbicacion.removeLocationUpdates(locationCallback);
        }

        capturando = false;

        getWindow().clearFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        );

        super.onDestroy();
    }
}
