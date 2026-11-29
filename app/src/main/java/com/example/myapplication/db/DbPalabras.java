package com.example.myapplication.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.Nullable;

import com.example.myapplication.entidades.Palabras;

import java.util.ArrayList;

public class DbPalabras extends DbHelper{

    Context context;

    public DbPalabras(@Nullable Context context) {
        super(context);
        this.context = context;
    }

    public long insertarPalabras(String palabra, String definicion){
        long id = 0;
    try {
        DbHelper dbHelper = new DbHelper(context);
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        //funcion para insertar el registro
        ContentValues values = new ContentValues();
        values.put("palabra", palabra);
        values.put("definicion", definicion);

        //Esta funcion va a insertar el registro a nuestra tabla, y nos va a regresar la id
        id = db.insert(TABLE_PALABRAS, null, values);
    }catch (Exception ex){
        ex.toString();
    }
        return id;
    }

    // Inserta la palabra junto con la ubicacion GPS donde se registro (puede ser null)
    public long insertarPalabras(String palabra, String definicion, Double latitud, Double longitud){
        long id = 0;
        try {
            DbHelper dbHelper = new DbHelper(context);
            SQLiteDatabase db = dbHelper.getWritableDatabase();

            ContentValues values = new ContentValues();
            values.put("palabra", palabra);
            values.put("definicion", definicion);
            if (latitud != null && longitud != null) {
                values.put("latitud", latitud);
                values.put("longitud", longitud);
            } else {
                values.putNull("latitud");
                values.putNull("longitud");
            }

            id = db.insert(TABLE_PALABRAS, null, values);
        }catch (Exception ex){
            ex.toString();
        }
        return id;
    }

    public ArrayList<Palabras> mostrarPalabras(){

        DbHelper dbHelper = new DbHelper(context);
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ArrayList<Palabras> listaPalabras = new ArrayList<>();
        Palabras palabra = null;
        Cursor cursorPalabras = null;

        cursorPalabras = db.rawQuery("SELECT * FROM " + TABLE_PALABRAS, null);

        if(cursorPalabras.moveToFirst()){
            do{
                palabra = new Palabras();
                palabra.setId(cursorPalabras.getInt(0));
                palabra.setPalabra(cursorPalabras.getString(1));
                palabra.setDefinicion(cursorPalabras.getString(2));
                listaPalabras.add(palabra);
            }while (cursorPalabras.moveToNext());
        }

        cursorPalabras.close();

        return listaPalabras;
    }

    public Palabras verPalabras(int id){

        DbHelper dbHelper = new DbHelper(context);
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        Palabras palabra = null;
        Cursor cursorPalabras;

        cursorPalabras = db.rawQuery("SELECT * FROM " + TABLE_PALABRAS + " WHERE id = " + id + " LIMIT 1", null);

        if(cursorPalabras.moveToFirst()){
            palabra = new Palabras();
            palabra.setId(cursorPalabras.getInt(0));
            palabra.setPalabra(cursorPalabras.getString(1));
            palabra.setDefinicion(cursorPalabras.getString(2));
            // Columnas 3 y 4: latitud y longitud (pueden venir vacias)
            if (!cursorPalabras.isNull(3) && !cursorPalabras.isNull(4)) {
                palabra.setLatitud(cursorPalabras.getDouble(3));
                palabra.setLongitud(cursorPalabras.getDouble(4));
            }
        }

        cursorPalabras.close();

        return palabra;
    }

    public boolean editarPalabras(int id, String palabra, String definicion){
        boolean correcto = false;

        DbHelper dbHelper = new DbHelper(context);
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            // Se usan ContentValues y "id=?" para que textos con apostrofo (') no rompan la consulta
            ContentValues values = new ContentValues();
            values.put("palabra", palabra);
            values.put("definicion", definicion);
            String[] args = {String.valueOf(id)};
            correcto = db.update(TABLE_PALABRAS, values, "id=?", args) > 0;
        }catch (Exception ex){
            ex.toString();
            correcto = false;
        }finally {
            db.close();
        }
        return correcto;
    }

    public boolean borrarPalabras(int id){
        boolean correcto = false;

        DbHelper dbHelper = new DbHelper(context);
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            // Igual que en el proyecto Database: delete con "id=?" y arreglo de argumentos
            String[] args = {String.valueOf(id)};
            correcto = db.delete(TABLE_PALABRAS, "id=?", args) > 0;
        }catch (Exception ex){
            ex.toString();
            correcto = false;
        }finally {
            db.close();
        }
        return correcto;
    }
}
