package com.homies.men.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homies.men.ui.theme.HomiesError
import com.homies.men.ui.theme.HomiesPrimary
import com.homies.men.ui.theme.HomiesWarning
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed class ToastType(
    val backgroundColor: Color,
    val borderColor: Color,
    val textColor: Color,
    val tagText: String
) {
    data object Success : ToastType(Color(0xFF142414), HomiesPrimary, Color.White, "✓ SUCCESS")
    data object Error : ToastType(Color(0xFF2C1414), HomiesError, Color.White, "✕ ERROR")
    data object Warning : ToastType(Color(0xFF2C2414), HomiesWarning, Color.White, "⚠ WARNING")
}

data class ToastMessage(
    val id: Long = System.currentTimeMillis(),
    val message: String,
    val type: ToastType = ToastType.Success,
    val durationMs: Long = 3000L
)

@Singleton
class ToastManager @Inject constructor() {
    private val _currentToast = MutableStateFlow<ToastMessage?>(null)
    val currentToast: StateFlow<ToastMessage?> = _currentToast.asStateFlow()

    fun show(message: String, type: ToastType = ToastType.Success, durationMs: Long = 3000L) {
        _currentToast.value = ToastMessage(
            id = System.currentTimeMillis(),
            message = message,
            type = type,
            durationMs = durationMs
        )
    }

    fun dismiss() {
        _currentToast.value = null
    }
}

@Composable
fun HomiesToastHost(
    toastManager: ToastManager,
    modifier: Modifier = Modifier
) {
    val toast by toastManager.currentToast.collectAsState()

    LaunchedEffect(toast?.id) {
        toast?.let {
            delay(it.durationMs)
            toastManager.dismiss()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(WindowInsets.statusBars.asPaddingValues())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = toast != null,
            enter = slideInVertically(initialOffsetY = { -100 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -100 }) + fadeOut()
        ) {
            toast?.let { current ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = current.type.backgroundColor,
                    border = BorderStroke(1.dp, current.type.borderColor),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = current.type.tagText,
                            color = current.type.borderColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = current.message,
                            color = current.type.textColor,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
