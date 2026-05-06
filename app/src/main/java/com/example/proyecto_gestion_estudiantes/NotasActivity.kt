package com.example.proyecto_gestion_estudiantes

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.proyecto_gestion_estudiantes.adapter.NotasAdapter
import com.example.proyecto_gestion_estudiantes.database.DBHelper
import com.example.proyecto_gestion_estudiantes.databinding.ActivityNotasBinding

class NotasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotasBinding
    private lateinit var db: DBHelper
    private lateinit var adapter: NotasAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DBHelper(this)
        adapter = NotasAdapter(this, db.obtenerNotas())
        binding.listViewNotas.adapter = adapter

        // Botón agregar notas
        binding.btnAgregarNotas.setOnClickListener {
            startActivity(Intent(this, EditarNotasActivity::class.java))
        }

        // Botón calcular promedio
        binding.btnCalcularPromedio.setOnClickListener {
            startActivity(Intent(this, CalcularPromedioActivity::class.java))
        }

        // Toolbar
        binding.toolbarNotas.setNavigationOnClickListener {
            binding.drawerLayoutNotas.open()
        }

        binding.navigationViewNotas.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_usuarios -> startActivity(Intent(this, MainActivity::class.java))
                R.id.nav_estudiantes -> startActivity(Intent(this, EstudianteActivity::class.java))
                R.id.nav_cursos -> startActivity(Intent(this, CursosActivity::class.java))
                R.id.nav_notas -> {}
                R.id.nav_horarios -> startActivity(Intent(this, HorariosActivity::class.java))
                R.id.nav_logout -> {
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
            }
            binding.drawerLayoutNotas.close()
            true
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.actualizarLista(db.obtenerNotas())
    }
}