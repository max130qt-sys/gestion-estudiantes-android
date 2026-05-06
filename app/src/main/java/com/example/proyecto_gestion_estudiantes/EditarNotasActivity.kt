package com.example.proyecto_gestion_estudiantes

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.proyecto_gestion_estudiantes.database.DBHelper
import com.example.proyecto_gestion_estudiantes.databinding.ActivityEditarNotasBinding
import com.example.proyecto_gestion_estudiantes.model.Notas

class EditarNotasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditarNotasBinding
    private lateinit var db: DBHelper
    private var notasId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditarNotasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DBHelper(this)
        notasId = intent.getIntExtra("id", 0)

        // Si es edición, cargar datos
        if (notasId != 0) {
            val nota = db.obtenerNotas().find { it.id == notasId }
            nota?.let {
                binding.etCodigoEstudiante.setText(it.estudianteCodigo)
                binding.etNombreEstudiante.setText(it.nombreEstudiante)
                binding.etNombreCurso.setText(it.nombreCurso) // NUEVO
                binding.etNota1.setText(it.nota1.toString())
                binding.etNota2.setText(it.nota2.toString())
                binding.etNota3.setText(it.nota3.toString())
                binding.etPromedio.setText(it.promedio.toString())
            }
        } else {
            // Nuevo registro
            binding.etPromedio.setText("0.0")
        }

        binding.btnGuardarNotas.setOnClickListener {
            val codigo = binding.etCodigoEstudiante.text.toString()
            val nombre = binding.etNombreEstudiante.text.toString()
            val curso = binding.etNombreCurso.text.toString() // NUEVO
            val n1 = binding.etNota1.text.toString().toDoubleOrNull()
            val n2 = binding.etNota2.text.toString().toDoubleOrNull()
            val n3 = binding.etNota3.text.toString().toDoubleOrNull()
            val promedio = binding.etPromedio.text.toString().toDoubleOrNull() ?: 0.0

            if (codigo.isEmpty() || nombre.isEmpty() || curso.isEmpty() || n1 == null || n2 == null || n3 == null) {
                Toast.makeText(this, "Datos inválidos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val notas = Notas(
                id = notasId,
                estudianteCodigo = codigo,
                nombreEstudiante = nombre,
                nombreCurso = curso,
                nota1 = n1,
                nota2 = n2,
                nota3 = n3,
                promedio = 0.0
            )

            if (notasId == 0) {
                db.insertarNotas(notas)
            } else {
                db.eliminarNotas(notasId)
                db.insertarNotas(notas)
            }

            Toast.makeText(this, "Notas guardadas correctamente", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}