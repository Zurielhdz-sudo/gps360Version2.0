package uth.edu.mx.gps360version20;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Pantalla2 extends AppCompatActivity {

    TextView txtBienvenida;
    TextView txtUsername;
    TextView txtNombre;
    TextView txtApaterno;
    TextView txtEmail;
    TextView txtPerfil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_pantalla2);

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

        // Relacionar TextView
        txtBienvenida = findViewById(R.id.txtBienvenida);
        txtUsername = findViewById(R.id.txtUsername);
        txtNombre = findViewById(R.id.txtNombre);
        txtApaterno = findViewById(R.id.txtApaterno);
        txtEmail = findViewById(R.id.txtEmail);
        txtPerfil = findViewById(R.id.txtPerfil);

        // Recibir datos enviados desde MainActivity
        String nombre =
                getIntent().getStringExtra("nombre");

        String username =
                getIntent().getStringExtra("username");

        String apellidoPaterno =
                getIntent().getStringExtra("apellidoPaterno");

        String correoElectronico =
                getIntent().getStringExtra("correoElectronico");

        int idPerfil =
                getIntent().getIntExtra("idPerfil", 0);

        // Mostrar bienvenida con el nombre del usuario
        txtBienvenida.setText(
                "¡Bienvenido, " + nombre + "!"
        );

        // Mostrar datos del usuario
        txtUsername.setText(
                "Username: " + username
        );

        txtNombre.setText(
                "Nombre: " + nombre
        );

        txtApaterno.setText(
                "Apellido paterno: " + apellidoPaterno
        );

        txtEmail.setText(
                "Correo electrónico: " + correoElectronico
        );

        txtPerfil.setText(
                "Id de perfil: " + idPerfil
        );
    }
}
