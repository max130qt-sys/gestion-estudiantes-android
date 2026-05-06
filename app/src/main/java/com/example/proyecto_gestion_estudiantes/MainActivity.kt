package com.example.proyecto_gestion_estudiantes

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.proyecto_gestion_estudiantes.adapter.UsuarioAdapter
import com.example.proyecto_gestion_estudiantes.database.DBHelper
import com.example.proyecto_gestion_estudiantes.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: DBHelper
    private lateinit var adapter: UsuarioAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DBHelper(this)

        //Lista de Usuarios
        adapter = UsuarioAdapter(this, db.obtenerUsuarios())
        binding.listViewUsuarios.adapter = adapter

        //Boton de agregar usuario
        binding.btnAgregar.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        //Boton del menu hamburgesa
        binding.btnMenu.setOnClickListener {
            binding.drawerLayout.open()
        }

        // Opciones del menu lateral
        binding.navigationView.setNavigationItemSelectedListener { item ->

            when (item.itemId) {

                // Ver Usuarios
                R.id.nav_usuarios -> {
                    binding.drawerLayout.close()
                }

                //Ver Estudiantes
                R.id.nav_estudiantes -> {
                    startActivity(Intent(this, EstudianteActivity::class.java))
                }

                // Ver Cursos
                R.id.nav_cursos -> {
                    startActivity(Intent(this, CursosActivity::class.java))
                }

                // Ver Notas
                R.id.nav_notas -> {
                    startActivity(Intent(this, NotasActivity::class.java))
                }

                // Ver Horarios
                R.id.nav_horarios -> {
                    startActivity(Intent(this, HorariosActivity::class.java))
                }

                // Cerrar Sesión
                R.id.nav_logout -> {
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
            }

            true
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.actualizarLista(db.obtenerUsuarios())
    }
}