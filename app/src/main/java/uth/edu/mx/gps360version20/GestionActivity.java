
package uth.edu.mx.gps360version20;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class GestionActivity extends AppCompatActivity {

    private TextView btnPerfil;
    private TextView btnConfiguracion;
    private TextView btnUbicacion;
    private TextView btnTransporte;
    private TextView btnCerrarSesion;

    private String usuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion);

        usuario = getIntent().getStringExtra("usuario");

        btnPerfil = findViewById(R.id.btnPerfil);
        btnConfiguracion = findViewById(R.id.btnConfiguracion);
        btnUbicacion = findViewById(R.id.btnUbicacion);
        btnTransporte = findViewById(R.id.btnTransporte);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        btnPerfil.setOnClickListener(v ->
                Toast.makeText(this,
                        "Próximamente: Mi perfil",
                        Toast.LENGTH_SHORT).show()
        );

        btnConfiguracion.setOnClickListener(v ->
                Toast.makeText(this,
                        "Próximamente: Configuración",
                        Toast.LENGTH_SHORT).show()
        );

        btnUbicacion.setOnClickListener(v ->
                Toast.makeText(this,
                        "Próximamente: Permisos de ubicación",
                        Toast.LENGTH_SHORT).show()
        );

        btnTransporte.setOnClickListener(v ->
                Toast.makeText(this,
                        "Próximamente: Preferencias de transporte",
                        Toast.LENGTH_SHORT).show()
        );

        btnCerrarSesion.setOnClickListener(v -> cerrarSesion());
    }

    private void cerrarSesion() {

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Cerrar sesión")
                .setMessage("¿Estás seguro de que deseas cerrar sesión?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Sí, cerrar sesión", (dialog, which) -> {

                    Intent intent = new Intent(
                            GestionActivity.this,
                            MainActivity.class
                    );

                    intent.setFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK |
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                    );

                    startActivity(intent);
                    finish();
                })
                .show();
    }
}
