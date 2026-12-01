package com.una.cletaeats.ui.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.una.cletaeats.R
import com.una.cletaeats.model.RepartidorUpdateRequest
import com.una.cletaeats.network.RetrofitClient
import com.una.cletaeats.utils.UserSession
import com.una.cletaeats.utils.ValidationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RepartidorPerfilFragment : Fragment() {

    private lateinit var etNombre: EditText
    private lateinit var etIdentificacion: EditText
    private lateinit var etEmail: EditText
    private lateinit var etCelular: EditText
    private lateinit var etDireccion: EditText
    private lateinit var etTarjeta: EditText
    private lateinit var tvAmonestaciones: TextView
    private lateinit var spinnerEstado: Spinner

    private lateinit var tvStatusMessage: TextView
    private lateinit var btnGuardar: ImageButton
    private lateinit var btnBack: ImageButton

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_repartidor_perfil, container, false)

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
        tvAmonestaciones = view.findViewById(R.id.tvAmonestaciones)
        spinnerEstado = view.findViewById(R.id.spinnerEstado)

        tvStatusMessage = view.findViewById(R.id.tvStatusMessage)
        btnGuardar = view.findViewById(R.id.btnGuardar)
        btnBack = view.findViewById(R.id.btnBack)

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            arrayOf("disponible", "ocupado")
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerEstado.adapter = adapter

        etIdentificacion.isEnabled = false
        etIdentificacion.isFocusable = false
        etIdentificacion.alpha = 0.6f


        spinnerEstado.isEnabled = true

        btnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        btnGuardar.setOnClickListener {
            val prefs = requireContext().getSharedPreferences("CletaEatsPrefs", android.content.Context.MODE_PRIVATE)
            val estadoActualEnDB = prefs.getString("user_status_delivery", "disponible") ?: "disponible"

            if (estadoActualEnDB.lowercase() == "ocupado") {
                mostrarPopupBloqueo()
            } else {
                actualizarPerfil()
            }
        }

        cargarDatosLocales()

        obtenerPerfilDelServidor()

        return view
    }

    private fun mostrarPopupBloqueo() {
        AlertDialog.Builder(requireContext())
            .setTitle("Acción No Permitida")
            .setMessage("No puedes modificar tus datos ni cambiar tu estado de disponibilidad mientras te encuentres en medio de un viaje activo. Por favor, completa o cancela la entrega antes de actualizar tu perfil.")
            .setPositiveButton("Aceptar") { dialog, _ ->
                dialog.dismiss()
                spinnerEstado.setSelection(1)
            }
            .setCancelable(false)
            .show()
    }

    private fun cargarDatosLocales() {
        val context = requireContext()
        etNombre.setText(UserSession.getUserName(context))
        etIdentificacion.setText(UserSession.getUserCedula(context))
        etEmail.setText(UserSession.getUserEmail(context))
        etCelular.setText(UserSession.getUserPhone(context))
        etDireccion.setText(UserSession.getUserAddress(context))
        etTarjeta.setText(UserSession.getUserCard(context))
        tvAmonestaciones.text = "${UserSession.getUserWarnings(context)} / 4"

        val prefs = context.getSharedPreferences("CletaEatsPrefs", android.content.Context.MODE_PRIVATE)
        val estadoActual = prefs.getString("user_status_delivery", "disponible") ?: "disponible"

        if (estadoActual.lowercase() == "ocupado") {
            spinnerEstado.setSelection(1)
        } else {
            spinnerEstado.setSelection(0)
        }
    }

    private fun obtenerPerfilDelServidor() {
        val context = requireContext()
        val idUsuario = UserSession.getUserId(context)

        if (idUsuario == -1) return

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.getPerfilRepartidor(idUsuario)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        val repartidorData = response.body()!!.repartidor
                        if (repartidorData != null && isAdded) {
                            UserSession.saveSession(context, repartidorData)

                            val estadoRealBackend = repartidorData.estado ?: "disponible"
                            context.getSharedPreferences("CletaEatsPrefs", android.content.Context.MODE_PRIVATE)
                                .edit()
                                .putString("user_status_delivery", estadoRealBackend)
                                .apply()

                            cargarDatosLocales()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun actualizarPerfil() {
        val context = requireContext()

        val nombre = etNombre.text.toString().trim()
        val cedula = etIdentificacion.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val direccion = etDireccion.text.toString().trim()
        val celular = etCelular.text.toString().trim()
        val tarjeta = etTarjeta.text.toString().trim()

        val estadoSeleccionado = spinnerEstado.selectedItem.toString()

        val idUsuario = UserSession.getUserId(context)

        if (nombre.isEmpty() || cedula.isEmpty() || email.isEmpty() || celular.isEmpty()) {
            mostrarMensajeError("Por favor, completa todos los campos obligatorios.")
            return
        }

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

        if (tarjeta.isNotEmpty() && !ValidationHelper.isCardValid(tarjeta)) {
            mostrarMensajeError("La tarjeta debe tener 16 dígitos.")
            return
        }

        val request = RepartidorUpdateRequest(
            nombre = nombre,
            direccionExacta = direccion.takeIf { it.isNotBlank() },
            numeroCelular = celular,
            estado = estadoSeleccionado,
            numeroTarjeta = tarjeta.takeIf { it.isNotBlank() },
            latitud = UserSession.getUserLatitud(context),
            longitud = UserSession.getUserLongitud(context)
        )

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.updateRepartidor(idUsuario, request)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        val repartidorData = response.body()!!.repartidor

                        if (repartidorData != null) {
                            UserSession.saveSession(context, repartidorData)

                            val estadoFinalDB = repartidorData.estado ?: estadoSeleccionado
                            context.getSharedPreferences("CletaEatsPrefs", android.content.Context.MODE_PRIVATE)
                                .edit()
                                .putString("user_status_delivery", estadoFinalDB)
                                .apply()

                            tvStatusMessage.text = "¡Perfil actualizado con éxito!"
                            tvStatusMessage.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
                            tvStatusMessage.visibility = View.VISIBLE

                            cargarDatosLocales()

                            tvStatusMessage.postDelayed({
                                if (isAdded) {
                                    requireActivity().onBackPressedDispatcher.onBackPressed()
                                }
                            }, 1000)
                        } else {
                            mostrarMensajeError("El servidor no devolvió un objeto válido.")
                        }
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