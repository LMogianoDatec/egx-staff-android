package com.datec.egx.staff.core.ui.util

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.content.ContextCompat

// EFFECT_* son constantes int inlined en compilacion; el uso real
// (createPredefined) ya esta protegido por el guard SDK_INT >= Q en vibrate().
@SuppressLint("InlinedApi")
object HapticManager {

    fun success(context: Context) = vibrate(context, VibrationEffect.EFFECT_CLICK)
    fun error(context: Context) = vibrate(context, VibrationEffect.EFFECT_DOUBLE_CLICK)
    fun light(context: Context) = vibrate(context, VibrationEffect.EFFECT_TICK)
    fun medium(context: Context) = vibrate(context, VibrationEffect.EFFECT_CLICK)
    fun warning(context: Context) = vibrate(context, VibrationEffect.EFFECT_HEAVY_CLICK)

    private fun vibrate(context: Context, effect: Int) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            ContextCompat.getSystemService(context, Vibrator::class.java)
        } ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrator.vibrate(VibrationEffect.createPredefined(effect))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(50L)
        }
    }
}
