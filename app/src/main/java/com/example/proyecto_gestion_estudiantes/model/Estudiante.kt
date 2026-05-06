package com.example.proyecto_gestion_estudiantes.model
data class Estudiante(
    val id: Int,
    val usuarioId: Int?,
    val codigo: String,
    val dni: String,
    val nombre: String,
    val curso: String,
    val nota: Double
)