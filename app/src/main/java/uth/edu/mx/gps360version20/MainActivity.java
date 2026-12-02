
package uth.edu.mx.gps360version20;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import uth.edu.mx.gps360version20.dto.AccesoResponse;
import uth.edu.mx.gps360version20.dto.Usuario;
import uth.edu.mx.gps360version20.ws.WebApiAdapter;

public class MainActivity extends AppCompatActivity {

    public EditText valorUser;
    public EditText valorPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);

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

        valorUser = findViewById(R.id.valorUser);
        valorPassword = findViewById(R.id.valorPassword);
    }

    public void validaAcceso(View v) {

        String username =
                valorUser.getText().toString().trim();

        String password =
                valorPassword.getText().toString().trim();

        // Validar username
        if (username.isEmpty()) {

            valorUser.setError("Ingresa tu username");

            Toast.makeText(
                    this,
                    "Debes ingresar tu username",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Validar password
        if (password.isEmpty()) {

            valorPassword.setError("Ingresa tu password");

            Toast.makeText(
                    this,
                    "Debes ingresar tu password",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Consumir Web Service
        WebApiAdapter.getApiService()
                .validaAcceso(username, password)
                .enqueue(new Callback<AccesoResponse>() {

                    @Override
                    public void onResponse(
                            Call<AccesoResponse> call,
                            Response<AccesoResponse> response) {

                        if (response.isSuccessful()
                                && response.body() != null) {

                            AccesoResponse resultado =
                                    response.body();

                            if (resultado.isAcceso()) {

                                // Obtener los datos del usuario
                                Usuario usuario =
                                        resultado.getUsuario();

                                if (usuario == null) {

                                    Toast.makeText(
                                            MainActivity.this,
                                            "No se recibieron los datos del usuario",
                                            Toast.LENGTH_LONG
                                    ).show();

                                    return;
                                }

                                // Obtener username
                                String nombreUsuario =
                                        usuario.getUsername();

                                if (nombreUsuario == null
                                        || nombreUsuario.trim().isEmpty()) {

                                    Toast.makeText(
                                            MainActivity.this,
                                            "El servidor no devolvió el username",
                                            Toast.LENGTH_LONG
                                    ).show();

                                    return;
                                }

                                // Abrir menú principal
                                Intent i = new Intent(
                                        MainActivity.this,
                                        MenuPrincipalActivity.class
                                );

                                // Enviar los datos del usuario
                                i.putExtra(
                                        "usuario",
                                        nombreUsuario
                                );

                                i.putExtra(
                                        "username",
                                        nombreUsuario
                                );

                                i.putExtra(
                                        "nombre",
                                        usuario.getNombre()
                                );

                                i.putExtra(
                                        "apellidoPaterno",
                                        usuario.getApaterno()
                                );

                                i.putExtra(
                                        "apellidoMaterno",
                                        usuario.getAmaterno()
                                );

                                i.putExtra(
                                        "correoElectronico",
                                        usuario.getEmail()
                                );

                                i.putExtra(
                                        "idPerfil",
                                        usuario.getId_perfil()
                                );

                                startActivity(i);

                                // Evitar volver al login
                                finish();

                            } else {

                                Toast.makeText(
                                        MainActivity.this,
                                        resultado.getMensaje() != null
                                                ? resultado.getMensaje()
                                                : "Acceso incorrecto",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }

                        } else {

                            Toast.makeText(
                                    MainActivity.this,
                                    "Error HTTP: " + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<AccesoResponse> call,
                            Throwable t) {

                        Toast.makeText(
                                MainActivity.this,
                                "Error de conexión: "
                                        + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}
