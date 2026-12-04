
package uth.edu.mx.gps360version20;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ConfiguracionActivity extends AppCompatActivity {

    private Switch switchNotificaciones;
    private Switch switchVibracion;
    private Switch switchTema;
    private Spinner spinnerUnidad;
    private Button btnGuardarConfiguracion;

    private SharedPreferences preferencias;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_configuracion);

        switchNotificaciones = findViewById(R.id.switchNotificaciones);
        switchVibracion = findViewById(R.id.switchVibracion);
        switchTema = findViewById(R.id.switchTema);
        spinnerUnidad = findViewById(R.id.spinnerUnidad);
        btnGuardarConfiguracion = findViewById(R.id.btnGuardarConfiguracion);

        preferencias = getSharedPreferences(
                "GPS360_CONFIG",
                MODE_PRIVATE
        );

        String[] unidades = {"Kilómetros (km)", "Millas (mi)"};

        ArrayAdapter<String> adaptador = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                unidades
        );

        adaptador.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerUnidad.setAdapter(adaptador);

        cargarConfiguracion();

        btnGuardarConfiguracion.setOnClickListener(v ->
                guardarConfiguracion()
        );
    }

    private void cargarConfiguracion() {

        switchNotificaciones.setChecked(
                preferencias.getBoolean("notificaciones", true)
        );

        switchVibracion.setChecked(
                preferencias.getBoolean("vibracion", true)
        );

        switchTema.setChecked(
                preferencias.getBoolean("tema_oscuro", false)
        );

        int unidad = preferencias.getInt("unidad", 0);
        spinnerUnidad.setSelection(unidad);
    }

    private void guardarConfiguracion() {

        preferencias.edit()
                .putBoolean(
                        "notificaciones",
                        switchNotificaciones.isChecked()
                )
                .putBoolean(
                        "vibracion",
                        switchVibracion.isChecked()
                )
                .putBoolean(
                        "tema_oscuro",
                        switchTema.isChecked()
                )
                .putInt(
                        "unidad",
                        spinnerUnidad.getSelectedItemPosition()
                )
                .apply();

        Toast.makeText(
                this,
                "Configuración guardada correctamente",
                Toast.LENGTH_SHORT
        ).show();
    }
}
