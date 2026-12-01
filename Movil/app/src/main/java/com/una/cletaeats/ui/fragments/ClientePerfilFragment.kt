package com.una.cletaeats.ui.fragments

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.una.cletaeats.R
import com.una.cletaeats.model.ClienteUpdateRequest
import com.una.cletaeats.network.RetrofitClient
import com.una.cletaeats.utils.StorageMode
import com.una.cletaeats.utils.UserSession
import com.una.cletaeats.utils.ValidationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ClientePerfilFragment : Fragment() {

    // Campos de texto
    private lateinit var etNombre: EditText
    private lateinit var etIdentificacion: EditText
    private lateinit var etEmail: EditText
    private lateinit var etCelular: EditText
    private lateinit var etDireccion: EditText
    private lateinit var etTarjeta: EditText
    private lateinit var etLatitud: EditText
    private lateinit var etLongitud: EditText

    private lateinit var btnUsarUbicacion: ImageButton
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    var onNavigateToPedidos: (() -> Unit)? = null

    // Mensajes y Botones
    private lateinit var tvStatusMessage: TextView
    private lateinit var btnGuardar: ImageButton
    private lateinit var btnBack: ImageButton

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        if (fineLocationGranted || coarseLocationGranted) {
            obtenerUbicacionActual()
        } else {
            mostrarMensajeError("Permiso de ubicación denegado.")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_cliente_perfil, container, false)

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        etNombre = view.findViewById(R.id.etNombre)
        etIdentificacion = view.findViewById(R.id.etIdentificacion)
        etEmail = view.findViewById(R.id.etEmail)
        etCelular = view.findViewById(R.id.etCelular)
        etDireccion = view.findViewById(R.id.etDireccion)
        etTarjeta = view.findViewById(R.id.etTarjeta)
        etLatitud = view.findViewById(R.id.etLatitud)
        etLongitud = view.findViewById(R.id.etLongitud)

        tvStatusMessage = view.findViewById(R.id.tvStatusMessage)
        btnGuardar = view.findViewById(R.id.btnGuardar)
        btnBack = view.findViewById(R.id.btnBack)

        btnUsarUbicacion = view.findViewById(R.id.btnUsarUbicacion)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        btnUsarUbicacion.setOnClickListener {
            verificarPermisosYObtenerUbicacion()
        }

        setupFooter(view)

        btnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        btnGuardar.setOnClickListener {
            actualizarPerfil()
        }

        cargarDatos()
        aplicarRestriccionModo(view)

        return view
    }

    private fun aplicarRestriccionModo(view: View) {
        val modo = UserSession.getStorageMode(requireContext())
        if (modo == StorageMode.LOCAL || modo == StorageMode.CLOUD) {
            // Deshabilitar todos los campos editables
            val campos = listOf(etNombre, etIdentificacion, etEmail, etCelular,
                                etDireccion, etTarjeta, etLatitud, etLongitud)
            campos.forEach { campo ->
                campo.isEnabled = false
                campo.alpha = 0.6f
            }
            btnGuardar.isEnabled = false
            btnGuardar.alpha = 0.4f
            btnUsarUbicacion.isEnabled = false
            btnUsarUbicacion.alpha = 0.4f

            val mensaje = if (modo == StorageMode.LOCAL)
                "El perfil no se puede modificar en Modo Local (sin conexión). Cambia a Modo API Remota para editar tu información."
            else
                "El perfil no se puede modificar en Modo Cloud. Usa el Modo API Remota para editar tu información."

            tvStatusMessage.text = mensaje
            tvStatusMessage.setTextColor(android.graphics.Color.parseColor("#FF9800"))
            tvStatusMessage.visibility = View.VISIBLE
        }
    }

    private fun setupFooter(view: View) {
        val navHome = view.findViewById<ImageButton>(R.id.navHome)
        val navOrders = view.findViewById<ImageButton>(R.id.navOrders)
        val navProfile = view.findViewById<ImageButton>(R.id.navProfile)

        navHome.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        navOrders.setOnClickListener {
            if (onNavigateToPedidos != null) {
                onNavigateToPedidos?.invoke()
            } else {
                Toast.makeText(requireContext(), "Cargando ruta...", Toast.LENGTH_SHORT).show()
            }
        }

        navProfile.setOnClickListener {
            cargarDatos()
        }
    }

    private fun cargarDatos() {
        val context = requireContext()
        etNombre.setText(UserSession.getUserName(context))
        etIdentificacion.setText(UserSession.getUserCedula(context))
        etEmail.setText(UserSession.getUserEmail(context))
        etCelular.setText(UserSession.getUserPhone(context))
        etDireccion.setText(UserSession.getUserAddress(context))
        etTarjeta.setText(UserSession.getUserCard(context))
        etLatitud.setText(UserSession.getUserLatitud(context)?.toString() ?: "")
        etLongitud.setText(UserSession.getUserLongitud(context)?.toString() ?: "")
    }

    @SuppressLint("MissingPermission") // Ya lo validamos arriba
    private fun obtenerUbicacionActual() {
        Toast.makeText(requireContext(), "Buscando ubicación...", Toast.LENGTH_SHORT).show()

        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    etLatitud.setText(location.latitude.toString())
                    etLongitud.setText(location.longitude.toString())

                    tvStatusMessage.text = "¡Ubicación capturada con éxito!"
                    tvStatusMessage.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
                    tvStatusMessage.visibility = View.VISIBLE
                } else {
                    mostrarMensajeError("No se pudo obtener la ubicación. Intenta abrir Google Maps primero.")
                }
            }
            .addOnFailureListener {
                mostrarMensajeError("Error al acceder al GPS.")
            }
    }

    private fun verificarPermisosYObtenerUbicacion() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            obtenerUbicacionActual()
        } else {
            requestPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    private fun actualizarPerfil() {
        val context = requireContext()

        // Captura y limpieza de datos
        val nombre = etNombre.text.toString().trim()
        val cedula = etIdentificacion.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val direccion = etDireccion.text.toString().trim()
        val celular = etCelular.text.toString().trim()
        val tarjeta = etTarjeta.text.toString().trim()
        val latInput = etLatitud.text.toString().trim().replace(",", ".")
        val lonInput = etLongitud.text.toString().trim().replace(",", ".")

        // 1. Validación de campos obligatorios vacíos
        if (nombre.isEmpty() || cedula.isEmpty() || email.isEmpty() || celular.isEmpty()) {
            mostrarMensajeError("Por favor, completa todos los campos obligatorios.")
            return
        }

        // 2. Validaciones de formato y seguridad
        if (!ValidationHelper.isEmailValid(email)) {
            mostrarMensajeError("El correo electrónico no es válido.")
            return
        }

        if (!ValidationHelper.isCedulaValid(cedula)) {
            mostrarMensajeError("La cédula debe tener al menos 9 caracteres.")
            return
        }

        if (!ValidationHelper.isPhoneValid(celular)) {
            mostrarMensajeError("El teléfono debe tener al menos 8 dígitos.")
            return
        }

        if (!ValidationHelper.isCardValid(tarjeta)) {
            mostrarMensajeError("La tarjeta debe tener 16 dígitos.")
            return
        }

        // 3. Validación de coordenadas
        if (!ValidationHelper.isCoordinateValid(latInput, -90.0, 90.0)) {
            mostrarMensajeError("Latitud inválida (debe estar entre -90 y 90).")
            return
        }

        if (!ValidationHelper.isCoordinateValid(lonInput, -180.0, 180.0)) {
            mostrarMensajeError("Longitud inválida (debe estar entre -180 y 180).")
            return
        }

        val latitud = latInput.toDoubleOrNull()
        val longitud = lonInput.toDoubleOrNull()
        val idUsuario = UserSession.getUserId(context)


        val request = ClienteUpdateRequest(
            nombre = nombre,
            cedula = cedula,
            correoElectronico = email,
            direccionExacta = direccion.takeIf { it.isNotBlank() },
            numeroCelular = celular,
            numeroTarjeta = tarjeta.takeIf { it.isNotBlank() },
            latitud = latitud,
            longitud = longitud
        )

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.updateCliente(idUsuario, request)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        UserSession.updateClienteProfile(
                            context, nombre, cedula, email, celular,
                            request.direccionExacta, request.numeroTarjeta,
                            request.latitud, request.longitud
                        )
                        tvStatusMessage.text = "¡Perfil actualizado!."
                        tvStatusMessage.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
                        tvStatusMessage.visibility = View.VISIBLE

                        tvStatusMessage.postDelayed({
                            if (isAdded) {
                                requireActivity().onBackPressedDispatcher.onBackPressed()
                            }
                        }, 1000)

                    } else {
                        mostrarMensajeError("Error del servidor. Inténtalo de nuevo.")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    mostrarMensajeError("Sin conexión. Revisa tu internet.")
                }
            }
        }
    }

    private fun mostrarMensajeError(msj: String) {
        tvStatusMessage.text = msj
        tvStatusMessage.setTextColor(android.graphics.Color.RED)
        tvStatusMessage.visibility = View.VISIBLE
        tvStatusMessage.postDelayed({
            if (isAdded) tvStatusMessage.visibility = View.GONE
        }, 4000)
    }
}
