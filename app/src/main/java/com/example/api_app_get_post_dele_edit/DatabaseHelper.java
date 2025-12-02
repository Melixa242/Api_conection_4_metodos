package com.example.api_app_get_post_dele_edit;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "productos.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_PRODUCTOS = "productos";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_PRICE = "price";
    private static final String COLUMN_CATEGORY = "category";
    private static final String COLUMN_DESCRIPTION = "description";
    private static final String COLUMN_IS_LOCAL = "is_local"; // Para saber si es de la API o local

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_PRODUCTOS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY, " +
                COLUMN_TITLE + " TEXT, " +
                COLUMN_PRICE + " REAL, " +
                COLUMN_CATEGORY + " TEXT, " +
                COLUMN_DESCRIPTION + " TEXT, " +
                COLUMN_IS_LOCAL + " INTEGER DEFAULT 0)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTOS);
        onCreate(db);
    }

    // Insertar producto local
    public long insertarProducto(Producto producto, boolean isLocal) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ID, producto.getIdProducto());
        values.put(COLUMN_TITLE, producto.getProducto());
        values.put(COLUMN_PRICE, producto.getPrecio());
        values.put(COLUMN_CATEGORY, producto.getCategoria());
        values.put(COLUMN_DESCRIPTION, producto.getDescripcion());
        values.put(COLUMN_IS_LOCAL, isLocal ? 1 : 0);

        return db.insertWithOnConflict(TABLE_PRODUCTOS, null, values,
                SQLiteDatabase.CONFLICT_REPLACE);
    }

    // Obtener productos locales
    public ArrayList<Producto> getProductosLocales() {
        ArrayList<Producto> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_PRODUCTOS, null,
                COLUMN_IS_LOCAL + "=1", null, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                Producto p = new Producto();
                p.setIdProducto(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                p.setProducto(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)));
                p.setPrecio(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE)));
                p.setCategoria(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)));
                p.setDescripcion(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)));
                lista.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }

    // Eliminar producto
    public int eliminarProducto(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_PRODUCTOS, COLUMN_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    // Actualizar producto
    public int actualizarProducto(Producto producto) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, producto.getProducto());
        values.put(COLUMN_PRICE, producto.getPrecio());
        values.put(COLUMN_CATEGORY, producto.getCategoria());
        values.put(COLUMN_DESCRIPTION, producto.getDescripcion());

        return db.update(TABLE_PRODUCTOS, values,
                COLUMN_ID + "=?", new String[]{String.valueOf(producto.getIdProducto())});
    }

    // Limpiar productos de la API (no locales)
    public void limpiarProductosAPI() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PRODUCTOS, COLUMN_IS_LOCAL + "=0", null);
    }
}