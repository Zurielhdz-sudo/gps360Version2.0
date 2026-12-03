
package uth.edu.mx.gps360version20;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MenuPrincipalActivity extends AppCompatActivity {

    private ListView listaDeTrayecto;
    private String[] elementos;
    private String usuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu_principal);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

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

        // Recibir el usuario que inició sesión
        usuario = getIntent().getStringExtra("usuario");

        listaDeTrayecto = findViewById(R.id.lista_menu);

        elementos = new String[]{
                "Capturar Trayectos",
                "Lista de Trayectos",
                "Gestión"
        };

        ArrayAdapter<String> adaptador = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_list_item_1,
                android.R.id.text1,
                elementos
        ) {
            @Override
            public View getView(int position, View convertView,
                                android.view.ViewGroup parent) {

                View vista = super.getView(position, convertView, parent);

                vista.setBackgroundResource(R.drawable.bg_opcion_menu);
                vista.setPadding(25, 20, 25, 20);

                TextView texto = vista.findViewById(android.R.id.text1);

                texto.setTextColor(
                        android.graphics.Color.parseColor("#102B50")
                );

                texto.setTextSize(16);
                texto.setTypeface(null, android.graphics.Typeface.BOLD);

                return vista;
            }
        };

        listaDeTrayecto.setAdapter(adaptador);

        listaDeTrayecto.setOnItemClickListener(
                new AdapterView.OnItemClickListener() {

                    @Override
                    public void onItemClick(
                            AdapterView<?> parent,
                            View view,
                            int i,
                            long l) {

                        Intent ii = null;

                        switch (i) {

                            case 0:
                                ii = new Intent(
                                        MenuPrincipalActivity.this,
                                        TrayectoActivity.class
                                );
                                break;

                            case 1:
                                ii = new Intent(
                                        MenuPrincipalActivity.this,
                                        ListaTrayectosActivity.class
                                );
                                break;

                            case 2:
                                ii = new Intent(
                                        MenuPrincipalActivity.this,
                                        GestionActivity.class
                                );
                                break;
                        }

                        if (ii != null) {
                            ii.putExtra("usuario", usuario);
                            startActivity(ii);
                        }
                    }
                }
        );
    }
}
