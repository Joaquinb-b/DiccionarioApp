package com.example.myapplication;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.adaptadores.listaPalabrasAdapter;
import com.example.myapplication.db.DbHelper;
import com.example.myapplication.db.DbPalabras;
import com.example.myapplication.entidades.Palabras;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements SearchView.OnQueryTextListener, SensorEventListener {

    SearchView txtBuscar;
    FloatingActionButton fabAgregar;
    RecyclerView listaPalabras;
    ArrayList<Palabras> listaArrayPalabras;
    listaPalabrasAdapter adapter;

    // Sensor de luz: con poca luz la app cambia a modo oscuro y con buena luz a modo claro
    SensorManager sensorManager;
    Sensor sensorLuz;
    // Dos umbrales distintos (histeresis) para que la pantalla no parpadee cuando la luz esta en el limite
    private static final float LUX_MODO_OSCURO = 15f;  // menos de 15 lux: cuarto oscuro o de noche
    private static final float LUX_MODO_CLARO = 40f;   // mas de 40 lux: cuarto iluminado o exterior
    private static final long TIEMPO_ENTRE_CAMBIOS = 2000; // ms minimos entre un cambio de modo y otro
    private static long ultimoCambio = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtBuscar = findViewById(R.id.txtBuscar);
        listaPalabras = findViewById(R.id.listaPalabras);
        fabAgregar = findViewById(R.id.fabAgregar);
        listaPalabras.setLayoutManager(new LinearLayoutManager(this));

        DbPalabras dbPalabras = new DbPalabras(MainActivity.this);

        listaArrayPalabras = new ArrayList<>();

        adapter = new listaPalabrasAdapter(dbPalabras.mostrarPalabras());
        listaPalabras.setAdapter(adapter);

        fabAgregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                nuevoRegistro();
            }
        });

        txtBuscar.setOnQueryTextListener(this);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        sensorLuz = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        if (sensorLuz == null) {
            Toast.makeText(this, "Este dispositivo no tiene sensor de luz", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarLista();
        if (sensorLuz != null) {
            sensorManager.registerListener(this, sensorLuz, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Se deja de escuchar el sensor cuando la pantalla no esta visible
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        // El sensor de luz regresa un solo valor: la iluminacion en lux
        float lux = event.values[0];

        int modoActual = AppCompatDelegate.getDefaultNightMode();
        int modoNuevo = modoActual;

        if (lux < LUX_MODO_OSCURO) {
            modoNuevo = AppCompatDelegate.MODE_NIGHT_YES;
        } else if (lux > LUX_MODO_CLARO) {
            modoNuevo = AppCompatDelegate.MODE_NIGHT_NO;
        }
        // Entre 15 y 40 lux se conserva el modo que ya estaba

        long ahora = System.currentTimeMillis();
        if (modoNuevo != modoActual && ahora - ultimoCambio > TIEMPO_ENTRE_CAMBIOS) {
            ultimoCambio = ahora;
            AppCompatDelegate.setDefaultNightMode(modoNuevo);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    // Vuelve a leer las palabras de la base (despues de agregar, editar o borrar) y conserva la busqueda
    private void cargarLista(){
        DbPalabras dbPalabras = new DbPalabras(MainActivity.this);
        adapter = new listaPalabrasAdapter(dbPalabras.mostrarPalabras());
        listaPalabras.setAdapter(adapter);

        String busqueda = txtBuscar.getQuery().toString();
        if (!busqueda.isEmpty()) {
            adapter.filtrado(busqueda);
        }
    }

    public boolean onCreateOptionsMenu(Menu menu){
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_principal, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menuNuevo) {
            nuevoRegistro();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void nuevoRegistro(){
        Intent intent = new Intent(this, MainActivity2.class);
        startActivity(intent);
    }

    @Override
    public boolean onQueryTextChange(String s) {
        adapter.filtrado(s);
        return false;
    }

    @Override
    public boolean onQueryTextSubmit(String s) {
        return false;
    }


}