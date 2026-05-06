package com.example.proyecto_gestion_estudiantes

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.proyecto_gestion_estudiantes.database.DBHelper
import com.example.proyecto_gestion_estudiantes.databinding.ActivityCalcularPromedioBinding
import com.example.proyecto_gestion_estudiantes.model.Notas

class CalcularPromedioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCalcularPromedioBinding
    private lateinit var db: DBHelper
    private var notasExistentes: Notas? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCalcularPromedioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DBHelper(this)

        binding.btnBuscarEstudiante.setOnClickListener {
            val codigo = binding.etCodigoEstudiante.text.toString()
            if (codigo.isEmpty()) return@setOnClickListener

            val estudiante = db.obtenerEstudiantes().find { it.codigo == codigo }
            if (estudiante == null) {
                Toast.makeText(this, "Estudiante no encontrado", Toast.LENGTH_SHORT).show()
                binding.etNombreEstudiante.setText("")
                binding.etNombreCurso.setText("")
                binding.etNota1.setText("")
                binding.etNota2.setText("")
                binding.etNota3.setText("")
                binding.txtPromedio.text = "Promedio: "
                return@setOnClickListener
            }

            binding.etNombreEstudiante.setText(estudiante.nombre)

            notasExistentes = db.obtenerNotas().find { it.estudianteCodigo == codigo }
            notasExistentes?.let {
                binding.etNombreCurso.setText(it.nombreCurso)
                binding.etNota1.setText(it.nota1.toString())
                binding.etNota2.setText(it.nota2.toString())
                binding.etNota3.setText(it.nota3.toString())
            } ?: run {
                binding.etNombreCurso.setText("")
                binding.etNota1.setText("")
                binding.etNota2.setText("")
                binding.etNota3.setText("")
            }

            binding.txtPromedio.text = "Promedio: "
        }

        binding.btnCalcular.setOnClickListener {
            val n1 = binding.etNota1.text.toString().toDoubleOrNull()
            val n2 = binding.etNota2.text.toString().toDoubleOrNull()
            val n3 = binding.etNota3.text.toString().toDoubleOrNull()
            val curso = binding.etNombreCurso.text.toString()

            if (n1 == null || n2 == null || n3 == null || curso.isEmpty()) {
                Toast.makeText(this, "Datos incompletos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val promedio = (n1 + n2 + n3) / 3
            binding.txtPromedio.text = "Promedio: %.2f".format(promedio)

            val notas = Notas(
                id = notasExistentes?.id ?: 0,
                estudianteCodigo = binding.etCodigoEstudiante.text.toString(),
                nombreEstudiante = binding.etNombreEstudiante.text.toString(),
                nombreCurso = curso,
                nota1 = n1,
                nota2 = n2,
                nota3 = n3,
                promedio = promedio
            )

            if (notasExistentes == null) {
                db.insertarNotas(notas)
            } else {
                db.actualizarNotas(notas)
            }

            Toast.makeText(this, "Promedio calculado y guardado", Toast.LENGTH_SHORT).show()
            binding.btnVolver.setOnClickListener {
                finish()
            }
        }
    }
}