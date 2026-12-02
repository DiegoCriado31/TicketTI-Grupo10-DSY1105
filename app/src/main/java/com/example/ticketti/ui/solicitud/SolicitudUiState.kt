package com.example.ticketti.ui.solicitud

// Errores de validación del formulario, uno por campo (null = sin error)
data class SolicitudErrores(
    val titulo: String? = null,
    val descripcion: String? = null,
    val categoria: String? = null,
    val servicio: String? = null
) {
    val hayErrores: Boolean
        get() = titulo != null || descripcion != null || categoria != null || servicio != null
}

data class SolicitudUiState(
    val codigo: String = "",
    val titulo: String = "",
    val descripcion: String = "",
    val categoria: String = "",
    val servicio: String = "",
    val evidenciaUri: String? = null,
    val estado: String = "Recibida",
    val tecnicoAsignado: String? = null,
    val prioridad: String = "Baja",
    val comentarioTexto: String = "",
    val comentarioFoto: String? = null,
    val comentarioError: String? = null,
    val fechaCreacion: Long? = null,
    val errores: SolicitudErrores = SolicitudErrores(),
    val guardando: Boolean = false,
    val guardadoExitosamente: Boolean = false
)
