package com.example.proyecto_gestion_estudiantes

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.proyecto_gestion_estudiantes.database.DBHelper
import com.example.proyecto_gestion_estudiantes.databinding.ActivityEditarEstudianteBinding
import com.example.proyecto_gestion_estudiantes.model.Estudiante

class EditarEstudianteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditarEstudianteBinding
    private lateinit var db: DBHelper

    private var estudianteId = 0
    private var estudianteActual: Estudiante? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEditarEstudianteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DBHelper(this)

        estudianteId = intent.getIntExtra("id", 0)

        // Editar
        if (estudianteId != 0) {

            estudianteActual = db.obtenerEstudiantes().find { it.id == estudianteId }

            estudianteActual?.let { estudiante ->

                binding.etCodigo.setText(estudiante.codigo)
                binding.etDNI.setText(estudiante.dni)
                binding.etNombre.setText(estudiante.nombre)
                binding.etCurso.setText(estudiante.curso)
                binding.etNota.setText(estudiante.nota.toString())
            }
        } else {
            // Si es un nuevo estudiante genera un codigo automaticamente
            binding.etCodigo.setText(db.generarCodigoEstudiante())
        }

        // Boton guardar
        binding.btnGuardarEstudiante.setOnClickListener {

            val codigo = binding.etCodigo.text.toString().trim()
            val dni = binding.etDNI.text.toString().trim()
            val nombre = binding.etNombre.text.toString().trim()
            val curso = binding.etCurso.text.toString().trim()
            val nota = binding.etNota.text.toString().toDoubleOrNull() ?: 0.0

            if (codigo.isEmpty() || dni.isEmpty() || nombre.isEmpty() || curso.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Si edita un usuario
            estudianteActual?.let {

                val exito = db.actualizarEstudianteYUsuario(
                    estudianteId = it.id,
                    usuarioId = it.usuarioId, // ← Puede ser null
                    nombre = nombre,
                    codigo = codigo,
                    dni = dni,
                    curso = curso,
                    nota = nota
                )

                if (exito) {
                    Toast.makeText(this, "Estudiante actualizado", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show()
                }

            } ?: run {

                // Si crea un usuario
                val exito = db.registrarEstudianteManual(
                    codigo = codigo,
                    dni = dni,
                    nombre = nombre,
                    curso = curso,
                    nota = nota
                )

                if (exito) {
                    Toast.makeText(this, "Estudiante agregado", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Error al registrar", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}