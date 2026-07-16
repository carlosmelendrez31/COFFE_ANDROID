package com.example.clientes_api.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.clientes_api.PedidoClienteActivity
import com.example.clientes_api.R

object NotificacionPedidoHelper {

    const val CANAL_ID = "estado_pedidos"
    const val NOTIFICACION_ID = 1001

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val canal = NotificationChannel(
                CANAL_ID,
                "Estado de pedidos",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description =
                    "Notificaciones sobre cambios en los pedidos"
                enableVibration(true)
            }

            val manager = context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            manager.createNotificationChannel(canal)
        }
    }

    fun mostrarNotificacion(
        context: Context,
        nuevoEstado: String
    ) {
        crearCanal(context)

        val mensaje = when (nuevoEstado) {
            "En proceso" ->
                "Tu Cappuccino ya está siendo preparado."

            "Terminado" ->
                "Tu Cappuccino está listo para recoger."

            "Finalizado" ->
                "Tu pedido ha sido finalizado. ¡Gracias por tu compra!"

            else ->
                "El estado de tu pedido fue actualizado."
        }

        val intent = Intent(
            context,
            PedidoClienteActivity::class.java
        ).apply {
            flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(
            context,
            CANAL_ID
        )
            .setSmallIcon(R.drawable.ic_cafeteria)
            .setContentTitle("Pedido actualizado")
            .setContentText(mensaje)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(mensaje)
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setLocalOnly(false)
            .build()

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        NotificationManagerCompat.from(context)
            .notify(NOTIFICACION_ID, notificacion)
    }
}