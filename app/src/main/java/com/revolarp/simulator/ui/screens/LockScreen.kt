package com.revolarp.simulator.ui.screens

import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.revolarp.simulator.security.PinStore
import com.revolarp.simulator.ui.components.RevolutAvatar
import com.revolarp.simulator.ui.theme.*

@Composable
fun LockGate(onUnlocked: () -> Unit) {
    val context = LocalContext.current
    val store = remember { PinStore(context) }
    var phase by remember {
        mutableStateOf(if (store.hasPin()) Phase.UNLOCK else Phase.SETUP_INTRO)
    }
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    fun tryBiometric() {
        val activity = context as? FragmentActivity ?: return
        val can = BiometricManager.from(context)
            .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
        if (can != BiometricManager.BIOMETRIC_SUCCESS) {
            Toast.makeText(context, "Biometric not available", Toast.LENGTH_SHORT).show()
            return
        }
        val executor = ContextCompat.getMainExecutor(context)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onUnlocked()
                }
            }
        )
        prompt.authenticate(
            BiometricPrompt.PromptInfo.Builder()
                .setTitle("Unlock Revolarp")
                .setSubtitle("Use fingerprint or face")
                .setNegativeButtonText("Use PIN")
                .build()
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0C10))
            .statusBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        RevolutAvatar(size = 72.dp)
        Spacer(Modifier.height(28.dp))

        val title = when (phase) {
            Phase.SETUP_INTRO -> "Secure your app"
            Phase.SETUP_PIN -> "Create a passcode"
            Phase.SETUP_CONFIRM -> "Confirm passcode"
            Phase.SETUP_BIO -> "Enable biometrics"
            Phase.UNLOCK -> "Enter passcode"
        }
        Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        val subtitle = when (phase) {
            Phase.SETUP_INTRO -> "Set a 4-digit code and optionally fingerprint"
            Phase.SETUP_PIN, Phase.SETUP_CONFIRM -> "You will use this every time you open the app"
            Phase.SETUP_BIO -> "Faster unlock with fingerprint or face"
            Phase.UNLOCK -> "Welcome back"
        }
        Text(subtitle, color = RevolarpMuted, fontSize = 14.sp, textAlign = TextAlign.Center)

        Spacer(Modifier.height(32.dp))

        if (phase == Phase.SETUP_INTRO) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF2A2F36))
                    .clickable { phase = Phase.SETUP_PIN },
                contentAlignment = Alignment.Center
            ) {
                Text("Continue", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
            return@Column
        }

        if (phase == Phase.SETUP_BIO) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF2A2F36))
                    .clickable {
                        store.setBiometricEnabled(true)
                        tryBiometric()
                        onUnlocked()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("Enable biometrics", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text("Skip for now", color = RevolarpMuted, modifier = Modifier.clickable { onUnlocked() })
            return@Column
        }

        val current = if (phase == Phase.SETUP_CONFIRM) confirm else pin
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(4) { i ->
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (i < current.length) Color.White else Color(0xFF2A2F36))
                )
            }
        }
        if (error != null) {
            Spacer(Modifier.height(12.dp))
            Text(error!!, color = RevolarpRed, fontSize = 13.sp)
        }

        Spacer(Modifier.weight(1f))

        if (phase == Phase.UNLOCK && store.isBiometricEnabled()) {
            Icon(
                Icons.Default.Fingerprint,
                null,
                tint = Color.White,
                modifier = Modifier.size(40.dp).clickable { tryBiometric() }
            )
            Spacer(Modifier.height(20.dp))
        }

        val keys = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("", "0", "⌫")
        )
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            keys.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    row.forEach { key ->
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .then(
                                    if (key.isNotEmpty()) Modifier.clickable {
                                        error = null
                                        if (key == "⌫") {
                                            when (phase) {
                                                Phase.SETUP_CONFIRM -> if (confirm.isNotEmpty()) confirm = confirm.dropLast(1)
                                                else -> if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                            }
                                        } else {
                                            when (phase) {
                                                Phase.SETUP_PIN -> {
                                                    if (pin.length < 4) pin += key
                                                    if (pin.length == 4) phase = Phase.SETUP_CONFIRM
                                                }
                                                Phase.SETUP_CONFIRM -> {
                                                    if (confirm.length < 4) confirm += key
                                                    if (confirm.length == 4) {
                                                        if (confirm == pin) {
                                                            store.setPin(pin)
                                                            phase = Phase.SETUP_BIO
                                                        } else {
                                                            error = "Codes do not match"
                                                            confirm = ""
                                                        }
                                                    }
                                                }
                                                Phase.UNLOCK -> {
                                                    if (pin.length < 4) pin += key
                                                    if (pin.length == 4) {
                                                        if (store.checkPin(pin)) onUnlocked()
                                                        else {
                                                            error = "Wrong passcode"
                                                            pin = ""
                                                        }
                                                    }
                                                }
                                                else -> {}
                                            }
                                        }
                                    } else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (key == "⌫") {
                                Icon(Icons.Default.Backspace, null, tint = Color.White)
                            } else if (key.isNotEmpty()) {
                                Text(key, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

private enum class Phase { SETUP_INTRO, SETUP_PIN, SETUP_CONFIRM, SETUP_BIO, UNLOCK }
