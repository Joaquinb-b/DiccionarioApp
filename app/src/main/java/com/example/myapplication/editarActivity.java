package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.db.DbPalabras;
import com.example.myapplication.entidades.Palabras;


public class editarActivity extends AppCompatActivity {

    boolean correcto = false;
    EditText txtPalabra, txtDefinicion;
    Button btnGuarda, btnEditar, btnBorrar;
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

        btnEditar.setVisibility(View.INVISIBLE);
        btnBorrar.setVisibility(View.INVISIBLE);

        // El id siempre viene en el Intent que abrio esta pantalla.
        // Asi tambien funciona cuando Android recrea la pantalla (al girar el celular o al cambiar a modo oscuro)
        Bundle extras = getIntent().getExtras();
        if (extras == null || !extras.containsKey("ID")){
            Toast.makeText(this, "No se encontró la palabra", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        id = extras.getInt("ID");

        DbPalabras dbPalabras = new DbPalabras( editarActivity.this);
        palabra = dbPalabras.verPalabras(id);

        if (palabra != null){
            txtPalabra.setText(palabra.getPalabra());
            txtDefinicion.setText(palabra.getDefinicion());
        }

        btnGuarda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String textoPalabra = txtPalabra.getText().toString().trim();
                String textoDefinicion = txtDefinicion.getText().toString().trim();

                if (textoPalabra.isEmpty()) {
                    txtPalabra.setError("La palabra es obligatoria");
                }
                if (textoDefinicion.isEmpty()) {
                    txtDefinicion.setError("La definición es obligatoria");
                }

                if (!textoPalabra.isEmpty() && !textoDefinicion.isEmpty()){
                    correcto = dbPalabras.editarPalabras(id, textoPalabra, textoDefinicion);

                    if (correcto){
                        Toast.makeText(editarActivity.this, "Palabra modificada", Toast.LENGTH_SHORT).show();
                        verRegistro();
                    }else {
                        Toast.makeText(editarActivity.this, "Error al modificar la palabra", Toast.LENGTH_SHORT).show();
                    }
                }else {
                    Toast.makeText(editarActivity.this, "Debes llenar los campos obligatorios", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void verRegistro(){
        finish();
    }
}