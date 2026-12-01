package com.example.ticketti.ui.seguimiento

import com.example.ticketti.data.remote.SeguimientoApi
import com.example.ticketti.data.remote.SolicitudSeguimiento
import com.example.ticketti.data.repository.SeguimientoRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SeguimientoViewModelTest : StringSpec({

    val solicitudes = listOf(
        SolicitudSeguimiento("TI-1001", "Sitio web no carga", "Error en sitio", "En proceso", "2026-11-20"),
        SolicitudSeguimiento("TI-1002", "Cambiar banner de inicio", "Cambio en sitio", "Asignada", "2026-11-21")
    )

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    "al iniciar carga las solicitudes de la API" {
        val api = mockk<SeguimientoApi>()
        coEvery { api.obtenerSolicitudes() } returns solicitudes

        val viewModel = SeguimientoViewModel(SeguimientoRepository(api))
        val estado = viewModel.uiState.value

        estado.cargando shouldBe false
        estado.solicitudes shouldBe solicitudes
        estado.error shouldBe null
    }

    "si la API falla muestra el mensaje de error" {
        val api = mockk<SeguimientoApi>()
        coEvery { api.obtenerSolicitudes() } throws IOException("sin internet")

        val viewModel = SeguimientoViewModel(SeguimientoRepository(api))
        val estado = viewModel.uiState.value

        estado.cargando shouldBe false
        estado.solicitudes.shouldBeEmpty()
        estado.error shouldBe "No se pudo conectar con la API"
    }

    "la busqueda filtra por codigo sin importar mayusculas" {
        val api = mockk<SeguimientoApi>()
        coEvery { api.obtenerSolicitudes() } returns solicitudes
        val viewModel = SeguimientoViewModel(SeguimientoRepository(api))

        viewModel.onBusquedaChange("ti-1002")

        viewModel.uiState.value.filtradas.map { it.codigo } shouldBe listOf("TI-1002")
    }

    "reintentar despues de un error carga los datos" {
        val api = mockk<SeguimientoApi>()
        coEvery { api.obtenerSolicitudes() } throws IOException("sin internet")
        val viewModel = SeguimientoViewModel(SeguimientoRepository(api))

        coEvery { api.obtenerSolicitudes() } returns solicitudes
        viewModel.cargar()

        viewModel.uiState.value.error shouldBe null
        viewModel.uiState.value.solicitudes shouldBe solicitudes
    }
})
