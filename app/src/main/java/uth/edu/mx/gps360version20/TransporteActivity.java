
package uth.edu.mx.gps360version20;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class TransporteActivity extends AppCompatActivity {

    private RadioGroup radioGrupoTransporte;
    private RadioButton radioMotocicleta;
    private RadioButton radioAutomovil;
    private RadioButton radioBicicleta;
    private RadioButton radioPie;
    private RadioButton radioPublico;
    private Button btnGuardarTransporte;

    private SharedPreferences preferencias;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transporte);

        radioGrupoTransporte = findViewById(R.id.radioGrupoTransporte);
        radioMotocicleta = findViewById(R.id.radioMotocicleta);
        radioAutomovil = findViewById(R.id.radioAutomovil);
        radioBicicleta = findViewById(R.id.radioBicicleta);
        radioPie = findViewById(R.id.radioPie);
        radioPublico = findViewById(R.id.radioPublico);
        btnGuardarTransporte = findViewById(R.id.btnGuardarTransporte);

        preferencias = getSharedPreferences(
                "GPS360_CONFIG",
                MODE_PRIVATE
        );

        cargarPreferencia();

        btnGuardarTransporte.setOnClickListener(v ->
                guardarPreferencia()
        );
    }

    private void cargarPreferencia() {

        String transporte = preferencias.getString(
                "transporte",
                "Motocicleta"
        );

        switch (transporte) {
            case "Motocicleta":
                radioMotocicleta.setChecked(true);
                break;

            case "Automóvil":
                radioAutomovil.setChecked(true);
                break;

            case "Bicicleta":
                radioBicicleta.setChecked(true);
                break;

            case "A pie":
                radioPie.setChecked(true);
                break;

            case "Transporte público":
                radioPublico.setChecked(true);
                break;
        }
    }

    private void guardarPreferencia() {

        int seleccionado = radioGrupoTransporte.getCheckedRadioButtonId();

        if (seleccionado == -1) {
            Toast.makeText(
                    this,
                    "Selecciona un medio de transporte",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String transporte = "";

        if (seleccionado == R.id.radioMotocicleta) {
            transporte = "Motocicleta";
        } else if (seleccionado == R.id.radioAutomovil) {
            transporte = "Automóvil";
        } else if (seleccionado == R.id.radioBicicleta) {
            transporte = "Bicicleta";
        } else if (seleccionado == R.id.radioPie) {
            transporte = "A pie";
        } else if (seleccionado == R.id.radioPublico) {
            transporte = "Transporte público";
        }

        preferencias.edit()
                .putString("transporte", transporte)
                .apply();

        Toast.makeText(
                this,
                "Preferencia guardada: " + transporte,
                Toast.LENGTH_SHORT
        ).show();
    }
}
