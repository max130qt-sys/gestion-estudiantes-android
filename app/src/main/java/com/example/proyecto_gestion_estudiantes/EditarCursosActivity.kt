package com.example.proyecto_gestion_estudiantes

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.proyecto_gestion_estudiantes.database.DBHelper
import com.example.proyecto_gestion_estudiantes.databinding.ActivityEditarCursosBinding
import com.example.proyecto_gestion_estudiantes.model.Curso

class EditarCursosActivity : AppCompatActivity() {

    // Binding para acceder a los componentes del layout
    private lateinit var binding: ActivityEditarCursosBinding

    // Objeto para acceder a la base de datos
    private lateinit var db: DBHelper

    // Variable para guardar el ID del curso
    private var cursoId = 0

    // Lista que almacenará los nombres de profesores
    private var listaProfesores = listOf<String>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializa el binding
        binding = ActivityEditarCursosBinding.inflate(layoutInflater)

        // Establece la vista principal
        setContentView(binding.root)

        db = DBHelper(this)

        // Obtiene el ID del curso enviado desde otra Activity
        cursoId = intent.getIntExtra("id", 0)

        // Carga los profesores en el spinner
        cargarProfesores()


        // Lista de turnos disponibles
        val turnos = arrayOf("MAÑANA", "TARDE", "NOCHE")

        // Adaptador para mostrar los turnos en el spinner
        val spinnerTurnoAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            turnos
        )

        // Establece el estilo del dropdown
        spinnerTurnoAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        // Asigna el adaptador al spinner
        binding.spinnerTurno.adapter = spinnerTurnoAdapter


        // Si cursoId es diferente de 0, significa que estamos editando un curso
        if (cursoId != 0) {

            // Busca el curso en la base de datos
            val curso = db.obtenerCursos().find { it.id == cursoId }

            // Si el curso existe
            curso?.let {

                // Coloca los datos en los campos
                binding.etNombreCurso.setText(it.nombreCurso)
                binding.etDescripcionCurso.setText(it.descripcionCurso)

                // Busca la posición del profesor en la lista
                val posicionProfesor = listaProfesores.indexOf(it.profesor)

                // Si existe, lo selecciona en el spinner
                if (posicionProfesor >= 0)
                    binding.spinnerProfesor.setSelection(posicionProfesor)

                // Busca la posición del turno
                val posicionTurno = turnos.indexOf(it.horarioTurno)

                // Si existe, lo selecciona
                if (posicionTurno >= 0)
                    binding.spinnerTurno.setSelection(posicionTurno)
            }
        }


        // Evento del botón guardar
        binding.btnGuardarCurso.setOnClickListener {

            // Obtiene los valores ingresados
            val nombre = binding.etNombreCurso.text.toString().trim()
            val descripcion = binding.etDescripcionCurso.text.toString().trim()
            val profesor = binding.spinnerProfesor.selectedItem.toString()
            val turno = binding.spinnerTurno.selectedItem.toString()

            // Validación de campos vacíos
            if (nombre.isEmpty() || descripcion.isEmpty()) {

                Toast.makeText(
                    this,
                    "Completa todos los campos",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }


            // Crea un objeto Curso con los datos
            val curso = Curso(
                cursoId,
                nombre,
                descripcion,
                profesor,
                turno
            )


            // Si es nuevo curso inserta, si es edición elimina e inserta
            val resultado = if (cursoId == 0) {

                // Inserta nuevo curso
                db.insertarCurso(curso)

            } else {

                // Elimina el curso anterior
                db.eliminarCurso(cursoId)

                // Inserta el curso actualizado
                db.insertarCurso(curso)
            }


            // Si se guardó correctamente
            if (resultado) {

                Toast.makeText(
                    this,
                    "Curso guardado correctamente",
                    Toast.LENGTH_SHORT
                ).show()

                // Cierra la Activity
                finish()

            } else {

                Toast.makeText(
                    this,
                    "Error al guardar curso",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }


    // Función que carga los profesores en el spinner
    private fun cargarProfesores() {

        // Obtiene los profesores de la base de datos
        listaProfesores = db.obtenerProfesores()

        // Si no hay profesores muestra mensaje
        if (listaProfesores.isEmpty()) {

            Toast.makeText(
                this,
                "No hay profesores registrados",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Crea el adaptador
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            listaProfesores
        )

        // Estilo del dropdown
        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        // Asigna el adaptador al spinner
        binding.spinnerProfesor.adapter = adapter
    }
}