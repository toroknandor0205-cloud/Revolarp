package com.revolarp.simulator.ui.screens

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.revolarp.simulator.security.PinStore
import com.revolarp.simulator.ui.components.RevolutAvatar
import java.util.Calendar
import kotlinx.coroutines.delay

private const val PIN_LEN = 6

@Composable
fun LockGate(onUnlocked: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val store = remember { PinStore(context) }
    var phase by remember {
        mutableStateOf(if (store.hasPin()) Phase.UNLOCK else Phase.SETUP_PIN)
    }
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var bioPrompted by remember { mutableStateOf(false) }

    fun tryBiometric() {
        try {
            val activity = context as? FragmentActivity ?: return
            if (activity.isFinishing || activity.isDestroyed) return
            val can = BiometricManager.from(context)
                .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
            if (can != BiometricManager.BIOMETRIC_SUCCESS) return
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
                    .setSubtitle("Confirm fingerprint")
                    .setNegativeButtonText("Use passcode")
                    .build()
            )
        } catch (_: Exception) {
            // Never crash the lock screen if biometric fails
        }
    }

    // Auto-prompt biometric only after Activity is RESUMED (prevents launch crash)
    DisposableEffect(lifecycleOwner, phase) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME &&
                phase == Phase.UNLOCK &&
                store.isBiometricEnabled() &&
                !bioPrompted
            ) {
                bioPrompted = true
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(bioPrompted) {
        if (bioPrompted) {
            delay(350) // let the window settle before system biometric sheet
            tryBiometric()
        }
    }

    val greeting = remember {
        val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            h < 12 -> "Good morning, Nandor"
            h < 18 -> "Good afternoon, Nandor"
            else -> "Good evening, Nandor"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A4A9E), Color(0xFF0D2B6B), Color(0xFF0A1F4A))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        RevolutAvatar(size = 64.dp)
        Spacer(Modifier.height(20.dp))

        when (phase) {
            Phase.SETUP_PIN -> {
                Text("Create a passcode", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("6-digit code", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
            }
            Phase.SETUP_CONFIRM -> {
                Text("Confirm passcode", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }
            Phase.SETUP_BIO -> {
                Text("Enable biometrics", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text("Unlock faster next time", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                Spacer(Modifier.height(32.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                        .height(52.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                        .clickable {
                            store.setBiometricEnabled(true)
                            tryBiometric()
                            onUnlocked()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Enable", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "Skip for now",
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.clickable { onUnlocked() }
                )
                return@Column
            }
            Phase.UNLOCK -> {
                Text(greeting, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(36.dp))

        val current = if (phase == Phase.SETUP_CONFIRM) confirm else pin
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(PIN_LEN) { i ->
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(
                            if (i < current.length) Color.White
                            else Color.White.copy(alpha = 0.35f)
                        )
                )
            }
        }
        if (error != null) {
            Spacer(Modifier.height(12.dp))
            Text(error!!, color = Color(0xFFFF8A80), fontSize = 13.sp)
        }

        Spacer(Modifier.weight(1f))

        val keys = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("", "0", "fp")
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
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
                                    when (key) {
                                        "" -> Modifier
                                        "fp" -> Modifier.clickable { tryBiometric() }
                                        else -> Modifier.clickable {
                                            error = null
                                            when (phase) {
                                                Phase.SETUP_PIN -> {
                                                    if (pin.length < PIN_LEN) pin += key
                                                    if (pin.length == PIN_LEN) phase = Phase.SETUP_CONFIRM
                                                }
                                                Phase.SETUP_CONFIRM -> {
                                                    if (confirm.length < PIN_LEN) confirm += key
                                                    if (confirm.length == PIN_LEN) {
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
                                                    if (pin.length < PIN_LEN) pin += key
                                                    if (pin.length == PIN_LEN) {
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
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when (key) {
                                "fp" -> Icon(
                                    Icons.Default.Fingerprint,
                                    null,
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(28.dp)
                                )
                                "" -> {}
                                else -> Text(
                                    key,
                                    color = Color.White,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        if (phase == Phase.UNLOCK) {
            Text(
                "Forgot your passcode?",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 24.dp)
            )
        } else {
            Spacer(Modifier.height(24.dp))
        }
    }
}

private enum class Phase { SETUP_PIN, SETUP_CONFIRM, SETUP_BIO, UNLOCK }
