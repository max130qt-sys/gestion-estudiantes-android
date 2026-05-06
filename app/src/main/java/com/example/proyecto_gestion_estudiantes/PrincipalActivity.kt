package com.example.proyecto_gestion_estudiantes

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.proyecto_gestion_estudiantes.databinding.ActivityPrincipalBinding

class PrincipalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPrincipalBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityPrincipalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Usuarios
        binding.btnVerUsuarios.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        // Estudiantes
        binding.btnVerEstudiantes.setOnClickListener {
            startActivity(Intent(this, EstudianteActivity::class.java))
        }

        // Cursos
        binding.btnVerCursos.setOnClickListener {
            startActivity(Intent(this, CursosActivity::class.java))
        }

        // Notas
        binding.btnVerNotas.setOnClickListener {
            startActivity(Intent(this, NotasActivity::class.java))
        }

        // Horarios
        binding.btnVerHorarios.setOnClickListener {
            startActivity(Intent(this, HorariosActivity::class.java))
        }

        // Cerrar sesión
        binding.btnCerrarSesion.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}