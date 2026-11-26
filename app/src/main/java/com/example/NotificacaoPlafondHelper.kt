package com.example

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kotlin.math.abs

object NotificacaoPlafondHelper {

    private const val CHANNEL_ID = "alertas_plafond_despesas"

    fun criarCanalNotificacoes(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.notif_channel_description)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(canal)
        }
    }

    fun temPermissaoNotificacoes(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    /**
     * Avalia o resumo mensal do cartão e envia uma notificação Android se atingiu
     * o limiar de alerta ou esgotou o plafond. Devolve também a mensagem de alerta
     * para feedback imediato na interface.
     */
    fun verificarENotificar(
        context: Context,
        resumo: CartaoResumo,
        mesAnoLabel: String,
    ): String? {
        if (!resumo.estaEsgotado && !resumo.estaEmAlerta) return null

        val gastoFmt = DespesasFormatador.formatarEuros(resumo.gastoMes)
        val plafondFmt = DespesasFormatador.formatarEuros(resumo.cartao.plafond)
        val pct = resumo.percentagemArredondada

        val (titulo, mensagem) = if (resumo.estaEsgotado) {
            val detalheSaldo = if (resumo.restante < -0.005) {
                "Excedido em ${DespesasFormatador.formatarEuros(abs(resumo.restante))}."
            } else {
                "Saldo restante: 0,00 €."
            }
            "Plafond esgotado: ${resumo.cartao.nome}" to
                "Gastou $gastoFmt de $plafondFmt ($pct%) em $mesAnoLabel. $detalheSaldo"
        } else {
            val restanteFmt = DespesasFormatador.formatarEuros(resumo.restante.coerceAtLeast(0.0))
            "Plafond quase a esgotar: ${resumo.cartao.nome}" to
                "Já gastou $gastoFmt ($pct%) de $plafondFmt em $mesAnoLabel. Restam $restanteFmt."
        }

        if (temPermissaoNotificacoes(context)) {
            criarCanalNotificacoes(context)
            val intentAbrir = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                resumo.cartao.id.toInt(),
                intentAbrir,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            val notificacao = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(titulo)
                .setContentText(mensagem)
                .setStyle(NotificationCompat.BigTextStyle().bigText(mensagem))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            try {
                NotificationManagerCompat.from(context)
                    .notify(1000 + resumo.cartao.id.toInt(), notificacao)
            } catch (_: SecurityException) {
                // Permissão revogada pelo utilizador; o aviso in-app continua a ser apresentado.
            }
        }

        return "$titulo — $mensagem"
    }
}
