package com.example.myapplication;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.db.DbPalabras;
import java.util.Locale;
import com.example.myapplication.entidades.Palabras;


public class VerActivity extends AppCompatActivity {

    EditText txtPalabra, txtDefinicion;
    Button btnGuarda, btnEditar, btnBorrar, btnMapa;
    TextView txtUbicacion;
    Palabras palabra;
    int id = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver);

        txtPalabra = findViewById(R.id.txtPalabra);
        txtDefinicion = findViewById(R.id.txtDefinicion);
        btnGuarda = findViewById(R.id.btnGuardar);
        btnEditar = findViewById(R.id.btnEditar);
        btnBorrar = findViewById(R.id.btnBorrar);
        btnMapa = findViewById(R.id.btnMapa);
        txtUbicacion = findViewById(R.id.txtUbicacion);


        // El id siempre viene en el Intent que abrio esta pantalla.
        // Asi tambien funciona cuando Android recrea la pantalla (al girar el celular o al cambiar a modo oscuro)
        Bundle extras = getIntent().getExtras();
        if (extras == null || !extras.containsKey("ID")){
            Toast.makeText(this, "No se encontró la palabra", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        id = extras.getInt("ID");

        DbPalabras dbPalabras = new DbPalabras( VerActivity.this);

        btnGuarda.setVisibility(View.INVISIBLE);
        txtPalabra.setInputType(InputType.TYPE_NULL);
        txtDefinicion.setInputType(InputType.TYPE_NULL);

        btnEditar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(VerActivity.this, editarActivity.class);
                intent.putExtra("ID", id);
                startActivity(intent);
            }
        });

        btnBorrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AlertDialog.Builder builder = new AlertDialog.Builder(VerActivity.this);
                builder.setMessage("¿Deseas eliminar esta palabra?").setPositiveButton("SÍ", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int i) {
                        if(dbPalabras.borrarPalabras(id)){
                            Toast.makeText(VerActivity.this, "Palabra eliminada", Toast.LENGTH_SHORT).show();
                            lista();
                        }
                    }
                }).setNegativeButton("NO", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int i) {

                    }
                }).show();
            }
        });
    }

    // Muestra donde se registro la palabra y permite abrirla en el mapa
    private void mostrarUbicacion(){
        txtUbicacion.setVisibility(View.VISIBLE);
        btnMapa.setVisibility(View.VISIBLE);

        if (!palabra.tieneUbicacion()) {
            txtUbicacion.setText(R.string.ubicacion_sin_registro);
            btnMapa.setEnabled(false);
            return;
        }

        final double lat = palabra.getLatitud();
        final double lon = palabra.getLongitud();
        txtUbicacion.setText(String.format(Locale.US, "Registrada en: %.5f, %.5f", lat, lon));

        btnMapa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // geo:lat,lon?q=lat,lon(etiqueta) abre la app de mapas con un marcador en ese punto
                String coordenadas = String.format(Locale.US, "%f,%f", lat, lon);
                Uri uri = Uri.parse("geo:" + coordenadas + "?q=" + coordenadas + "(" + Uri.encode(palabra.getPalabra()) + ")");
                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                try {
                    startActivity(intent);
                } catch (Exception ex) {
                    Toast.makeText(VerActivity.this, "No hay una app de mapas instalada", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Se vuelve a leer de la base para mostrar los cambios hechos en editarActivity
        cargarPalabra();
    }

    private void cargarPalabra(){
        DbPalabras dbPalabras = new DbPalabras(VerActivity.this);
        palabra = dbPalabras.verPalabras(id);

        if (palabra != null){
            txtPalabra.setText(palabra.getPalabra());
            txtDefinicion.setText(palabra.getDefinicion());
            mostrarUbicacion();
        } else {
            // La palabra ya no existe (por ejemplo, se borro)
            finish();
        }
    }

    // Regresa a la lista que ya estaba abierta en lugar de abrir otra encima
    private void lista(){
        finish();
    }
}