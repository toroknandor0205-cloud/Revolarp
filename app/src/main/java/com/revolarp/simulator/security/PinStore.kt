package com.revolarp.simulator.security

import android.content.Context

class PinStore(context: Context) {
    private val prefs = context.getSharedPreferences("revolarp_security", Context.MODE_PRIVATE)

    fun hasPin(): Boolean = prefs.contains(KEY_PIN)

    fun setPin(pin: String) {
        // Only store the PIN — do NOT force biometrics on
        prefs.edit().putString(KEY_PIN, pin).apply()
    }

    fun checkPin(pin: String): Boolean = prefs.getString(KEY_PIN, null) == pin

    fun isBiometricEnabled(): Boolean = prefs.getBoolean(KEY_BIO, false)

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIO, enabled).apply()
    }

    companion object {
        private const val KEY_PIN = "pin_code"
        private const val KEY_BIO = "bio_enabled"
    }
}
