package com.una.cletaeats.ui.screens

import android.content.Context
import android.content.ContextWrapper
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity

@Composable
fun FragmentContainerScreen(
    fragment: Fragment,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    AndroidView(
        factory = { ctx ->
            // Creamos el FrameLayout que servirá de contenedor para el Fragment
            FrameLayout(ctx).apply {
                id = View.generateViewId()
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                
                // Buscamos la actividad para realizar la transacción del fragmento
                val activity = ctx.findActivity()
                activity?.supportFragmentManager?.beginTransaction()
                    ?.replace(id, fragment)
                    ?.commit()
            }
        },
        modifier = modifier.fillMaxSize(), // Aseguramos que ocupe toda la pantalla
        update = { /* No-op */ }
    )
}

/**
 * Función de extensión para encontrar la FragmentActivity desde un Context,
 * útil cuando el contexto es un ContextWrapper.
 */
fun Context.findActivity(): FragmentActivity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is FragmentActivity) return context
        context = context.baseContext
    }
    return null
}
