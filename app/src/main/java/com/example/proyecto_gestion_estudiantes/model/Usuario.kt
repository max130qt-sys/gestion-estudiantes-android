package com.example.proyecto_gestion_estudiantes.model

data class Usuario(
    val id: Int,
    val nombre: String,
    val email: String,
    val password: String,
    val rol: String
)
