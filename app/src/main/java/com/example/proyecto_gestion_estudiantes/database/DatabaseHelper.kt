package com.example.proyecto_gestion_estudiantes.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.proyecto_gestion_estudiantes.model.Usuario
import com.example.proyecto_gestion_estudiantes.model.Estudiante
import com.example.proyecto_gestion_estudiantes.model.Curso
import com.example.proyecto_gestion_estudiantes.model.Notas
import com.example.proyecto_gestion_estudiantes.model.Horario

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, "sistema.db", null, 5) {

    override fun onCreate(db: SQLiteDatabase) {

        // Tabla de usuarios
        db.execSQL("""
            CREATE TABLE usuarios (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT,
                email TEXT UNIQUE,
                password TEXT,
                rol TEXT
            )
        """)

        // Tabla de estudiantes
        db.execSQL("""
            CREATE TABLE estudiantes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                usuario_id INTEGER,
                codigo TEXT,
                dni TEXT,
                nombre TEXT,
                curso TEXT,
                nota REAL,
                FOREIGN KEY(usuario_id) REFERENCES usuarios(id)
            )
        """)

        // Tabla cursos
        db.execSQL("""
            CREATE TABLE cursos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombreCurso TEXT,
                descripcionCurso TEXT,
                profesor TEXT,
                horarioTurno TEXT
            )
        """)

       // Tabla notas
        db.execSQL("""
    CREATE TABLE notas (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        estudianteCodigo TEXT,
        nombreEstudiante TEXT,
        nombreCurso TEXT,
        nota1 REAL,
        nota2 REAL,
        nota3 REAL,
        promedio REAL DEFAULT 0
    )
""")

        // Tabla horarios
        db.execSQL("""
            CREATE TABLE horarios (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombreHorario TEXT,
                nombreCurso TEXT,
                horario TEXT,
                modalidad TEXT
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS horarios")
        db.execSQL("DROP TABLE IF EXISTS notas")
        db.execSQL("DROP TABLE IF EXISTS cursos")
        db.execSQL("DROP TABLE IF EXISTS estudiantes")
        db.execSQL("DROP TABLE IF EXISTS usuarios")
        onCreate(db)
    }

    // ================= USUARIOS =================

    fun registrarUsuario(nombre: String, email: String, pass: String, rol: String): Long {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("nombre", nombre)
            put("email", email)
            put("password", pass)
            put("rol", rol)
        }

        val usuarioId = db.insert("usuarios", null, values)

        if (usuarioId != -1L && rol == "Estudiante") {
            registrarEstudianteDesdeUsuario(usuarioId.toInt(), nombre)
        }

        return usuarioId
    }

    fun login(email: String, pass: String): Boolean {

        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM usuarios WHERE email=? AND password=?",
            arrayOf(email, pass)
        )

        val existe = cursor.count > 0
        cursor.close()
        return existe
    }

    fun actualizarUsuario(id: Int, nombre: String, email: String, pass: String, rol: String): Boolean {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("nombre", nombre)
            put("email", email)
            put("password", pass)
            put("rol", rol)
        }

        val actualizado = db.update("usuarios", values, "id=?", arrayOf(id.toString())) > 0

        val valuesEst = ContentValues().apply {
            put("nombre", nombre)
        }

        db.update("estudiantes", valuesEst, "usuario_id=?", arrayOf(id.toString()))

        return actualizado
    }

    fun eliminarUsuario(id: Int) {
        val db = writableDatabase
        db.delete("estudiantes", "usuario_id=?", arrayOf(id.toString()))
        db.delete("usuarios", "id=?", arrayOf(id.toString()))
    }

    fun obtenerUsuarios(): List<Usuario> {

        val lista = mutableListOf<Usuario>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM usuarios", null)

        while (cursor.moveToNext()) {
            lista.add(
                Usuario(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4)
                )
            )
        }

        cursor.close()
        return lista
    }

    // ================= ESTUDIANTES =================

    fun generarCodigoEstudiante(): String {

        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM estudiantes", null)

        var numero = 0
        if (cursor.moveToFirst()) numero = cursor.getInt(0)

        cursor.close()

        return "I" + String.format("%03d", numero + 1)
    }

    fun registrarEstudianteDesdeUsuario(usuarioId: Int, nombre: String): Boolean {

        val db = writableDatabase

        if (obtenerEstudiantePorUsuario(usuarioId) != null) return true

        val values = ContentValues().apply {
            put("usuario_id", usuarioId)
            put("codigo", generarCodigoEstudiante())
            put("dni", "0")
            put("nombre", nombre)
            put("curso", "0")
            put("nota", 0.0)
        }

        return db.insert("estudiantes", null, values) != -1L
    }

    fun registrarEstudianteManual(
        codigo: String,
        dni: String,
        nombre: String,
        curso: String,
        nota: Double
    ): Boolean {

        val db = writableDatabase

        val values = ContentValues().apply {
            putNull("usuario_id")
            put("codigo", codigo)
            put("dni", dni)
            put("nombre", nombre)
            put("curso", curso)
            put("nota", nota)
        }

        return db.insert("estudiantes", null, values) != -1L
    }

    fun obtenerEstudiantePorUsuario(usuarioId: Int): Estudiante? {

        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM estudiantes WHERE usuario_id=?",
            arrayOf(usuarioId.toString())
        )

        var estudiante: Estudiante? = null

        if (cursor.moveToFirst()) {

            estudiante = Estudiante(
                cursor.getInt(0),
                if (cursor.isNull(1)) null else cursor.getInt(1),
                cursor.getString(2),
                cursor.getString(3),
                cursor.getString(4),
                cursor.getString(5),
                cursor.getDouble(6)
            )
        }

        cursor.close()
        return estudiante
    }

    fun actualizarEstudianteYUsuario(
        estudianteId: Int,
        usuarioId: Int?,
        nombre: String,
        codigo: String,
        dni: String,
        curso: String,
        nota: Double
    ): Boolean {

        val db = writableDatabase
        db.beginTransaction()

        try {

            val valuesEst = ContentValues().apply {
                put("nombre", nombre)
                put("codigo", codigo)
                put("dni", dni)
                put("curso", curso)
                put("nota", nota)
            }

            db.update("estudiantes", valuesEst, "id=?", arrayOf(estudianteId.toString()))

            if (usuarioId != null && usuarioId != 0) {

                val valuesUsuario = ContentValues().apply {
                    put("nombre", nombre)
                }

                db.update("usuarios", valuesUsuario, "id=?", arrayOf(usuarioId.toString()))
            }

            db.setTransactionSuccessful()
            return true

        } finally {
            db.endTransaction()
        }
    }

    fun eliminarEstudiante(id: Int) {

        val db = writableDatabase
        db.beginTransaction()

        try {

            val cursor = db.rawQuery(
                "SELECT usuario_id FROM estudiantes WHERE id=?",
                arrayOf(id.toString())
            )

            var usuarioId: Int? = null

            if (cursor.moveToFirst()) {
                if (!cursor.isNull(0)) {
                    usuarioId = cursor.getInt(0)
                }
            }

            cursor.close()

            db.delete("estudiantes", "id=?", arrayOf(id.toString()))

            usuarioId?.let {
                db.delete("usuarios", "id=?", arrayOf(it.toString()))
            }

            db.setTransactionSuccessful()

        } finally {
            db.endTransaction()
        }
    }

    fun obtenerEstudiantes(): List<Estudiante> {

        val db = readableDatabase
        val lista = mutableListOf<Estudiante>()

        val cursor = db.rawQuery("SELECT * FROM estudiantes", null)

        while (cursor.moveToNext()) {

            lista.add(
                Estudiante(
                    cursor.getInt(0),
                    if (cursor.isNull(1)) null else cursor.getInt(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getString(5),
                    cursor.getDouble(6)
                )
            )
        }

        cursor.close()
        return lista
    }

    // ================= CURSOS =================

    fun insertarCurso(curso: Curso): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("nombreCurso", curso.nombreCurso)
            put("descripcionCurso", curso.descripcionCurso)
            put("profesor", curso.profesor)
            put("horarioTurno", curso.horarioTurno)
        }
        return db.insert("cursos", null, values) != -1L
    }

    fun obtenerCursos(): List<Curso> {
        val lista = mutableListOf<Curso>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM cursos", null)

        while (cursor.moveToNext()) {
            lista.add(
                Curso(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4)
                )
            )
        }

        cursor.close()
        return lista
    }

    fun eliminarCurso(id: Int) {
        val db = writableDatabase
        db.delete("cursos", "id=?", arrayOf(id.toString()))
    }
    // ================= PROFESORES =================

    fun obtenerProfesores(): List<String> {

        val lista = mutableListOf<String>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT nombre FROM usuarios WHERE LOWER(TRIM(rol)) = 'profesor'",
            null
        )

        if (cursor.moveToFirst()) {

            do {
                lista.add(cursor.getString(0))
            }
            while (cursor.moveToNext())
        }

        cursor.close()

        return lista
    }

    // ================= NOTAS =================

    fun insertarNotas(notas: Notas): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("estudianteCodigo", notas.estudianteCodigo)
            put("nombreEstudiante", notas.nombreEstudiante)
            put("nombreCurso", notas.nombreCurso)
            put("nota1", notas.nota1)
            put("nota2", notas.nota2)
            put("nota3", notas.nota3)
            put("promedio", notas.promedio)
        }
        return db.insert("notas", null, values) != -1L
    }
    fun actualizarNotas(notas: Notas): Boolean {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("promedio", notas.promedio)
            put("nota1", notas.nota1)
            put("nota2", notas.nota2)
            put("nota3", notas.nota3)
        }

        val filas = db.update(
            "notas",
            values,
            "id=?",
            arrayOf(notas.id.toString())
        )

        return filas > 0
    }
    fun obtenerNotas(): List<Notas> {
        val lista = mutableListOf<Notas>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM notas", null)

        while (cursor.moveToNext()) {
            lista.add(
                Notas(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getDouble(4),
                    cursor.getDouble(5),
                    cursor.getDouble(6),
                    cursor.getDouble(7)
                )
            )
        }

        cursor.close()
        return lista
    }

    fun eliminarNotas(id: Int) {
        val db = writableDatabase
        db.delete("notas", "id=?", arrayOf(id.toString()))
    }

    // ================= HORARIOS =================

    fun insertarHorario(horario: Horario): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("nombreHorario", horario.nombreHorario)
            put("nombreCurso", horario.nombreCurso)
            put("horario", horario.horario)
            put("modalidad", horario.modalidad)
        }
        return db.insert("horarios", null, values) != -1L
    }

    fun obtenerHorarios(): List<Horario> {
        val lista = mutableListOf<Horario>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM horarios", null)

        while (cursor.moveToNext()) {
            lista.add(
                Horario(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4)
                )
            )
        }

        cursor.close()
        return lista
    }

    fun eliminarHorario(id: Int) {
        val db = writableDatabase
        db.delete("horarios", "id=?", arrayOf(id.toString()))
    }
}