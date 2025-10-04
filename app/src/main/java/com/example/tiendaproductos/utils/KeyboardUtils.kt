package com.example.tiendaproductos.utils

import android.view.MotionEvent
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalFocusManager

@OptIn(ExperimentalComposeUiApi::class)
fun Modifier.clearFocusOnScroll(): Modifier = composed {
    val focusManager = LocalFocusManager.current
    Modifier.pointerInteropFilter { motionEvent ->
        if (motionEvent.action == MotionEvent.ACTION_DOWN) {
            focusManager.clearFocus()
        }
        false
    }
}
