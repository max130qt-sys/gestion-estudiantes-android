package com.example.proyecto_gestion_estudiantes.model

data class Notas(
    val id: Int,
    val estudianteCodigo: String,
    val nombreEstudiante: String,
    val nombreCurso: String,
    val nota1: Double,
    val nota2: Double,
    val nota3: Double,
    var promedio: Double = 0.0
) {
    fun calcularPromedio(): Double {
        promedio = (nota1 + nota2 + nota3) / 3
        return promedio
    }
}