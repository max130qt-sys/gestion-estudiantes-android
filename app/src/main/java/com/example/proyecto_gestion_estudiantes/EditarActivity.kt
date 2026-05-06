package com.example.proyecto_gestion_estudiantes

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.proyecto_gestion_estudiantes.database.DBHelper
import com.example.proyecto_gestion_estudiantes.databinding.ActivityEditarBinding
import com.example.proyecto_gestion_estudiantes.model.Usuario

class EditarActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditarBinding
    private lateinit var db: DBHelper
    private var usuarioId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DBHelper(this)
        usuarioId = intent.getIntExtra("id", 0)

        val usuario: Usuario? = db.obtenerUsuarios().find { it.id == usuarioId }
        if (usuario != null) {
            binding.etNombre.setText(usuario.nombre)
            binding.etEmail.setText(usuario.email)
            binding.etPassword.setText(usuario.password)

            val roles = arrayOf("Profesor", "Administrador", "Estudiante")
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, roles)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerRol.adapter = adapter
            binding.spinnerRol.setSelection(roles.indexOf(usuario.rol))
        }

        binding.btnGuardar.setOnClickListener {
            val nombre = binding.etNombre.text.toString()
            val email = binding.etEmail.text.toString()
            val pass = binding.etPassword.text.toString()
            val rol = binding.spinnerRol.selectedItem.toString()

            if (nombre.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (db.actualizarUsuario(usuarioId, nombre, email, pass, rol)) {
                Toast.makeText(this, "Usuario actualizado", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
