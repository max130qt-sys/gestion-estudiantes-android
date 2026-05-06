package com.example.proyecto_gestion_estudiantes

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.proyecto_gestion_estudiantes.database.DBHelper
import com.example.proyecto_gestion_estudiantes.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var db: DBHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DBHelper(this)

        //Roles en Spinner
        val roles = arrayOf("Profesor", "Administrador", "Estudiante")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, roles)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerRol.adapter = adapter

        //Boton de registrar
        binding.btnRegistrar.setOnClickListener {

            val nombre = binding.etNombre.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val pass = binding.etPassword.text.toString().trim()
            val rol = binding.spinnerRol.selectedItem.toString()

            //Validacion
            if (nombre.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            //Registrar Usuario
            val resultado = db.registrarUsuario(nombre, email, pass, rol)

            if (resultado != -1L) {

                val usuarioId = resultado.toInt()

                //Crear estudiante si el rol es Estudiante
                if (rol == "Estudiante") {

                    val existe = db.obtenerEstudiantePorUsuario(usuarioId)

                    if (existe == null) {
                        db.registrarEstudianteDesdeUsuario(usuarioId, nombre)
                    }
                }

                Toast.makeText(this, "Usuario registrado correctamente", Toast.LENGTH_SHORT).show()
                finish()

            } else {
                Toast.makeText(this, "Error: correo ya registrado", Toast.LENGTH_SHORT).show()
            }
        }
    }
}