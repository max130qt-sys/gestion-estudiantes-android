package com.example.proyecto_gestion_estudiantes

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.proyecto_gestion_estudiantes.database.DBHelper
import com.example.proyecto_gestion_estudiantes.databinding.ActivityEditarHorariosBinding
import com.example.proyecto_gestion_estudiantes.model.Horario

class EditarHorariosActivity : AppCompatActivity() {

    // Binding para acceder a los componentes del layout
    private lateinit var binding: ActivityEditarHorariosBinding

    // Objeto de base de datos
    private lateinit var db: DBHelper

    // ID del horario (0 = nuevo horario)
    private var horarioId = 0

    // Lista de nombres de cursos
    private lateinit var listaCursos: List<String>


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializa el binding
        binding = ActivityEditarHorariosBinding.inflate(layoutInflater)

        // Establece la vista
        setContentView(binding.root)

        // Inicializa la base de datos
        db = DBHelper(this)

        // Obtiene el ID enviado desde otra Activity
        horarioId = intent.getIntExtra("id", 0)

        // Carga los spinners
        cargarSpinnerCursos()
        cargarSpinnerTurno()
        cargarSpinnerModalidad()

        // Si es edición, carga los datos
        if (horarioId != 0) {
            cargarDatosHorario()
        }

        // Evento del botón guardar
        binding.btnGuardarHorario.setOnClickListener {
            guardarHorario()
        }
    }


    // ================================
    // CARGAR SPINNER CURSOS
    // ================================

    private fun cargarSpinnerCursos() {

        // Obtiene la lista de cursos desde la base de datos
        val cursos = db.obtenerCursos()

        // Convierte la lista de objetos Curso a solo nombres
        listaCursos = cursos.map { it.nombreCurso }

        // Crea el adaptador para el spinner
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listaCursos
        )

        // Asigna el adaptador al spinner
        binding.spinnerCursoHorario.adapter = adapter
    }


    // ================================
    // CARGAR SPINNER TURNOS
    // ================================

    private fun cargarSpinnerTurno() {

        // Lista de turnos disponibles
        val turnos = arrayOf("MAÑANA", "TARDE", "NOCHE")

        // Crea el adaptador
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            turnos
        )

        // Asigna el adaptador al spinner
        binding.spinnerTurnoHorario.adapter = adapter
    }


    // ================================
    // CARGAR SPINNER MODALIDAD
    // ================================

    private fun cargarSpinnerModalidad() {

        // Lista de modalidades disponibles
        val modalidades = arrayOf("PRESENCIAL", "VIRTUAL", "SEMIPRESENCIAL")

        // Crea el adaptador
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            modalidades
        )

        // Asigna el adaptador al spinner
        binding.spinnerModalidad.adapter = adapter
    }


    // ================================
    // CARGAR DATOS SI ES EDITAR
    // ================================

    private fun cargarDatosHorario() {

        // Busca el horario en la base de datos por ID
        val horario = db.obtenerHorarios().find { it.id == horarioId }

        // Si existe el horario
        horario?.let {

            // Coloca la hora en el EditText
            binding.etHora.setText(it.horario)

            // Selecciona el curso correcto en el spinner
            val posicionCurso = listaCursos.indexOf(it.nombreCurso)

            if (posicionCurso >= 0)
                binding.spinnerCursoHorario.setSelection(posicionCurso)


            // Selecciona el turno correcto
            val turnos = arrayOf("MAÑANA", "TARDE", "NOCHE")

            binding.spinnerTurnoHorario.setSelection(
                turnos.indexOf(it.nombreHorario)
            )


            // Selecciona la modalidad correcta
            val modalidades = arrayOf("PRESENCIAL", "VIRTUAL", "SEMIPRESENCIAL")

            binding.spinnerModalidad.setSelection(
                modalidades.indexOf(it.modalidad)
            )
        }
    }


    // ================================
    // GUARDAR HORARIO
    // ================================

    private fun guardarHorario() {

        // Obtiene los datos de la interfaz
        val curso = binding.spinnerCursoHorario.selectedItem.toString()
        val turno = binding.spinnerTurnoHorario.selectedItem.toString()
        val hora = binding.etHora.text.toString()
        val modalidad = binding.spinnerModalidad.selectedItem.toString()

        // Valida que la hora no esté vacía
        if (hora.isEmpty()) {

            Toast.makeText(
                this,
                "Ingrese la hora",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        // Crea el objeto Horario
        val horario = Horario(
            horarioId,
            turno,
            curso,
            hora,
            modalidad
        )


        // Si es nuevo inserta, si es edición elimina e inserta
        val resultado = if (horarioId == 0)

            db.insertarHorario(horario)

        else {

            db.eliminarHorario(horarioId)
            db.insertarHorario(horario)
        }


        // Si se guardó correctamente
        if (resultado) {

            Toast.makeText(
                this,
                "Horario guardado correctamente",
                Toast.LENGTH_SHORT
            ).show()

            // Cierra la Activity
            finish()
        }
        else
            Toast.makeText(
                this,
                "Error al guardar",
                Toast.LENGTH_SHORT
            ).show()
    }
}
