package com.valenzuela.gestorcreditos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "GestorCreditosLocal.db";
    private static final int DATABASE_VERSION = 5;

    // Tabla de Usuarios
    public static final String TABLE_USUARIOS = "usuarios";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_MATRICULA = "matricula";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_NOMBRE = "nombre";
    public static final String COLUMN_ID_TUTOR = "id_tutor";
    // Estado de sincronización: 0 = Pendiente, 1 = Sincronizado
    public static final String COLUMN_SINCRONIZADO = "sincronizado";

    // Tabla de Movimientos de Actividades
    public static final String TABLE_MOVIMIENTOS = "movimientos_actividades";
    public static final String COLUMN_MOV_ID = "id";
    public static final String COLUMN_MOV_MATRICULA = "matricula";
    public static final String COLUMN_MOV_ID_SUBTIPO = "id_subtipo";
    public static final String COLUMN_MOV_NOMBRE_SUBTIPO = "nombre_subtipo";
    public static final String COLUMN_MOV_FECHA = "fecha";
    public static final String COLUMN_MOV_HORAS = "horas";
    public static final String COLUMN_MOV_DESCRIPCION = "descripcion";
    public static final String COLUMN_MOV_FOTO = "foto";
    public static final String COLUMN_MOV_UBICACION = "ubicacion";
    public static final String COLUMN_MOV_SINCRONIZADO = "sincronizado";

    private static final String CREATE_TABLE_MOVIMIENTOS = "CREATE TABLE IF NOT EXISTS " + TABLE_MOVIMIENTOS + " ("
            + COLUMN_MOV_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_MOV_MATRICULA + " TEXT NOT NULL, "
            + COLUMN_MOV_ID_SUBTIPO + " INTEGER NOT NULL, "
            + COLUMN_MOV_NOMBRE_SUBTIPO + " TEXT, "
            + COLUMN_MOV_FECHA + " TEXT NOT NULL, "
            + COLUMN_MOV_HORAS + " INTEGER NOT NULL, "
            + COLUMN_MOV_DESCRIPCION + " TEXT NOT NULL, "
            + COLUMN_MOV_FOTO + " TEXT DEFAULT '', "
            + COLUMN_MOV_UBICACION + " TEXT DEFAULT '', "
            + COLUMN_MOV_SINCRONIZADO + " INTEGER DEFAULT 0)";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_USUARIOS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_MATRICULA + " TEXT, "
                + COLUMN_PASSWORD + " TEXT, "
                + COLUMN_NOMBRE + " TEXT, "
                + COLUMN_ID_TUTOR + " INTEGER, "
                + COLUMN_SINCRONIZADO + " INTEGER DEFAULT 0)";
        db.execSQL(CREATE_TABLE);
        db.execSQL(CREATE_TABLE_MOVIMIENTOS);

        // Datos iniciales de prueba
        insertarDatosIniciales(db);
    }

    private void insertarDatosIniciales(SQLiteDatabase db) {
        db.execSQL("INSERT INTO " + TABLE_USUARIOS + " (" + COLUMN_MATRICULA + ", " + COLUMN_PASSWORD + ", " + COLUMN_NOMBRE + ", " + COLUMN_ID_TUTOR + ", " + COLUMN_SINCRONIZADO + ") VALUES ('22010001', '123456', 'Carlos Eduardo Silva', 1, 1)");
        db.execSQL("INSERT INTO " + TABLE_USUARIOS + " (" + COLUMN_MATRICULA + ", " + COLUMN_PASSWORD + ", " + COLUMN_NOMBRE + ", " + COLUMN_ID_TUTOR + ", " + COLUMN_SINCRONIZADO + ") VALUES ('22010002', '123456', 'Ana Sofía Martínez', 2, 0)");
        db.execSQL("INSERT INTO " + TABLE_USUARIOS + " (" + COLUMN_MATRICULA + ", " + COLUMN_PASSWORD + ", " + COLUMN_NOMBRE + ", " + COLUMN_ID_TUTOR + ", " + COLUMN_SINCRONIZADO + ") VALUES ('22010003', '123456', 'Luis Fernando Ruiz', 1, 0)");
        db.execSQL("INSERT INTO " + TABLE_USUARIOS + " (" + COLUMN_MATRICULA + ", " + COLUMN_PASSWORD + ", " + COLUMN_NOMBRE + ", " + COLUMN_ID_TUTOR + ", " + COLUMN_SINCRONIZADO + ") VALUES ('22010004', '123456', 'Mariana Beltrán Ramos', 3, 0)");
        db.execSQL("INSERT INTO " + TABLE_USUARIOS + " (" + COLUMN_MATRICULA + ", " + COLUMN_PASSWORD + ", " + COLUMN_NOMBRE + ", " + COLUMN_ID_TUTOR + ", " + COLUMN_SINCRONIZADO + ") VALUES ('22010005', '123456', 'Jorge Alberto Urias', 4, 1)");
    }

    public void cargarDatosDePruebaSiEstaVacia() {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USUARIOS, null);
        if (cursor.moveToFirst() && cursor.getInt(0) == 0) {
            insertarDatosIniciales(db);
        }
        cursor.close();
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_USUARIOS + " ADD COLUMN " + COLUMN_ID_TUTOR + " INTEGER DEFAULT 0");
            } catch (Exception e) {
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_USUARIOS);
                onCreate(db);
                return;
            }
        }
        if (oldVersion < 4) {
            db.execSQL(CREATE_TABLE_MOVIMIENTOS);
        }
        if (oldVersion < 5) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_MOVIMIENTOS + " ADD COLUMN " + COLUMN_MOV_FOTO + " TEXT DEFAULT ''");
            } catch (Exception ignored) {
            }
            try {
                db.execSQL("ALTER TABLE " + TABLE_MOVIMIENTOS + " ADD COLUMN " + COLUMN_MOV_UBICACION + " TEXT DEFAULT ''");
            } catch (Exception ignored) {
            }
        }
    }

    // --- OPERACIONES CRUD LOCALES ---

    // 1. CREAR / INSERTAR USUARIO LOCALMENTE CON ID_TUTOR
    public boolean insertarUsuario(String matricula, String password, String nombre, int id_tutor, int sincronizado) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MATRICULA, matricula);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_NOMBRE, nombre);
        values.put(COLUMN_ID_TUTOR, id_tutor);
        values.put(COLUMN_SINCRONIZADO, sincronizado);

        long result = db.insert(TABLE_USUARIOS, null, values);
        return result != -1;
    }

    public boolean insertarUsuario(String matricula, String password, String nombre, int sincronizado) {
        return insertarUsuario(matricula, password, nombre, 0, sincronizado);
    }

    // 2. LEER / OBTENER TODOS LOS USUARIOS
    public List<Usuario> obtenerTodosUsuarios() {
        List<Usuario> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USUARIOS, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String matricula = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MATRICULA));
                String password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD));
                String nombre = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMBRE));
                int id_tutor = cursor.getColumnIndex(COLUMN_ID_TUTOR) != -1 ? cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID_TUTOR)) : 0;
                int sincronizado = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SINCRONIZADO));

                lista.add(new Usuario(id, matricula, password, nombre, id_tutor, sincronizado));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }

    // 3. OBTENER USUARIOS PENDIENTES DE SINCRONIZAR (sincronizado = 0)
    public List<Usuario> obtenerUsuariosPendientes() {
        List<Usuario> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USUARIOS + " WHERE " + COLUMN_SINCRONIZADO + " = 0", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String matricula = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MATRICULA));
                String password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD));
                String nombre = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMBRE));
                int id_tutor = cursor.getColumnIndex(COLUMN_ID_TUTOR) != -1 ? cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID_TUTOR)) : 0;

                lista.add(new Usuario(id, matricula, password, nombre, id_tutor, 0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }

    // 4. ACTUALIZAR ESTADO DE SINCRONIZACIÓN A 1
    public void marcarComoSincronizado(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SINCRONIZADO, 1);
        db.update(TABLE_USUARIOS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
    }

    // 5. ELIMINAR USUARIO LOCAL
    public boolean eliminarUsuario(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_USUARIOS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)}) > 0;
    }

    // --- OPERACIONES LOCALES PARA MOVIMIENTOS DE ACTIVIDADES ---

    public long insertarMovimiento(String matricula, int idSubtipo, String nombreSubtipo, String fecha, int horas, String descripcion, int sincronizado) {
        return insertarMovimiento(matricula, idSubtipo, nombreSubtipo, fecha, horas, descripcion, "", "", sincronizado);
    }

    public long insertarMovimiento(String matricula, int idSubtipo, String nombreSubtipo, String fecha, int horas, String descripcion, String foto, String ubicacion, int sincronizado) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MOV_MATRICULA, matricula);
        values.put(COLUMN_MOV_ID_SUBTIPO, idSubtipo);
        values.put(COLUMN_MOV_NOMBRE_SUBTIPO, nombreSubtipo);
        values.put(COLUMN_MOV_FECHA, fecha);
        values.put(COLUMN_MOV_HORAS, horas);
        values.put(COLUMN_MOV_DESCRIPCION, descripcion);
        values.put(COLUMN_MOV_FOTO, foto != null ? foto : "");
        values.put(COLUMN_MOV_UBICACION, ubicacion != null ? ubicacion : "");
        values.put(COLUMN_MOV_SINCRONIZADO, sincronizado);
        return db.insert(TABLE_MOVIMIENTOS, null, values);
    }

    public List<MovimientoActividad> obtenerMovimientosPorMatricula(String matricula) {
        List<MovimientoActividad> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_MOVIMIENTOS + " WHERE " + COLUMN_MOV_MATRICULA + " = ? ORDER BY " + COLUMN_MOV_ID + " DESC",
                new String[]{matricula}
        );

        if (cursor.moveToFirst()) {
            int idxFoto = cursor.getColumnIndex(COLUMN_MOV_FOTO);
            int idxUbicacion = cursor.getColumnIndex(COLUMN_MOV_UBICACION);
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MOV_ID));
                String mat = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MOV_MATRICULA));
                int idSubtipo = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MOV_ID_SUBTIPO));
                String nombreSubtipo = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MOV_NOMBRE_SUBTIPO));
                String fecha = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MOV_FECHA));
                int horas = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MOV_HORAS));
                String descripcion = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MOV_DESCRIPCION));
                String foto = idxFoto != -1 && !cursor.isNull(idxFoto) ? cursor.getString(idxFoto) : "";
                String ubicacion = idxUbicacion != -1 && !cursor.isNull(idxUbicacion) ? cursor.getString(idxUbicacion) : "";
                int sincronizado = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MOV_SINCRONIZADO));

                lista.add(new MovimientoActividad(id, mat, idSubtipo, nombreSubtipo, fecha, horas, descripcion, foto, ubicacion, sincronizado));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }

    public List<MovimientoActividad> obtenerMovimientosPendientes(String matricula) {
        List<MovimientoActividad> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_MOVIMIENTOS + " WHERE " + COLUMN_MOV_MATRICULA + " = ? AND " + COLUMN_MOV_SINCRONIZADO + " = 0",
                new String[]{matricula}
        );

        if (cursor.moveToFirst()) {
            int idxFoto = cursor.getColumnIndex(COLUMN_MOV_FOTO);
            int idxUbicacion = cursor.getColumnIndex(COLUMN_MOV_UBICACION);
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MOV_ID));
                String mat = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MOV_MATRICULA));
                int idSubtipo = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MOV_ID_SUBTIPO));
                String nombreSubtipo = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MOV_NOMBRE_SUBTIPO));
                String fecha = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MOV_FECHA));
                int horas = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MOV_HORAS));
                String descripcion = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MOV_DESCRIPCION));
                String foto = idxFoto != -1 && !cursor.isNull(idxFoto) ? cursor.getString(idxFoto) : "";
                String ubicacion = idxUbicacion != -1 && !cursor.isNull(idxUbicacion) ? cursor.getString(idxUbicacion) : "";

                lista.add(new MovimientoActividad(id, mat, idSubtipo, nombreSubtipo, fecha, horas, descripcion, foto, ubicacion, 0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }

    public void marcarMovimientoSincronizado(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MOV_SINCRONIZADO, 1);
        db.update(TABLE_MOVIMIENTOS, values, COLUMN_MOV_ID + " = ?", new String[]{String.valueOf(id)});
    }
}
