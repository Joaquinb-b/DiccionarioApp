package com.example.myapplication;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.myapplication.db.DbHelper;
import com.example.myapplication.db.DbPalabras;

import java.util.Locale;

public class MainActivity2 extends AppCompatActivity {

    private static final int CODIGO_PERMISO_UBICACION = 100;

    EditText txtPalabra, txtDefinicion;
    TextView txtUbicacion;
    Button btnGuardar;

    // GPS
    LocationManager locationManager;
    Double latitud = null;
    Double longitud = null;

    // Recibe las lecturas del GPS (o de la red) cada vez que cambia la ubicacion
    LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            actualizarUbicacion(location);
        }

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {
        }

        @Override
        public void onProviderEnabled(@NonNull String provider) {
        }

        @Override
        public void onProviderDisabled(@NonNull String provider) {
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        txtPalabra = findViewById(R.id.txtPalabra);
        txtDefinicion = findViewById(R.id.txtDefinicion);
        txtUbicacion = findViewById(R.id.txtUbicacion);

        btnGuardar = findViewById(R.id.btnGuardar);

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String textoPalabra = txtPalabra.getText().toString().trim();
                String textoDefinicion = txtDefinicion.getText().toString().trim();

                // Validacion de campos obligatorios
                if (textoPalabra.isEmpty()) {
                    txtPalabra.setError("La palabra es obligatoria");
                    return;
                }
                if (textoDefinicion.isEmpty()) {
                    txtDefinicion.setError("La definición es obligatoria");
                    return;
                }

                DbPalabras dbPalabras = new DbPalabras(MainActivity2.this);
                long id = dbPalabras.insertarPalabras(textoPalabra, textoDefinicion, latitud, longitud);

                if(id > 0){
                    Toast.makeText(MainActivity2.this, "Palabra Nueva Guardada", Toast.LENGTH_LONG).show();
                    limpiar();
                }else {
                    Toast.makeText(MainActivity2.this, "Error al Guardar Palabra", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Si ya tenemos permiso empezamos a leer el GPS, si no lo pedimos al usuario
        if (tienePermisoUbicacion()) {
            iniciarGPS();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    CODIGO_PERMISO_UBICACION);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Dejamos de usar el GPS cuando la pantalla no esta visible para ahorrar bateria
        if (locationManager != null) {
            locationManager.removeUpdates(locationListener);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CODIGO_PERMISO_UBICACION) {
            if (tienePermisoUbicacion()) {
                iniciarGPS();
            } else {
                txtUbicacion.setText(R.string.ubicacion_sin_permiso);
            }
        }
    }

    private boolean tienePermisoUbicacion() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    // El permiso se revisa con tienePermisoUbicacion() antes de usar el GPS
    @SuppressLint("MissingPermission")
    private void iniciarGPS() {
        if (locationManager == null || !tienePermisoUbicacion()) {
            return;
        }
        try {
            boolean gpsActivo = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
            boolean redActiva = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

            if (!gpsActivo && !redActiva) {
                txtUbicacion.setText("Activa la ubicación del celular para guardar dónde aprendiste la palabra");
                return;
            }

            txtUbicacion.setText(R.string.ubicacion_buscando);

            // Ultima ubicacion conocida para no esperar a la primera lectura
            Location ultima = null;
            if (gpsActivo) {
                ultima = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            }
            if (ultima == null && redActiva) {
                ultima = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            }
            if (ultima != null) {
                actualizarUbicacion(ultima);
            }

            // Lecturas nuevas: cada 2 segundos o cada 5 metros
            if (gpsActivo) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2000, 5, locationListener);
            }
            if (redActiva) {
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 2000, 5, locationListener);
            }
        } catch (SecurityException ex) {
            txtUbicacion.setText(R.string.ubicacion_sin_permiso);
        }
    }

    private void actualizarUbicacion(Location location) {
        latitud = location.getLatitude();
        longitud = location.getLongitude();
        txtUbicacion.setText(String.format(Locale.US, "Ubicación: %.5f, %.5f",
                latitud, longitud, location.getAccuracy()));
    }

    private void limpiar(){
        txtPalabra.setText("");
        txtDefinicion.setText("");
    }
}
