
package uth.edu.mx.gps360version20;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class PerfilActivity extends AppCompatActivity {

    private TextView tvNombreCompleto;
    private TextView tvUsername;
    private TextView tvNombre;
    private TextView tvApellidoPaterno;
    private TextView tvApellidoMaterno;
    private TextView tvCorreo;
    private TextView tvIdPerfil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        tvNombreCompleto = findViewById(R.id.tvNombreCompleto);
        tvUsername = findViewById(R.id.tvUsername);
        tvNombre = findViewById(R.id.tvNombre);
        tvApellidoPaterno = findViewById(R.id.tvApellidoPaterno);
        tvApellidoMaterno = findViewById(R.id.tvApellidoMaterno);
        tvCorreo = findViewById(R.id.tvCorreo);
        tvIdPerfil = findViewById(R.id.tvIdPerfil);

        // Recibir información del usuario
        String username = getIntent().getStringExtra("username");
        String nombre = getIntent().getStringExtra("nombre");
        String apellidoPaterno = getIntent().getStringExtra("apellidoPaterno");
        String apellidoMaterno = getIntent().getStringExtra("apellidoMaterno");
        String correo = getIntent().getStringExtra("correoElectronico");
        int idPerfil = getIntent().getIntExtra("idPerfil", 0);

        // Evitar valores nulos
        if (nombre == null) nombre = "";
        if (apellidoPaterno == null) apellidoPaterno = "";
        if (apellidoMaterno == null) apellidoMaterno = "";
        if (username == null) username = "No disponible";
        if (correo == null) correo = "No disponible";

        String nombreCompleto = (
                nombre + " " + apellidoPaterno + " " + apellidoMaterno
        ).trim().replaceAll("\\s+", " ");

        // Mostrar información
        tvNombreCompleto.setText(
                nombreCompleto.isEmpty() ? "Nombre no disponible" : nombreCompleto
        );

        tvUsername.setText("@" + username);
        tvNombre.setText(nombre.isEmpty() ? "No disponible" : nombre);
        tvApellidoPaterno.setText(
                apellidoPaterno.isEmpty() ? "No disponible" : apellidoPaterno
        );
        tvApellidoMaterno.setText(
                apellidoMaterno.isEmpty() ? "No disponible" : apellidoMaterno
        );
        tvCorreo.setText(correo);
        tvIdPerfil.setText(
                idPerfil == 0 ? "No disponible" : String.valueOf(idPerfil)
        );
    }
}
